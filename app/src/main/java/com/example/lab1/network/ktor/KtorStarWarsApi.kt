package com.example.lab1.network.ktor

import android.util.Log
import com.example.lab1.domain.model.starwars.People
import com.example.lab1.domain.model.starwars.Planet
import com.example.lab1.domain.model.starwars.StarWarsData
import com.example.lab1.domain.model.starwars.Starship
import com.example.lab1.domain.model.starwars.Vehicle
import com.example.lab1.network.StarWarsApi
import com.example.lab1.network.StarWarsApi.Companion.NETWORK_BASE_URL
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.DEFAULT
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.ContentType
import io.ktor.http.URLProtocol
import io.ktor.http.contentType
import io.ktor.http.path
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.time.Duration.Companion.seconds

class KtorStarWarsApi : StarWarsApi {

    private val json = Json {
        isLenient = true
        ignoreUnknownKeys = true
    }

    private val client: HttpClient by lazy {
        HttpClient(engine = OkHttp.create()) {
            install(ContentNegotiation) { json(json) }

            install(HttpTimeout) {
                connectTimeoutMillis = 20.seconds.inWholeMilliseconds
                requestTimeoutMillis = 60.seconds.inWholeMilliseconds
                socketTimeoutMillis = 20.seconds.inWholeMilliseconds
            }

            install(Logging) {
                logger = Logger.DEFAULT
                level = LogLevel.ALL
            }
        }
    }

    override suspend fun getPeoples(page: Int): Result<List<People>> = runCatching {
        client.get {
            url {
                host = NETWORK_BASE_URL
                protocol = URLProtocol.HTTPS
                contentType(ContentType.Application.Json)
                path("people")
                parameter("page", page)
            }
        }.let { response ->
            Log.d("Ktor Response", response.body())

            response.body<Response<People>>().results
        }
    }.onFailure { exception ->
        Log.e("Error", exception.message.toString())
    }

    override suspend fun getPlanets(page: Int): Result<List<Planet>> = runCatching {
        client.get {
            url {
                host = NETWORK_BASE_URL
                protocol = URLProtocol.HTTPS
                contentType(ContentType.Application.Json)
                path("planets")
                parameter("page", page)
            }
        }.let { response ->
            Log.d("Ktor Response", response.body())

            response.body<Response<Planet>>().results
        }
    }.onFailure { exception ->
        Log.e("Error", exception.message.toString())
    }

    override suspend fun getStarships(page: Int): Result<List<Starship>> = runCatching {
        client.get {
            url {
                host = NETWORK_BASE_URL
                protocol = URLProtocol.HTTPS
                contentType(ContentType.Application.Json)
                path("starships")
                parameter("page", page)
            }
        }.let { response ->
            Log.d("Ktor Response", response.body())

            response.body<Response<Starship>>().results
        }
    }.onFailure { exception ->
        Log.e("Error", exception.message.toString())
    }

    override suspend fun getVehicles(page: Int): Result<List<Vehicle>> = runCatching {
        client.get {
            url {
                host = NETWORK_BASE_URL
                protocol = URLProtocol.HTTPS
                contentType(ContentType.Application.Json)
                path("vehicles")
                parameter("page", page)
            }
        }.let { response ->
            Log.d("Ktor Response", response.body())

            response.body<Response<Vehicle>>().results
        }
    }.onFailure { exception ->
        Log.e("Error", exception.message.toString())
    }
}

@Serializable
private data class Response<T : StarWarsData>(
    val count: Int,
    val results: List<T>
)
