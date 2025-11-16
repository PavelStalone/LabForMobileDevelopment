package com.example.lab1.store.room.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.lab1.domain.model.starwars.StarWarsData

@Entity(tableName = "cache")
data class Cache(
    @PrimaryKey val type: Int,
    @ColumnInfo(name = "pagesCache") val pages: Map<Int, List<StarWarsData>>
)
