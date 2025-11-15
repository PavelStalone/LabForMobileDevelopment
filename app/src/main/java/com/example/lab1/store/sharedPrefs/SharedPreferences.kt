package com.example.lab1.store.sharedPrefs

import android.content.Context
import androidx.core.content.edit

class SettingsSharedPreferences(
    private val context: Context
) {
    private val sharedPreferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    val notification = sharedPreferences.getBoolean(NOTIFICATION_KEY, false)

    fun setNotification(enabled: Boolean) {
        sharedPreferences.edit {
            putBoolean(NOTIFICATION_KEY, enabled)
        }
    }

    companion object {

        private const val NOTIFICATION_KEY = "settings.notification"
    }
}
