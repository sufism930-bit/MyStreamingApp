package com.myapp.streamingapp

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

object SmflixUiPreferences {
    private val refreshRateKey = stringPreferencesKey("ui_refresh_rate")
    private val hapticIntensityKey = stringPreferencesKey("ui_haptic_intensity")
    private val animationModeKey = stringPreferencesKey("ui_animation_mode")
    private val logoVariantKey = stringPreferencesKey("ui_logo_variant")

    fun refreshRate(context: Context): Flow<String> =
        context.dataStore.data.map { it[refreshRateKey] ?: "Auto" }

    suspend fun setRefreshRate(context: Context, value: String) {
        context.dataStore.edit { it[refreshRateKey] = value }
    }

    fun hapticIntensity(context: Context): Flow<String> =
        context.dataStore.data.map { it[hapticIntensityKey] ?: "Strong" }

    suspend fun setHapticIntensity(context: Context, value: String) {
        context.dataStore.edit { it[hapticIntensityKey] = value }
    }

    fun animationMode(context: Context): Flow<String> =
        context.dataStore.data.map { it[animationModeKey] ?: "On" }

    suspend fun setAnimationMode(context: Context, value: String) {
        context.dataStore.edit { it[animationModeKey] = value }
    }

    fun logoVariant(context: Context): Flow<String> =
        context.dataStore.data.map { it[logoVariantKey] ?: "violet" }

    suspend fun setLogoVariant(context: Context, value: String) {
        context.dataStore.edit { it[logoVariantKey] = value }
    }
}

object SmflixHaptics {
    fun perform(context: Context, intensity: String, strong: Boolean = false) {
        if (intensity == "Off") return
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
        val duration = when {
            intensity == "Strong" && strong -> 42L
            intensity == "Strong" -> 28L
            strong -> 30L
            else -> 16L
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val amplitude = if (intensity == "Strong") 210 else 110
                vibrator.vibrate(VibrationEffect.createOneShot(duration, amplitude))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(duration)
            }
        } catch (_: Exception) {
            // Haptics are optional; unsupported devices simply skip the effect.
        }
    }
}
