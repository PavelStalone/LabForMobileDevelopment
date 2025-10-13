package com.example.lab1.network

import com.example.lab1.domain.model.starwars.People
import com.example.lab1.domain.model.starwars.Planet
import com.example.lab1.domain.model.starwars.Starship
import com.example.lab1.domain.model.starwars.Vehicle

interface StarWarsApi {

    suspend fun getPeoples(page: Int): Result<List<People>>
    suspend fun getPlanets(page: Int): Result<List<Planet>>
    suspend fun getStarships(page: Int): Result<List<Starship>>
    suspend fun getVehicles(page: Int): Result<List<Vehicle>>

    companion object {
        internal const val NETWORK_BASE_URL = "swapi.dev/api"
    }
}
