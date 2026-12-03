
package com.example.practica_13

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BurbujaScreen(sensorManager: SensorManager) {

    // Posicion de la burbuja
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    // Valores reales del acelerometro
    var ejeX by remember { mutableFloatStateOf(0f) }
    var ejeY by remember { mutableFloatStateOf(0f) }
    var ejeZ by remember { mutableFloatStateOf(0f) }

    // Estado de deteccion de sacudidas
    var shakeDetected by remember { mutableStateOf(false) }

    // Factor de sensibilidad del movimiento
    val sensibilidad = 50f

    // Limite de movimiento de la burbuja
    val radioMaximo = with(LocalDensity.current) {
        90.dp.toPx()
    }

    // Obtenemos el acelerometro del dispositivo
    val acelerometro = remember(sensorManager) {
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }

    // Registramos y liberamos el sensor
    DisposableEffect(sensorManager, acelerometro) {

        if (acelerometro == null) {

            onDispose { }

        } else {

            // Hilo independiente para recibir los datos del sensor
            val sensorThread = HandlerThread("SensorThread").apply {
                start()
            }

            val sensorHandler = Handler(sensorThread.looper)
            val mainHandler = Handler(Looper.getMainLooper())

            // Variables para controlar las sacudidas
            var lastShakeTime = 0L
            val shakeThreshold = 3.0f
            val shakeCooldown = 1000L

            val listener = object : SensorEventListener {

                override fun onSensorChanged(event: SensorEvent?) {

                    event?.let {

                        // Obtenemos los valores del acelerometro
                        val x = it.values[0]
                        val y = it.values[1]
                        val z = it.values[2]

                        // Calculamos el movimiento de la burbuja
                        val rawX = -x * sensibilidad
                        val rawY = y * sensibilidad

                        // Calculamos la distancia desde el centro
                        val distancia = sqrt(
                            (rawX * rawX) + (rawY * rawY)
                        )

                        // Limitamos el movimiento al circulo exterior
                        val movimientoX: Float
                        val movimientoY: Float

                        if (distancia > radioMaximo) {

                            val proporcion = radioMaximo / distancia

                            movimientoX = rawX * proporcion
                            movimientoY = rawY * proporcion

                        } else {

                            movimientoX = rawX
                            movimientoY = rawY

                        }

                        // Calculamos la fuerza de aceleracion vectorial
                        val aceleracionTotal = sqrt(
                            (x * x) + (y * y) + (z * z)
                        )

                        // Comparamos contra la gravedad y el umbral
                        val diferenciaGravedad = abs(
                            aceleracionTotal - SensorManager.GRAVITY_EARTH
                        )

                        val currentTime = System.currentTimeMillis()

                        val shake =
                            diferenciaGravedad > shakeThreshold &&
                                    (currentTime - lastShakeTime) > shakeCooldown

                        if (shake) {
                            lastShakeTime = currentTime
                        }

                        // Actualizamos la interfaz desde el hilo principal
                        mainHandler.post {

                            ejeX = x
                            ejeY = y
                            ejeZ = z

                            offsetX = movimientoX
                            offsetY = movimientoY

                            if (shake) {
                                shakeDetected = true
                            }
                        }
                    }
                }

                override fun onAccuracyChanged(
                    sensor: Sensor?,
                    accuracy: Int
                ) {
                    // No necesitamos modificar la precision
                }
            }

            // Registramos el acelerometro
            sensorManager.registerListener(
                listener,
                acelerometro,
                SensorManager.SENSOR_DELAY_GAME,
                sensorHandler
            )

            // Al cerrar la pantalla liberamos el sensor
            onDispose {
                sensorManager.unregisterListener(listener)
                sensorThread.quitSafely()
            }
        }
    }

    // El mensaje de sacudida desaparece despues de un momento
    LaunchedEffect(shakeDetected) {

        if (shakeDetected) {
            delay(1200)
            shakeDetected = false
        }
    }

    // Formato de los valores
    val textoX = String.format(Locale.US, "%.2f", ejeX)
    val textoY = String.format(Locale.US, "%.2f", ejeY)
    val textoZ = String.format(Locale.US, "%.2f", ejeZ)

    // Cambio visual cuando se detecta una sacudida
    val colorFondo = if (shakeDetected) {
        Color(0xFF4A2020)
    } else {
        Color.DarkGray
    }

    Scaffold(

        topBar = {

            TopAppBar(
                title = {
                    Text("Nivel de Burbuja")
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }

    ) { paddingValues ->

        Box(

            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(colorFondo),

            contentAlignment = Alignment.Center

        ) {

            if (acelerometro == null) {

                Text(
                    text = "Este dispositivo no cuenta con acelerometro",
                    color = Color.White,
                    fontSize = 18.sp
                )

            } else {

                // Circulo exterior del nivel de burbuja
                Box(

                    modifier = Modifier
                        .size(250.dp)
                        .border(4.dp, Color.White, CircleShape)
                        .background(Color.Black, CircleShape),

                    contentAlignment = Alignment.Center

                ) {

                    // Circulo rojo central
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .border(2.dp, Color.Red, CircleShape)
                    )

                    // Burbuja verde que se desplaza
                    Box(

                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    offsetX.roundToInt(),
                                    offsetY.roundToInt()
                                )
                            }
                            .size(40.dp)
                            .background(
                                Color(0xFF00FF00),
                                CircleShape
                            )
                    )
                }

                // Valores de los tres ejes y respuesta visual
                Column(

                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(24.dp),

                    horizontalAlignment = Alignment.CenterHorizontally

                ) {

                    if (shakeDetected) {

                        Text(
                            text = "¡Sacudida detectada!",
                            color = Color.Yellow,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "Eje X: $textoX",
                        color = Color.White,
                        fontSize = 20.sp
                    )

                    Text(
                        text = "Eje Y: $textoY",
                        color = Color.White,
                        fontSize = 20.sp
                    )

                    Text(
                        text = "Eje Z: $textoZ",
                        color = Color.White,
                        fontSize = 20.sp
                    )
                }
            }
        }
    }
}
