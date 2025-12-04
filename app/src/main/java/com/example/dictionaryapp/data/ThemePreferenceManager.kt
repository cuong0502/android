package com.example.dictionaryapp.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

class ThemePreferenceManager(private val context: Context) {
    companion object {
        val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
    }


    // Lấy trạng thái dark mode hiện tại
    val isDarkMode: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[IS_DARK_MODE] ?: false
    }

    // Lưu trạng thái dark mode
    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { settings ->
            settings[IS_DARK_MODE] = enabled
        }
    }
}