
package com.example.practica12.data

import com.google.gson.annotations.SerializedName

// Recurso general: contiene nombre y URL del elemento
data class NamedResource(
    val name: String,
    val url: String
) {
    // Obtenemos el ID a partir de la URL
    val id: String
        get() = url.trimEnd('/').substringAfterLast('/')
}

// Respuesta de la lista de tipos
data class TypeListResponse(
    val results: List<NamedResource>
)

// Respuesta con los Pokémon de un tipo
data class TypeDetailResponse(
    val pokemon: List<PokemonSlot>
)

data class PokemonSlot(
    val pokemon: NamedResource
)

// Información completa de un Pokémon
data class PokemonDetailResponse(
    val id: Int,
    val name: String,
    val height: Int,
    val weight: Int,
    val stats: List<StatSlot>,
    val types: List<TypeSlot>
)

// Estadísticas del Pokémon
data class StatSlot(
    @SerializedName("base_stat")
    val baseStat: Int,
    val stat: NamedResource
)

// Tipos del Pokémon
data class TypeSlot(
    val type: NamedResource
)
