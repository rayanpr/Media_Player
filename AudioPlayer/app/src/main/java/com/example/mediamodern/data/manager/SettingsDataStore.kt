package com.example.mediamodern.data.manager

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("app_settings")

data class AppSettings(
    val isDarkMode: Boolean = false,
    val volume: Float = 0.7f,
    val autoPlayNext: Boolean = true,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val showAlbumArt: Boolean = true,
    val sleepTimerMinutes: Int = 0,
    val equalizerPreset: Int = 0,
    val themeStyle: String = "Elegant"
)

enum class RepeatMode {
    OFF, ONE, ALL
}

class SettingsDataStore(context: Context) {
    private val dataStore = context.dataStore
    private val gson = Gson()

    companion object {
        private val SETTINGS_KEY = stringPreferencesKey("settings")
        private val FAVORITES_KEY = stringPreferencesKey("favorites")
        private fun bookmarksKey(uri: String) = stringPreferencesKey("bookmarks_${uri.hashCode()}")
    }

    val settings: Flow<AppSettings> = dataStore.data.map { prefs ->
        val json = prefs[SETTINGS_KEY] ?: return@map AppSettings()
        try {
            gson.fromJson(json, AppSettings::class.java)
        } catch (e: Exception) {
            AppSettings()
        }
    }

    suspend fun getSettingsSync(): AppSettings {
        return dataStore.data.first().let { prefs ->
            val json = prefs[SETTINGS_KEY] ?: return@let AppSettings()
            try {
                gson.fromJson(json, AppSettings::class.java)
            } catch (e: Exception) {
                AppSettings()
            }
        }
    }

    suspend fun saveSettings(settings: AppSettings) {
        dataStore.edit { prefs ->
            prefs[SETTINGS_KEY] = gson.toJson(settings)
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        dataStore.edit { prefs ->
            val current = prefs[SETTINGS_KEY]?.let { json ->
                try { gson.fromJson(json, AppSettings::class.java) } catch (e: Exception) { null }
            } ?: AppSettings()
            prefs[SETTINGS_KEY] = gson.toJson(current.copy(isDarkMode = enabled))
        }
    }

    suspend fun setVolume(volume: Float) {
        dataStore.edit { prefs ->
            val current = getCurrentSettings(prefs)
            prefs[SETTINGS_KEY] = gson.toJson(current.copy(volume = volume.coerceIn(0f, 1f)))
        }
    }

    suspend fun setAutoPlayNext(enabled: Boolean) {
        dataStore.edit { prefs ->
            val current = getCurrentSettings(prefs)
            prefs[SETTINGS_KEY] = gson.toJson(current.copy(autoPlayNext = enabled))
        }
    }

    suspend fun setShuffleEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            val current = getCurrentSettings(prefs)
            prefs[SETTINGS_KEY] = gson.toJson(current.copy(shuffleEnabled = enabled))
        }
    }

    suspend fun setRepeatMode(mode: RepeatMode) {
        dataStore.edit { prefs ->
            val current = getCurrentSettings(prefs)
            prefs[SETTINGS_KEY] = gson.toJson(current.copy(repeatMode = mode))
        }
    }

    suspend fun setShowAlbumArt(show: Boolean) {
        dataStore.edit { prefs ->
            val current = getCurrentSettings(prefs)
            prefs[SETTINGS_KEY] = gson.toJson(current.copy(showAlbumArt = show))
        }
    }

    suspend fun setSleepTimer(minutes: Int) {
        dataStore.edit { prefs ->
            val current = getCurrentSettings(prefs)
            prefs[SETTINGS_KEY] = gson.toJson(current.copy(sleepTimerMinutes = minutes))
        }
    }

    suspend fun setEqualizerPreset(preset: Int) {
        dataStore.edit { prefs ->
            val current = getCurrentSettings(prefs)
            prefs[SETTINGS_KEY] = gson.toJson(current.copy(equalizerPreset = preset))
        }
    }

    suspend fun setThemeStyle(style: String) {
        dataStore.edit { prefs ->
            val current = getCurrentSettings(prefs)
            prefs[SETTINGS_KEY] = gson.toJson(current.copy(themeStyle = style))
        }
    }

    val favoriteTrackIds: Flow<Set<Long>> = dataStore.data.map { prefs ->
        val json = prefs[FAVORITES_KEY] ?: return@map emptySet()
        try {
            gson.fromJson(json, object : TypeToken<Set<Long>>() {}.type)
        } catch (e: Exception) {
            emptySet()
        }
    }

    suspend fun getFavoriteTrackIdsSync(): Set<Long> {
        return dataStore.data.first().let { prefs ->
            val json = prefs[FAVORITES_KEY] ?: return@let emptySet()
            try {
                gson.fromJson(json, object : TypeToken<Set<Long>>() {}.type)
            } catch (e: Exception) {
                emptySet()
            }
        }
    }

    suspend fun saveFavoriteTrackIds(ids: Set<Long>) {
        dataStore.edit { prefs ->
            prefs[FAVORITES_KEY] = gson.toJson(ids)
        }
    }

    fun getBookmarks(videoUri: String): Flow<List<Long>> = dataStore.data.map { prefs ->
        val json = prefs[bookmarksKey(videoUri)] ?: return@map emptyList()
        try {
            gson.fromJson(json, object : TypeToken<List<Long>>() {}.type)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun saveBookmarks(videoUri: String, bookmarks: List<Long>) {
        dataStore.edit { prefs ->
            prefs[bookmarksKey(videoUri)] = gson.toJson(bookmarks)
        }
    }

    suspend fun saveBookmarksSync(bookmarks: List<Long>, videoUri: String) {
        dataStore.edit { prefs ->
            prefs[bookmarksKey(videoUri)] = gson.toJson(bookmarks)
        }
    }

    private fun getCurrentSettings(prefs: androidx.datastore.preferences.core.Preferences): AppSettings {
        val json = prefs[SETTINGS_KEY]
        return if (json != null) {
            try { gson.fromJson(json, AppSettings::class.java) } catch (e: Exception) { AppSettings() }
        } else {
            AppSettings()
        }
    }
}
