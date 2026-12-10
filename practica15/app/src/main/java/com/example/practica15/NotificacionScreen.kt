
package com.example.practica15

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessaging

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificacionScreen(
    notificationPayload: NotificationPayload?,
    onBackHome: () -> Unit
) {

    val context = LocalContext.current
    val idCanal = ID_CANAL_NOTIFICACIONES

    // Estado del token de Firebase
    var fcmToken by remember {
        mutableStateOf("Obteniendo Token...")
    }

    // Comprobar si ya tenemos permiso de notificaciones
    var permisoConcedido by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
        )
    }

    // Solicitar permiso en Android 13+
    val permisoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            permisoConcedido = isGranted
        }
    )

    // Crear el canal y solicitar el token de Firebase
    LaunchedEffect(Unit) {

        crearCanalNotificacion(context, idCanal)

        FirebaseMessaging.getInstance().token
            .addOnCompleteListener { task ->

                if (task.isSuccessful) {

                    fcmToken = task.result

                    Log.d(
                        "FCM_TOKEN",
                        "Tu token es: $fcmToken"
                    )

                } else {

                    fcmToken = "No se pudo obtener el token"

                    Log.e(
                        "FCM_TOKEN",
                        "Error obteniendo el token",
                        task.exception
                    )
                }
            }
    }

    // Barra superior
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (notificationPayload == null) {
                            "Notificaciones y Push FCM"
                        } else {
                            "Detalle de notificación"
                        }
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->

        // Si recibimos información por Deep Link,
        // mostramos la pantalla de detalle.
        if (notificationPayload != null) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "¡Notificación recibida!",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {

                        Text(
                            text = notificationPayload.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = notificationPayload.message,
                            style = MaterialTheme.typography.bodyLarge
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Destino: ${notificationPayload.screen}",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        if (notificationPayload.itemId.isNotBlank()) {

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "ID recibido: ${notificationPayload.itemId}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Origen: ${notificationPayload.source}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onBackHome
                ) {
                    Text("Volver al inicio")
                }
            }

        } else {

            // Pantalla principal, como en el ejemplo del profesor
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "Tu Token de Firebase:",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Permitir seleccionar y copiar el token
                SelectionContainer {
                    Text(
                        text = fcmToken,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {

                        if (
                            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !permisoConcedido
                        ) {

                            permisoLauncher.launch(
                                Manifest.permission.POST_NOTIFICATIONS
                            )

                        } else {

                            mostrarNotificacion(
                                context = context,
                                idCanal = idCanal,
                                titulo = "Fase A",
                                mensaje = "¡Notificación Local Exitosa!",
                                screen = "detalle",
                                itemId = "local-001",
                                source = "local"
                            )
                        }
                    }
                ) {

                    Text("Lanzar Notificación Local")
                }
            }
        }
    }
}
