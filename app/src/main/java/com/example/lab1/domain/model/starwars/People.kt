package com.example.lab1.domain.model.starwars

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class People(
    @SerialName("birth_year") val birthYear: String,
    @SerialName("eye_color") val eyeColor: String,
    val gender: String,
    @SerialName("hair_color") val hairColor: String,
    val height: String,
    val mass: String,
    val name: String,
): StarWarsData