
package com.example.practica15

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {

    // Se ejecuta cuando Firebase genera o actualiza el token
    override fun onNewToken(token: String) {
        super.onNewToken(token)

        Log.d("FCM_TOKEN", "Nuevo token generado: $token")
    }

    // Se ejecuta cuando recibimos un mensaje de Firebase
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        Log.d("FCM_MENSAJE", "Mensaje recibido desde Firebase")

        // Obtener los datos del mensaje
        val data = remoteMessage.data

        // Obtener título y cuerpo.
        // Se priorizan los datos personalizados del Data Payload.
        val titulo = data["titulo_oculto"]
            ?: remoteMessage.notification?.title
            ?: "Notificación Push"

        val mensaje = data["mensaje_oculto"]
            ?: remoteMessage.notification?.body
            ?: "Tienes datos nuevos"

        // Obtener información para el Deep Link
        val screen = data["screen"] ?: "detalle"
        val itemId = data["itemId"] ?: ""

        // Mostrar información en Logcat
        Log.d("FCM_MENSAJE", "Título: $titulo")
        Log.d("FCM_MENSAJE", "Mensaje: $mensaje")
        Log.d("FCM_MENSAJE", "Destino: $screen")
        Log.d("FCM_MENSAJE", "ID recibido: $itemId")

        // Crear el canal y mostrar la notificación
        crearCanalNotificacion(
            this,
            ID_CANAL_NOTIFICACIONES
        )

        mostrarNotificacion(
            context = this,
            idCanal = ID_CANAL_NOTIFICACIONES,
            titulo = titulo,
            mensaje = mensaje,
            screen = screen,
            itemId = itemId,
            source = "push"
        )
    }
}
