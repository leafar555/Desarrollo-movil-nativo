
package com.example.practica15

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

// Identificador del canal de notificaciones
const val ID_CANAL_NOTIFICACIONES = "canal_practica_15"

// Crear el canal de notificaciones
fun crearCanalNotificacion(context: Context, idCanal: String) {

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

        val nombre = "Canal Practica 15"
        val descripcion = "Canal de notificaciones locales y remotas"
        val importancia = NotificationManager.IMPORTANCE_HIGH

        val canal = NotificationChannel(
            idCanal,
            nombre,
            importancia
        ).apply {
            description = descripcion
        }

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        notificationManager.createNotificationChannel(canal)
    }
}

// Mostrar una notificación local o push
fun mostrarNotificacion(
    context: Context,
    idCanal: String,
    titulo: String,
    mensaje: String,
    screen: String = "detalle",
    itemId: String = "",
    source: String = "local"
) {

    // Comprobar el permiso de notificaciones en Android 13+
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

        val permiso = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        )

        if (permiso != PackageManager.PERMISSION_GRANTED) {
            return
        }
    }

    // Asegurar que el canal exista
    crearCanalNotificacion(context, idCanal)

    // Crear el Deep Link con la información de la notificación
    val deepLink = Uri.Builder()
        .scheme("practica15")
        .authority("notification")
        .appendQueryParameter("title", titulo)
        .appendQueryParameter("message", mensaje)
        .appendQueryParameter("screen", screen)
        .appendQueryParameter("itemId", itemId)
        .appendQueryParameter("source", source)
        .build()

    // Crear Intent para abrir MainActivity
    val intent = Intent(context, MainActivity::class.java).apply {
        action = Intent.ACTION_VIEW
        data = deepLink
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
    }

    val notificationId = (System.currentTimeMillis() % Int.MAX_VALUE).toInt()

    // Crear PendingIntent
    val pendingIntent = PendingIntent.getActivity(
        context,
        notificationId,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    // Construir la notificación
    val builder = NotificationCompat.Builder(context, idCanal)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle(titulo)
        .setContentText(mensaje)
        .setStyle(
            NotificationCompat.BigTextStyle().bigText(mensaje)
        )
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)

    // Mostrar la notificación
    NotificationManagerCompat.from(context).notify(
        notificationId,
        builder.build()
    )
}
