package com.example.lab1.store.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsDataStore(
    private val context: Context
) {

    val currentTheme = context.dataStore.data.map { preferences ->
        preferences[THEME_KEY] ?: false
    }

    suspend fun setTheme(enabled: Boolean) {
        context.dataStore.edit { preferences -> preferences[THEME_KEY] = enabled }
    }

    companion object {

        private val THEME_KEY = booleanPreferencesKey("settings.theme")
    }
}
