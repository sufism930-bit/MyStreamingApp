package com.myapp.streamingapp

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "settings")

object ApiKeyManager {
    private val TMDB_KEY = stringPreferencesKey("tmdb_api_key")
    private val ONBOARDING_COMPLETE = booleanPreferencesKey("onboarding_complete")

    fun getTmdbKey(context: Context): Flow<String> {
        return context.dataStore.data.map { prefs ->
            prefs[TMDB_KEY] ?: ""
        }
    }

    suspend fun saveTmdbKey(context: Context, key: String) {
        context.dataStore.edit { prefs ->
            prefs[TMDB_KEY] = key
        }
    }

    fun hasCompletedOnboarding(context: Context): Flow<Boolean> {
        return context.dataStore.data.map { prefs ->
            prefs[ONBOARDING_COMPLETE] ?: false
        }
    }

    suspend fun completeGuestOnboarding(context: Context) {
        context.dataStore.edit { prefs ->
            prefs[ONBOARDING_COMPLETE] = true
        }
    }
}
