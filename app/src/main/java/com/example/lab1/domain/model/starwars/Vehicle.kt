package com.example.lab1.domain.model.starwars

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Vehicle(
    @SerialName("cargo_capacity") val cargoCapacity: String,
    val consumables: String,
    @SerialName("cost_in_credits") val costInCredits: String,
    val crew: String,
    val length: String,
    val manufacturer: String,
    @SerialName("max_atmosphering_speed") val maxAtmospheringSpeed: String,
    val model: String,
    val passengers: String,
    @SerialName("vehicle_class") val vehicleClass: String,
): StarWarsData
