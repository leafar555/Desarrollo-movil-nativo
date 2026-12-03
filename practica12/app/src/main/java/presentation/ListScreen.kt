
package com.example.practica12.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight

// Pantalla 1: tipos de Pokémon
@Composable
fun TypesScreen(
    viewModel: PokeViewModel,
    onTypeClick: (String) -> Unit
) {

    val state = viewModel.typesState.value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "POKÉDEX",
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Text(
            text = "Selecciona un tipo de Pokémon",
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(16.dp))

        when {

            state.isLoading -> {
                ListLoadingContent(
                    Modifier.weight(1f)
                )
            }

            state.error != null -> {
                ListErrorContent(
                    message = state.error,
                    onRetry = { viewModel.loadTypes() },
                    modifier = Modifier.weight(1f)
                )
            }

            else -> {

                LazyColumn(
                    modifier = Modifier.weight(1f)
                ) {

                    items(
                        items = state.data.orEmpty(),
                        key = { it.name }
                    ) { type ->

                        ListItemPoke(
                            text = type.name.uppercase(),
                            onClick = {
                                onTypeClick(type.id)
                            }
                        )
                    }
                }
            }
        }
    }
}

// Pantalla 2: Pokémon pertenecientes a un tipo
@Composable
fun PokemonsByTypeScreen(
    viewModel: PokeViewModel,
    typeId: String,
    onPokemonClick: (String) -> Unit
) {

    LaunchedEffect(typeId) {
        viewModel.loadPokemonsByType(typeId)
    }

    val state = viewModel.pokemonsState.value

    val typeName = viewModel.typesState.value.data
        ?.firstOrNull { it.id == typeId }
        ?.name
        ?: "tipo $typeId"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "POKÉMON",
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Text(
            text = "Tipo: ${typeName.uppercase()}",
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(16.dp))

        when {

            state.isLoading -> {
                ListLoadingContent(
                    Modifier.weight(1f)
                )
            }

            state.error != null -> {
                ListErrorContent(
                    message = state.error,
                    onRetry = {
                        viewModel.loadPokemonsByType(typeId)
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            else -> {

                val pokemonList = state.data.orEmpty()
                    .sortedBy {
                        it.id.toIntOrNull() ?: Int.MAX_VALUE
                    }

                LazyColumn(
                    modifier = Modifier.weight(1f)
                ) {

                    items(
                        items = pokemonList,
                        key = { it.name }
                    ) { pokemon ->

                        ListItemPoke(
                            text = "#${pokemon.id} - ${pokemon.name.uppercase()}",
                            onClick = {
                                onPokemonClick(pokemon.id)
                            }
                        )
                    }
                }
            }
        }
    }
}

// Elemento visual reutilizable
@Composable
fun ListItemPoke(
    text: String,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {

        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Pokébola creada con componentes de Compose
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(Color.Red, CircleShape)
                    .border(2.dp, Color.Black, CircleShape),
                contentAlignment = Alignment.Center
            ) {

                Box(
                    modifier = Modifier
                        .size(11.dp)
                        .background(Color.White, CircleShape)
                        .border(2.dp, Color.Black, CircleShape)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// Indicador de carga
@Composable
fun ListLoadingContent(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

// Mensaje de error con botón para volver a intentar
@Composable
fun ListErrorContent(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(message)

        Spacer(modifier = Modifier.height(12.dp))

        Button(onClick = onRetry) {
            Text("Reintentar")
        }
    }
}
