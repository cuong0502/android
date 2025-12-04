package com.example.dictionaryapp.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.example.dictionaryapp.model.TranslatedWord
import kotlinx.coroutines.flow.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

private val Context.dataStore by preferencesDataStore("dictionary_preferences")
object DictionaryPreferences {
    private val HISTORY_KEY = stringSetPreferencesKey("history")
    private val FAVORITES_KEY = stringSetPreferencesKey("favorites")

    suspend fun saveWord(context: Context, word: TranslatedWord) {
        context.dataStore.edit { prefs ->
            val list = prefs[HISTORY_KEY]?.toMutableSet() ?: mutableSetOf()
            list.add(Json.encodeToString(word))
            prefs[HISTORY_KEY] = list
        }
    }

    fun getHistory(context: Context): Flow<List<TranslatedWord>> =
        context.dataStore.data.map { prefs ->
            prefs[HISTORY_KEY]?.mapNotNull {
                runCatching { Json.decodeFromString<TranslatedWord>(it) }.getOrNull()
            } ?: emptyList()
        }

    fun getFavorites(context: Context): Flow<Set<String>> =
        context.dataStore.data.map { prefs -> prefs[FAVORITES_KEY] ?: emptySet() }

    suspend fun toggleFavorite(context: Context, word: String) {
        context.dataStore.edit { prefs ->
            val set = prefs[FAVORITES_KEY]?.toMutableSet() ?: mutableSetOf()
            if (!set.add(word)) set.remove(word)
            prefs[FAVORITES_KEY] = set
        }
    }

    suspend fun removeWord(context: Context, original: String) {
        context.dataStore.edit { prefs ->
            val updated = prefs[HISTORY_KEY]?.filterNot {
                Json.decodeFromString<TranslatedWord>(it).original == original
            }?.toSet()
            if (updated != null) prefs[HISTORY_KEY] = updated
        }
    }

    suspend fun clearAll(context: Context) {
        context.dataStore.edit { prefs -> prefs.remove(HISTORY_KEY) }
    }

}
