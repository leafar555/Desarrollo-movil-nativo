
package com.example.practica12.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.practica12.data.PokemonDetailResponse

// Obtener el color de la carta según su tipo
private fun getTypeColor(type: String): Color {

    return when (type.lowercase()) {

        "grass", "bug" ->
            Color(0xFF78C850)

        "fire" ->
            Color(0xFFF08030)

        "water", "ice" ->
            Color(0xFF6890F0)

        "electric" ->
            Color(0xFFFFCE4B)

        "psychic", "poison", "ghost" ->
            Color(0xFFA040A0)

        "fighting", "rock", "ground" ->
            Color(0xFFC03028)

        "fairy" ->
            Color(0xFFEE99AC)

        "dark" ->
            Color(0xFF705848)

        "steel" ->
            Color(0xFFB8B8D0)

        "dragon" ->
            Color(0xFF7038F8)

        else ->
            Color(0xFFA8A878)
    }
}

// Pantalla de detalle del Pokémon
@Composable
fun PokemonDetailScreen(
    viewModel: PokeViewModel,
    pokeId: String
) {

    LaunchedEffect(pokeId) {
        viewModel.loadPokemonDetail(pokeId)
    }

    val state = viewModel.pokemonDetailState.value

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF282828))
    ) {

        when {

            state.isLoading -> {

                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            state.error != null -> {

                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = state.error,
                        color = Color.White
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Button(
                        onClick = {
                            viewModel.loadPokemonDetail(pokeId)
                        }
                    ) {
                        Text("Reintentar")
                    }
                }
            }

            state.data != null -> {

                PokemonTradingCard(
                    pokemon = state.data
                )
            }
        }
    }
}

// Diseño de carta inspirado en TCG
@Composable
private fun PokemonTradingCard(
    pokemon: PokemonDetailResponse
) {

    val mainType = pokemon.types
        .firstOrNull()
        ?.type
        ?.name ?: "normal"

    val cardColor = getTypeColor(mainType)

    val hp = pokemon.stats
        .find { it.stat.name == "hp" }
        ?.baseStat ?: 0

    val imageUrl =
        "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/${pokemon.id}.png"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = cardColor
            ),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 12.dp
            )
        ) {

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                // Nombre y HP
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = pokemon.name.uppercase(),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.Black
                    )

                    Text(
                        text = "HP $hp",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                Text(
                    text = "TIPO: ${pokemon.types.joinToString(" / ") { it.type.name.uppercase() }}",
                    fontWeight = FontWeight.Bold,
                    color = Color.DarkGray
                )

                Spacer(
                    modifier = Modifier.height(14.dp)
                )

                // Imagen oficial obtenida desde Internet
                AsyncImage(
                    model = imageUrl,
                    contentDescription = pokemon.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White),
                    contentScale = ContentScale.Fit
                )

                Spacer(
                    modifier = Modifier.height(14.dp)
                )

                Divider(
                    color = Color.Black,
                    thickness = 2.dp
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                // Estadísticas del Pokémon
                Text(
                    text = "ESTADÍSTICAS (ATAQUES)",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                    color = Color.Black
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                pokemon.stats
                    .filter { it.stat.name != "hp" }
                    .forEach { stat ->

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {

                            Text(
                                text = stat.stat.name
                                    .replace("-", " ")
                                    .uppercase(),
                                fontWeight = FontWeight.Medium,
                                color = Color.DarkGray
                            )

                            Text(
                                text = stat.baseStat.toString(),
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.Black
                            )
                        }
                    }

                Spacer(
                    modifier = Modifier.height(10.dp)
                )

                Divider(
                    color = Color.Black,
                    thickness = 1.dp
                )

                Spacer(
                    modifier = Modifier.height(10.dp)
                )

                // Información adicional
                Text(
                    text = "ALTURA: ${pokemon.height / 10.0} m",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "PESO: ${pokemon.weight / 10.0} kg",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
