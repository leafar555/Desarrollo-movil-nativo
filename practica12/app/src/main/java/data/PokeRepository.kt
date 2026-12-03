
package com.example.practica12.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Cliente central de Retrofit
object RetrofitClient {

    private const val BASE_URL =
        "https://pokeapi.co/api/v2/"

    val pokeApi: PokeApi by lazy {

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
            .create(PokeApi::class.java)
    }
}

// Repositorio de Pokémon
class PokeRepository {

    private val api = RetrofitClient.pokeApi

    // Obtener los tipos
    suspend fun getTypes(): List<NamedResource> {
        return api.getTypes().results
    }

    // Obtener los Pokémon de un tipo
    suspend fun getPokemonsByType(
        id: String
    ): List<NamedResource> {

        return api.getPokemonsByType(id)
            .pokemon
            .map { it.pokemon }
    }

    // Obtener los detalles de un Pokémon
    suspend fun getPokemonDetail(
        id: String
    ): PokemonDetailResponse {

        return api.getPokemonDetail(id)
    }
}
