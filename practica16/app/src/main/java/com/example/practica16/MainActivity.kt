package com.example.practica16

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.practica16.ui.theme.Practica16Theme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContent {

            Practica16Theme {

                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {

                    WorkManagerScreen()
                }
            }
        }
    }
}