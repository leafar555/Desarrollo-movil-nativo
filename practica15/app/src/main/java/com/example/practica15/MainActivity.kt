
package com.example.practica15

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableStateOf
import com.example.practica15.ui.theme.Practica15Theme

// Información recibida desde una notificación
data class NotificationPayload(
    val title: String,
    val message: String,
    val screen: String,
    val itemId: String,
    val source: String
)

class MainActivity : ComponentActivity() {

    // Mantener los datos recibidos para actualizar Compose
    private val notificationPayload =
        mutableStateOf<NotificationPayload?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Revisar si la aplicación fue abierta mediante una notificación
        notificationPayload.value = obtenerPayload(intent)

        setContent {

            Practica15Theme {

                NotificacionScreen(
                    notificationPayload = notificationPayload.value,
                    onBackHome = {
                        notificationPayload.value = null
                    }
                )
            }
        }
    }

    // Se ejecuta cuando la aplicación ya está abierta
    // y el usuario toca otra notificación.
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)

        setIntent(intent)

        notificationPayload.value = obtenerPayload(intent)
    }

    // Obtener los datos del Deep Link o de los extras de Firebase
    private fun obtenerPayload(intent: Intent?): NotificationPayload? {

        if (intent == null) {
            return null
        }

        val uri = intent.data
        val extras = intent.extras

        // Comprobar si se abrió mediante nuestro Deep Link
        val esDeepLink =
            uri?.scheme == "practica15" &&
                    uri.host == "notification"

        // Comprobar si Firebase entregó datos adicionales
        val contieneDataPayload = listOf(
            "titulo_oculto",
            "mensaje_oculto",
            "screen",
            "itemId",
            "source"
        ).any { key ->
            extras?.containsKey(key) == true
        }

        if (!esDeepLink && !contieneDataPayload) {
            return null
        }

        // Buscar primero en la URI y después en los extras
        fun obtenerValor(
            queryKey: String,
            vararg extraKeys: String
        ): String? {

            uri?.getQueryParameter(queryKey)?.let {
                return it
            }

            for (key in extraKeys) {

                val value = extras?.get(key)?.toString()

                if (!value.isNullOrBlank()) {
                    return value
                }
            }

            return null
        }

        return NotificationPayload(
            title = obtenerValor(
                "title",
                "titulo_oculto",
                "title"
            ) ?: "Notificación Push",

            message = obtenerValor(
                "message",
                "mensaje_oculto",
                "body"
            ) ?: "Has recibido una notificación.",

            screen = obtenerValor(
                "screen",
                "screen"
            ) ?: "detalle",

            itemId = obtenerValor(
                "itemId",
                "itemId"
            ) ?: "",

            source = obtenerValor(
                "source",
                "source"
            ) ?: "firebase"
        )
    }
}
