package com.example.lab1

import android.app.Application
import androidx.room.Room
import com.example.lab1.store.room.CacheDB

class App : Application() {

    lateinit var db: CacheDB
        private set

    override fun onCreate() {
        super.onCreate()

        db = Room.databaseBuilder(
            this,
            CacheDB::class.java, "caches"
        ).build()
    }
}
