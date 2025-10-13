package com.example.lab1.domain.model.starwars

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Planet(
    val climate: String,
    val diameter: String,
    val gravity: String,
    val name: String,
    @SerialName("orbital_period") val orbitalPeriod: String,
    val population: String,
    @SerialName("rotation_period") val rotationPeriod: String,
    @SerialName("surface_water") val surfaceWater: String,
    val terrain: String,
): StarWarsData
