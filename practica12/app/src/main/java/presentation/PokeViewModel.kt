
package com.example.practica12.presentation

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practica12.data.NamedResource
import com.example.practica12.data.PokemonDetailResponse
import com.example.practica12.data.PokeRepository
import kotlinx.coroutines.launch

// Estado general de las peticiones
data class ResourceState<T>(
    val isLoading: Boolean = false,
    val data: T? = null,
    val error: String? = null
)

class PokeViewModel : ViewModel() {

    private val repository = PokeRepository()

    // Estados de cada pantalla
    val typesState = mutableStateOf(
        ResourceState<List<NamedResource>>(
            isLoading = true
        )
    )

    val pokemonsState = mutableStateOf(
        ResourceState<List<NamedResource>>()
    )

    val pokemonDetailState = mutableStateOf(
        ResourceState<PokemonDetailResponse>()
    )

    init {
        loadTypes()
    }

    // Cargar los tipos
    fun loadTypes() {

        viewModelScope.launch {

            typesState.value = ResourceState(
                isLoading = true
            )

            try {
                val result = repository.getTypes()

                typesState.value = ResourceState(
                    data = result
                )

            } catch (e: Exception) {

                typesState.value = ResourceState(
                    error = "No se pudieron cargar los tipos. Comprueba tu conexión."
                )
            }
        }
    }

    // Cargar Pokémon por tipo
    fun loadPokemonsByType(id: String) {

        pokemonsState.value = ResourceState(
            isLoading = true
        )

        viewModelScope.launch {

            try {
                val result =
                    repository.getPokemonsByType(id)

                pokemonsState.value = ResourceState(
                    data = result
                )

            } catch (e: Exception) {

                pokemonsState.value = ResourceState(
                    error = "No se pudieron cargar los Pokémon."
                )
            }
        }
    }

    // Cargar detalle del Pokémon
    fun loadPokemonDetail(id: String) {

        pokemonDetailState.value = ResourceState(
            isLoading = true
        )

        viewModelScope.launch {

            try {
                val result =
                    repository.getPokemonDetail(id)

                pokemonDetailState.value = ResourceState(
                    data = result
                )

            } catch (e: Exception) {

                pokemonDetailState.value = ResourceState(
                    error = "No se pudo cargar el Pokémon."
                )
            }
        }
    }
}
