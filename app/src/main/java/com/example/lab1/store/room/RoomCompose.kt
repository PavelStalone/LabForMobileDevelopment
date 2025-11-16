package com.example.lab1.store.room

import androidx.compose.runtime.compositionLocalOf

val LocalCacheDB = compositionLocalOf<CacheDB> { error("Not initialized") }