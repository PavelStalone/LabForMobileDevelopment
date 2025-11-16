package com.example.lab1.store.room

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.lab1.store.room.entity.Cache
import kotlinx.coroutines.flow.Flow

@Dao
interface CacheDao {
    @Query("SELECT * FROM cache")
    fun getAll(): Flow<List<Cache>>

    @Query("SELECT * FROM cache WHERE type = :type")
    fun getByType(type: Int): Flow<Cache?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(cache: Cache)

    @Delete
    suspend fun delete(cache: Cache)
}
