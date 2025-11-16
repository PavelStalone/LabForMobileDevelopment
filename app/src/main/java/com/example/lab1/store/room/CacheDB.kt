package com.example.lab1.store.room

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.lab1.store.room.entity.Cache

@TypeConverters(StarWarsConverter::class)
@Database(entities = [Cache::class], version = 1)
abstract class CacheDB : RoomDatabase() {

    abstract fun cacheDao(): CacheDao
}
