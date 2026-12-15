package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "smart_hospital_prefs")

class LanguagePreferences(private val context: Context) {
    private val keyIsGujarati = booleanPreferencesKey("is_gujarati")

    val isGujarati: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[keyIsGujarati] ?: true
    }

    suspend fun setGujarati(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[keyIsGujarati] = enabled
        }
    }
}
