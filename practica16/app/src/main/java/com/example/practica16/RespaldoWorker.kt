package com.example.practica16

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

class RespaldoWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {

        val nombreArchivo = inputData.getString("NOMBRE_ARCHIVO")
            ?: "respaldo_general.db"

        return try {

            Log.d("RespaldoWorker", "Iniciando respaldo de $nombreArchivo")

            // Simulación del proceso de respaldo
            for (paso in 1..5) {

                delay(1000L)

                val porcentaje = paso * 20

                setProgress(
                    workDataOf("PROGRESO" to porcentaje)
                )

                Log.d("RespaldoWorker", "Progreso: $porcentaje%")
            }

            // Notificación al terminar
            mostrarNotificacion(nombreArchivo)

            val datosSalida = workDataOf(
                "RESULTADO" to
                        "El archivo $nombreArchivo se guardó correctamente."
            )

            Log.d("RespaldoWorker", "Respaldo completado")

            Result.success(datosSalida)

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            Log.e("RespaldoWorker", "Error durante el respaldo", e)

            Result.failure(
                workDataOf(
                    "RESULTADO" to "Error al realizar el respaldo: ${e.message}"
                )
            )
        }
    }

    private fun mostrarNotificacion(nombreArchivo: String) {

        val contexto = applicationContext

        val notificationManager =
            contexto.getSystemService(Context.NOTIFICATION_SERVICE)
                    as NotificationManager

        val canalId = "canal_workmanager_16"

        // Crear canal de notificaciones para Android 8 o superior
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val canal = NotificationChannel(
                canalId,
                "Tareas en Segundo Plano",
                NotificationManager.IMPORTANCE_HIGH
            )

            notificationManager.createNotificationChannel(canal)
        }

        // Comprobar permiso de notificaciones en Android 13+
        val tienePermiso =
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                    ContextCompat.checkSelfPermission(
                        contexto,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED

        if (tienePermiso) {

            val notificacion = NotificationCompat.Builder(
                contexto,
                canalId
            )
                .setSmallIcon(android.R.drawable.stat_sys_upload_done)
                .setContentTitle("Respaldo Completado")
                .setContentText(
                    "El archivo $nombreArchivo se guardó correctamente."
                )
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build()

            NotificationManagerCompat
                .from(contexto)
                .notify(16, notificacion)
        }
    }
}