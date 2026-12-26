package com.myapp.streamingapp

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

object SmflixSettingsStore {
    fun value(context: Context, key: String, default: String): Flow<String> =
        context.dataStore.data.map { it[stringPreferencesKey("smflix_pref_$key")] ?: default }

    suspend fun set(context: Context, key: String, value: String) {
        context.dataStore.edit { it[stringPreferencesKey("smflix_pref_$key")] = value }
    }
}
