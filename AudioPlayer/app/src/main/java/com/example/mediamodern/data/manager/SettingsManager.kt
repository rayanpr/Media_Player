package com.example.mediamodern.data.manager

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson

data class AppSettings(
    val isDarkMode: Boolean = false,
    val volume: Float = 0.7f,
    val autoPlayNext: Boolean = true,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val showAlbumArt: Boolean = true,
    val sleepTimerMinutes: Int = 0,
    val equalizerPreset: Int = 0
)

enum class RepeatMode {
    OFF, ONE, ALL
}

class SettingsManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun getSettings(): AppSettings {
        val json = prefs.getString("settings", null)
        return if (json != null) {
            try {
                gson.fromJson(json, AppSettings::class.java)
            } catch (e: Exception) {
                AppSettings()
            }
        } else {
            AppSettings()
        }
    }

    fun saveSettings(settings: AppSettings) {
        prefs.edit().putString("settings", gson.toJson(settings)).apply()
    }

    fun setDarkMode(enabled: Boolean) {
        val settings = getSettings().copy(isDarkMode = enabled)
        saveSettings(settings)
    }

    fun setVolume(volume: Float) {
        val settings = getSettings().copy(volume = volume.coerceIn(0f, 1f))
        saveSettings(settings)
    }

    fun setAutoPlayNext(enabled: Boolean) {
        val settings = getSettings().copy(autoPlayNext = enabled)
        saveSettings(settings)
    }

    fun setShuffleEnabled(enabled: Boolean) {
        val settings = getSettings().copy(shuffleEnabled = enabled)
        saveSettings(settings)
    }

    fun setRepeatMode(mode: RepeatMode) {
        val settings = getSettings().copy(repeatMode = mode)
        saveSettings(settings)
    }

    fun setShowAlbumArt(show: Boolean) {
        val settings = getSettings().copy(showAlbumArt = show)
        saveSettings(settings)
    }

    fun setSleepTimer(minutes: Int) {
        val settings = getSettings().copy(sleepTimerMinutes = minutes)
        saveSettings(settings)
    }

    fun setEqualizerPreset(preset: Int) {
        val settings = getSettings().copy(equalizerPreset = preset)
        saveSettings(settings)
    }

    // Favorites persistence
    fun getFavoriteTrackIds(): Set<Long> {
        val json = prefs.getString("favorites", null) ?: return emptySet()
        return try {
            gson.fromJson(json, object : com.google.gson.reflect.TypeToken<Set<Long>>() {}.type)
        } catch (e: Exception) {
            emptySet()
        }
    }

    fun saveFavoriteTrackIds(ids: Set<Long>) {
        prefs.edit().putString("favorites", gson.toJson(ids)).apply()
    }
}