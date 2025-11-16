package com.example.lab1.store.room

import androidx.room.TypeConverter
import com.example.lab1.domain.model.starwars.StarWarsData
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

private val listSerializer = ListSerializer(StarWarsData.serializer())

private val mapSerializer = MapSerializer(Int.serializer(), listSerializer)

object StarWarsConverter {

    @TypeConverter
    fun fromData(data: StarWarsData?): String? = data?.let {
        Json.encodeToString(StarWarsData.serializer(), it)
    }

    @TypeConverter
    fun toData(data: String?): StarWarsData? = data?.let {
        Json.decodeFromString(StarWarsData.serializer(), it)
    }

    @TypeConverter
    fun fromMap(value: Map<Int, List<StarWarsData>>?): String? {
        if (value == null) return null
        return Json.encodeToString(mapSerializer, value)
    }

    @TypeConverter
    fun toMap(value: String?): Map<Int, List<StarWarsData>> {
        if (value.isNullOrEmpty()) return emptyMap()
        return Json.decodeFromString(mapSerializer, value)
    }
}
