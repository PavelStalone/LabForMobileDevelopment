package com.example.lab1.domain.model.starwars

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.lab1.R
import com.example.lab1.ui.component.ApiResponse
import kotlinx.serialization.Serializable

@Serializable
sealed interface StarWarsData

fun StarWarsData.asResponse(): ApiResponse = object : ApiResponse {

    override val id: Any = when (this@asResponse) {
        is People -> name
        is Planet -> name
        is Starship -> name
        is Vehicle -> model
    }

    @Composable
    override fun Content(modifier: Modifier) {
        SpecialCard(
            modifier = modifier,
            image = R.drawable.boba_fett,
            label = id.toString(),
            description = buildString {
                when (this@asResponse) {
                    is People -> {
                        appendLine("name: $name")
                        appendLine("birthYear: $birthYear")
                        appendLine("eyeColor: $eyeColor")
                        appendLine("gender: $gender")
                        appendLine("hairColor: $hairColor")
                        appendLine("height: $height")
                        appendLine("mass: $mass")
                    }

                    is Planet -> {
                        appendLine("name: $name")
                        appendLine("climate: $climate")
                        appendLine("diameter: $diameter")
                        appendLine("gravity: $gravity")
                        appendLine("orbitalPeriod: $orbitalPeriod")
                        appendLine("population: $population")
                        appendLine("rotationPeriod: $rotationPeriod")
                        appendLine("surfaceWater: $surfaceWater")
                        appendLine("terrain: $terrain")
                    }

                    is Starship -> {
                        appendLine("name: $name")
                        appendLine("cargoCapacity: $cargoCapacity")
                        appendLine("consumables: $consumables")
                        appendLine("costInCredits: $costInCredits")
                        appendLine("crew: $crew")
                        appendLine("hyperdriveRating: $hyperdriveRating")
                        appendLine("length: $length")
                        appendLine("manufacturer: $manufacturer")
                        appendLine("model: $model")
                        appendLine("passengers: $passengers")
                        appendLine("starshipClass: $starshipClass")
                    }

                    is Vehicle -> {
                        appendLine("model: $model")
                        appendLine("cargoCapacity: $cargoCapacity")
                        appendLine("consumables: $consumables")
                        appendLine("costInCredits: $costInCredits")
                        appendLine("crew: $crew")
                        appendLine("length: $length")
                        appendLine("manufacturer: $manufacturer")
                        appendLine("maxAtmospheringSpeed: $maxAtmospheringSpeed")
                        appendLine("passengers: $passengers")
                        appendLine("vehicleClass: $vehicleClass")
                    }
                }
            }
        )
    }
}

@Composable
private fun SpecialCard(
    @DrawableRes image: Int,
    label: String,
    description: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp)
    ) {
        Image(
            modifier = Modifier
                .height(200.dp)
                .fillMaxWidth(),
            contentScale = ContentScale.Crop,
            painter = painterResource(image),
            contentDescription = null,
        )
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}
