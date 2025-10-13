package com.example.lab1.domain.model.starwars

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Starship(
    @SerialName("cargo_capacity") val cargoCapacity: String,
    val consumables: String,
    @SerialName("cost_in_credits") val costInCredits: String,
    val crew: String,
    @SerialName("hyperdrive_rating") val hyperdriveRating: String,
    val length: String,
    val manufacturer: String,
    val model: String,
    val name: String,
    val passengers: String,
    @SerialName("starship_class") val starshipClass: String,
) : StarWarsData
