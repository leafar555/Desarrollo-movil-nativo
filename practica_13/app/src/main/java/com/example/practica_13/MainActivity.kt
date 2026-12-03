
package com.example.practica_13

import android.content.Context
import android.hardware.SensorManager
import android.os.Bundle

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        // Obtenemos el servicio nativo de sensores de Android
        val sensorManager = getSystemService(
            Context.SENSOR_SERVICE
        ) as SensorManager

        // Configuramos la interfaz
        setContent {

            MaterialTheme {

                BurbujaScreen(
                    sensorManager = sensorManager
                )
            }
        }
    }
}
