package com.example.lab1.store

import com.example.lab1.domain.model.starwars.StarWarsData
import kotlinx.serialization.Serializable

@Serializable
data class StarWarsCache(
    val types: Map<Int, Map<Int, List<StarWarsData>>>
)
