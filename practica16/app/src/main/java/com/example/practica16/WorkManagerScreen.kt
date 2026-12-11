package com.example.practica16

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.UUID
import java.util.concurrent.TimeUnit

private fun crearRestricciones(
    requiereInternet: Boolean,
    requiereCarga: Boolean
): Constraints {

    return Constraints.Builder()
        .setRequiredNetworkType(
            if (requiereInternet) {
                NetworkType.CONNECTED
            } else {
                NetworkType.NOT_REQUIRED
            }
        )
        .setRequiresBatteryNotLow(true)
        .setRequiresCharging(requiereCarga)
        .build()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkManagerScreen() {

    val context = LocalContext.current

    val workManager = remember {
        WorkManager.getInstance(context)
    }

    var workId by remember {
        mutableStateOf<UUID?>(null)
    }

    var requiereInternet by remember {
        mutableStateOf(false)
    }

    var requiereCarga by remember {
        mutableStateOf(false)
    }

    // Solicitar permiso de notificaciones en Android 13 o superior
    val permisoNotificaciones =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { }

    LaunchedEffect(Unit) {

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permisoNotificaciones.launch(
                Manifest.permission.POST_NOTIFICATIONS
            )
        }
    }

    // Obtener información del trabajo seleccionado
    val workInfoFlow = remember(workId) {
        workId?.let {
            workManager.getWorkInfoByIdFlow(it)
        }
    }

    val workInfoState = workInfoFlow?.collectAsState(
        initial = null
    )

    val workInfo = workInfoState?.value

    // Interpretar estado de WorkManager
    val estado = when (workInfo?.state) {

        WorkInfo.State.ENQUEUED ->
            "EN ESPERA (EN COLA)"

        WorkInfo.State.RUNNING ->
            "EN EJECUCIÓN..."

        WorkInfo.State.SUCCEEDED ->
            "COMPLETADO CON ÉXITO"

        WorkInfo.State.FAILED ->
            "FALLÓ LA TAREA"

        WorkInfo.State.BLOCKED ->
            "BLOQUEADO"

        WorkInfo.State.CANCELLED ->
            "CANCELADO"

        null ->
            "SIN TAREA ACTIVA"
    }

    val progreso = when (workInfo?.state) {

        WorkInfo.State.SUCCEEDED -> 100

        else -> workInfo?.progress?.getInt(
            "PROGRESO",
            0
        ) ?: 0
    }.coerceIn(0, 100)

    val resultado = workInfo?.outputData?.getString("RESULTADO")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("WorkManager - Respaldo")
                }
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),

            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Estado y progreso de la tarea
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        text = "Estado de la tarea: $estado"
                    )

                    Text(
                        text = "Progreso: $progreso%"
                    )

                    LinearProgressIndicator(
                        progress = { progreso / 100f },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (!resultado.isNullOrBlank()) {

                        Text(text = resultado)
                    }
                }
            }

            // Restricción de Internet
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Text(
                    text = "Requerir conexión a Internet",
                    modifier = Modifier.weight(1f)
                )

                Switch(
                    checked = requiereInternet,
                    onCheckedChange = {
                        requiereInternet = it
                    }
                )
            }

            // Reto adicional: Restricción de carga
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Text(
                    text = "Solo mientras está cargando",
                    modifier = Modifier.weight(1f)
                )

                Switch(
                    checked = requiereCarga,
                    onCheckedChange = {
                        requiereCarga = it
                    }
                )
            }

            Text(
                text = "La tarea también requiere que la batería no esté baja."
            )

            // Iniciar respaldo único
            Button(
                onClick = {

                    val restricciones = crearRestricciones(
                        requiereInternet,
                        requiereCarga
                    )

                    val solicitud =
                        OneTimeWorkRequestBuilder<RespaldoWorker>()
                            .setInputData(
                                workDataOf(
                                    "NOMBRE_ARCHIVO" to
                                            "fotos_practica16.zip"
                                )
                            )
                            .setConstraints(restricciones)
                            .addTag("respaldo_unico")
                            .build()

                    workManager.enqueue(solicitud)

                    workId = solicitud.id
                },
                modifier = Modifier.fillMaxWidth()
            ) {

                Text("Iniciar Respaldo Único (OneTime)")
            }

            // Programar respaldo periódico
            Button(
                onClick = {

                    val restricciones = crearRestricciones(
                        requiereInternet,
                        requiereCarga
                    )

                    val solicitud =
                        PeriodicWorkRequestBuilder<RespaldoWorker>(
                            15,
                            TimeUnit.MINUTES
                        )
                            .setInputData(
                                workDataOf(
                                    "NOMBRE_ARCHIVO" to
                                            "respaldo_automatico.db"
                                )
                            )
                            .setConstraints(restricciones)
                            .addTag("respaldo_periodico")
                            .build()

                    workManager.enqueueUniquePeriodicWork(
                        "trabajo_respaldo_periodico",
                        ExistingPeriodicWorkPolicy.UPDATE,
                        solicitud
                    )

                    workId = solicitud.id
                },
                modifier = Modifier.fillMaxWidth()
            ) {

                Text("Programar Respaldo Periódico (15 min)")
            }

            // Cancelar todos los trabajos
            TextButton(
                onClick = {

                    workManager.cancelAllWork()

                    workId = null
                },
                modifier = Modifier.fillMaxWidth()
            ) {

                Text("Cancelar Todas las Tareas")
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}