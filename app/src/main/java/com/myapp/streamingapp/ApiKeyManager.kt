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
    private val PROFILE_SETUP_COMPLETE = booleanPreferencesKey("profile_setup_complete")
    private val APP_LANGUAGE = stringPreferencesKey("app_language")
    private val PROFILE_NAME = stringPreferencesKey("profile_name")
    private val PROFILE_AVATAR = stringPreferencesKey("profile_avatar")

    fun getTmdbKey(context: Context): Flow<String> =
        context.dataStore.data.map { it[TMDB_KEY] ?: "" }

    suspend fun saveTmdbKey(context: Context, key: String) {
        context.dataStore.edit { it[TMDB_KEY] = key }
    }

    fun hasCompletedOnboarding(context: Context): Flow<Boolean> =
        context.dataStore.data.map { it[ONBOARDING_COMPLETE] ?: false }

    suspend fun completeGuestOnboarding(context: Context) {
        context.dataStore.edit { it[ONBOARDING_COMPLETE] = true }
    }

    fun hasCompletedProfileSetup(context: Context): Flow<Boolean> =
        context.dataStore.data.map { it[PROFILE_SETUP_COMPLETE] ?: false }

    fun getAppLanguage(context: Context): Flow<String> =
        context.dataStore.data.map { it[APP_LANGUAGE] ?: "English" }

    fun getProfileName(context: Context): Flow<String> =
        context.dataStore.data.map { it[PROFILE_NAME] ?: "My Profile" }

    fun getProfileAvatar(context: Context): Flow<String> =
        context.dataStore.data.map { it[PROFILE_AVATAR] ?: "🎬" }

    suspend fun saveProfileSetup(context: Context, language: String, name: String, avatar: String) {
        context.dataStore.edit {
            it[APP_LANGUAGE] = language
            it[PROFILE_NAME] = name
            it[PROFILE_AVATAR] = avatar
            it[PROFILE_SETUP_COMPLETE] = true
        }
    }
}
