package com.myapp.streamingapp

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import java.util.UUID

val Context.dataStore by preferencesDataStore(name = "settings")

data class SmflixProfile(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "My Profile",
    val avatar: String = "🎬",
    val isKids: Boolean = false
)

object ApiKeyManager {
    private val TMDB_KEY = stringPreferencesKey("tmdb_api_key")
    private val ONBOARDING_COMPLETE = booleanPreferencesKey("onboarding_complete")
    private val PROFILE_SETUP_COMPLETE = booleanPreferencesKey("profile_setup_complete")
    private val APP_LANGUAGE = stringPreferencesKey("app_language")
    private val PROFILE_NAME = stringPreferencesKey("profile_name")
    private val PROFILE_AVATAR = stringPreferencesKey("profile_avatar")
    private val PROFILES_JSON = stringPreferencesKey("profiles_json")
    private val ACTIVE_PROFILE_ID = stringPreferencesKey("active_profile_id")
    private val gson = Gson()

    fun getTmdbKey(context: Context): Flow<String> = flow { emit(SecureVault.getSecret(context, "tmdb")) }
    suspend fun saveTmdbKey(context: Context, key: String) {
        check(SecureVault.setSecret(context, "tmdb", key)) { "Could not store TMDB key securely" }
    }
    suspend fun migrateLegacyTmdbKey(context: Context) {
        val legacy = context.dataStore.data.first()[TMDB_KEY].orEmpty()
        if (legacy.isNotBlank() && SecureVault.getSecret(context, "tmdb").isBlank()) {
            SecureVault.setSecret(context, "tmdb", legacy)
        }
        context.dataStore.edit { it.remove(TMDB_KEY) }
    }
    fun hasCompletedOnboarding(context: Context): Flow<Boolean> = context.dataStore.data.map { it[ONBOARDING_COMPLETE] ?: false }
    suspend fun completeGuestOnboarding(context: Context) { context.dataStore.edit { it[ONBOARDING_COMPLETE] = true } }
    fun hasCompletedProfileSetup(context: Context): Flow<Boolean> = context.dataStore.data.map { it[PROFILE_SETUP_COMPLETE] ?: false }
    fun getAppLanguage(context: Context): Flow<String> = context.dataStore.data.map { it[APP_LANGUAGE] ?: "English" }
    fun getProfileName(context: Context): Flow<String> = context.dataStore.data.map { it[PROFILE_NAME] ?: "My Profile" }
    fun getProfileAvatar(context: Context): Flow<String> = context.dataStore.data.map { it[PROFILE_AVATAR] ?: "🎬" }

    fun getProfiles(context: Context): Flow<List<SmflixProfile>> = context.dataStore.data.map { prefs ->
        val json = prefs[PROFILES_JSON]
        if (!json.isNullOrBlank()) parseProfiles(json) else listOf(
            SmflixProfile(id = "default-profile", name = prefs[PROFILE_NAME] ?: "My Profile", avatar = prefs[PROFILE_AVATAR] ?: "🎬")
        )
    }

    fun getActiveProfileId(context: Context): Flow<String> =
        context.dataStore.data.map { it[ACTIVE_PROFILE_ID] ?: "default-profile" }

    fun getWatchlist(context: Context, profileId: String): Flow<List<Movie>> =
        context.dataStore.data.map { prefs -> parseWatchlist(prefs[watchlistKey(profileId)]) }

    suspend fun addToWatchlist(context: Context, profileId: String, movie: Movie) {
        context.dataStore.edit { prefs ->
            val current = parseWatchlist(prefs[watchlistKey(profileId)])
            if (current.none { it.id == movie.id && (it.media_type ?: "movie") == (movie.media_type ?: "movie") }) {
                prefs[watchlistKey(profileId)] = gson.toJson(listOf(movie) + current)
            }
        }
    }

    suspend fun removeFromWatchlist(context: Context, profileId: String, movieId: Int, mediaType: String = "movie") {
        context.dataStore.edit { prefs ->
            val current = parseWatchlist(prefs[watchlistKey(profileId)])
            prefs[watchlistKey(profileId)] = gson.toJson(current.filterNot { it.id == movieId && (it.media_type ?: "movie") == mediaType })
        }
    }

    private fun watchlistKey(profileId: String) = stringPreferencesKey("watchlist_$profileId")

    private fun parseWatchlist(json: String?): List<Movie> = if (json.isNullOrBlank()) emptyList() else runCatching {
        val type = object : TypeToken<List<Movie>>() {}.type
        gson.fromJson<List<Movie>>(json, type).orEmpty()
    }.getOrDefault(emptyList())

    suspend fun saveProfileSetup(context: Context, language: String, name: String, avatar: String) {
        val initial = SmflixProfile(id = "default-profile", name = name, avatar = avatar)
        context.dataStore.edit {
            it[APP_LANGUAGE] = language
            it[PROFILE_NAME] = name
            it[PROFILE_AVATAR] = avatar
            it[PROFILES_JSON] = gson.toJson(listOf(initial))
            it[ACTIVE_PROFILE_ID] = initial.id
            it[PROFILE_SETUP_COMPLETE] = true
        }
    }

    suspend fun addProfile(context: Context, profile: SmflixProfile) {
        context.dataStore.edit { prefs ->
            val list = readProfiles(prefs[PROFILES_JSON], prefs[PROFILE_NAME], prefs[PROFILE_AVATAR])
            if (list.size < 6 && list.none { it.id == profile.id }) prefs[PROFILES_JSON] = gson.toJson(list + profile)
        }
    }

    suspend fun updateProfile(context: Context, profile: SmflixProfile) {
        context.dataStore.edit { prefs ->
            val list = readProfiles(prefs[PROFILES_JSON], prefs[PROFILE_NAME], prefs[PROFILE_AVATAR])
            prefs[PROFILES_JSON] = gson.toJson(list.map { if (it.id == profile.id) profile else it })
            if (profile.id == "default-profile") {
                prefs[PROFILE_NAME] = profile.name
                prefs[PROFILE_AVATAR] = profile.avatar
            }
        }
    }

    suspend fun deleteProfile(context: Context, id: String) {
        context.dataStore.edit { prefs ->
            val list = readProfiles(prefs[PROFILES_JSON], prefs[PROFILE_NAME], prefs[PROFILE_AVATAR])
            if (list.size > 1) {
                val remaining = list.filterNot { it.id == id }
                prefs[PROFILES_JSON] = gson.toJson(remaining)
                if (prefs[ACTIVE_PROFILE_ID] == id) prefs[ACTIVE_PROFILE_ID] = remaining.first().id
            }
        }
    }

    suspend fun selectProfile(context: Context, id: String) {
        context.dataStore.edit { it[ACTIVE_PROFILE_ID] = id }
    }

    private fun readProfiles(json: String?, legacyName: String?, legacyAvatar: String?): List<SmflixProfile> =
        if (!json.isNullOrBlank()) parseProfiles(json).ifEmpty {
            listOf(SmflixProfile(id = "default-profile", name = legacyName ?: "My Profile", avatar = legacyAvatar ?: "🎬"))
        } else listOf(SmflixProfile(id = "default-profile", name = legacyName ?: "My Profile", avatar = legacyAvatar ?: "🎬"))

    private fun parseProfiles(json: String): List<SmflixProfile> = runCatching {
        val type = object : TypeToken<List<SmflixProfile>>() {}.type
        gson.fromJson<List<SmflixProfile>>(json, type).orEmpty()
    }.getOrDefault(emptyList())
}
