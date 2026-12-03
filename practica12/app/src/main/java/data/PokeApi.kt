
package com.example.practica12.data

import retrofit2.http.GET
import retrofit2.http.Path

interface PokeApi {

    // Obtener todos los tipos de Pokémon
    @GET("type?limit=100")
    suspend fun getTypes(): TypeListResponse

    // Obtener los Pokémon de un tipo específico
    @GET("type/{id}")
    suspend fun getPokemonsByType(
        @Path("id") id: String
    ): TypeDetailResponse

    // Obtener el detalle de un Pokémon
    @GET("pokemon/{id}")
    suspend fun getPokemonDetail(
        @Path("id") id: String
    ): PokemonDetailResponse
}
