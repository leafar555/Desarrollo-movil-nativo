
package com.example.practica12

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.practica12.presentation.PokeViewModel
import com.example.practica12.presentation.TypesScreen
import com.example.practica12.presentation.PokemonsByTypeScreen
import com.example.practica12.presentation.PokemonDetailScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContent {

            // ViewModel compartido entre las pantallas
            val pokeViewModel: PokeViewModel = viewModel()

            // Controlador de navegación
            val navController = rememberNavController()

            MaterialTheme {

                NavHost(
                    navController = navController,
                    startDestination = "types"
                ) {

                    // Pantalla 1: Tipos
                    composable("types") {

                        TypesScreen(pokeViewModel) { typeId ->

                            navController.navigate(
                                "pokemons/$typeId"
                            )
                        }
                    }

                    // Pantalla 2: Pokémon por tipo
                    composable("pokemons/{typeId}") { entry ->

                        val typeId =
                            entry.arguments?.getString("typeId") ?: "1"

                        PokemonsByTypeScreen(
                            viewModel = pokeViewModel,
                            typeId = typeId
                        ) { pokemonId ->

                            navController.navigate(
                                "detail/$pokemonId"
                            )
                        }
                    }

                    // Pantalla 3: Detalle del Pokémon
                    composable("detail/{pokemonId}") { entry ->

                        val pokemonId =
                            entry.arguments?.getString("pokemonId") ?: "25"

                        PokemonDetailScreen(
                            viewModel = pokeViewModel,
                            pokeId = pokemonId
                        )
                    }
                }
            }
        }
    }
}
