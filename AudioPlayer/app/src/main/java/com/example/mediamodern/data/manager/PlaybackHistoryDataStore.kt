package com.example.mediamodern.data.manager

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.historyDataStore by preferencesDataStore("playback_history")

data class HistoryEntry(
    val trackId: Long,
    val playedAt: Long = System.currentTimeMillis()
)

class PlaybackHistoryDataStore(private val context: Context) {
    private val ds = context.historyDataStore
    private val gson = Gson()

    companion object {
        private val HISTORY_KEY = stringPreferencesKey("playback_history")
        private const val MAX_ENTRIES = 500
    }

    val allEntries: Flow<List<HistoryEntry>> = ds.data.map { prefs ->
        val json = prefs[HISTORY_KEY] ?: return@map emptyList()
        try {
            val type = object : TypeToken<List<HistoryEntry>>() {}.type
            gson.fromJson<List<HistoryEntry>>(json, type)
        } catch (_: Exception) { emptyList() }
    }

    suspend fun recordPlay(trackId: Long) {
        ds.edit { prefs ->
            val json = prefs[HISTORY_KEY]
            val entries = if (json != null) {
                try {
                    val type = object : TypeToken<List<HistoryEntry>>() {}.type
                    gson.fromJson<List<HistoryEntry>>(json, type).toMutableList()
                } catch (_: Exception) { mutableListOf() }
            } else mutableListOf()
            entries.add(HistoryEntry(trackId = trackId))
            val pruned = entries.takeLast(MAX_ENTRIES)
            prefs[HISTORY_KEY] = gson.toJson(pruned)
        }
    }

    suspend fun clearHistory() {
        ds.edit { prefs ->
            prefs.remove(HISTORY_KEY)
        }
    }

    fun getRecentTracks(limit: Int = 30): Flow<List<Long>> = ds.data.map { prefs ->
        val json = prefs[HISTORY_KEY] ?: return@map emptyList()
        try {
            val type = object : TypeToken<List<HistoryEntry>>() {}.type
            val entries: List<HistoryEntry> = gson.fromJson(json, type)
            entries.sortedByDescending { it.playedAt }
                .map { it.trackId }
                .distinct()
                .take(limit)
        } catch (_: Exception) { emptyList() }
    }

    fun getMostPlayed(limit: Int = 20): Flow<List<Long>> = ds.data.map { prefs ->
        val json = prefs[HISTORY_KEY] ?: return@map emptyList()
        try {
            val type = object : TypeToken<List<HistoryEntry>>() {}.type
            val entries: List<HistoryEntry> = gson.fromJson(json, type)
            entries.groupBy { it.trackId }
                .mapValues { it.value.size }
                .entries.sortedByDescending { it.value }
                .map { it.key }
                .take(limit)
        } catch (_: Exception) { emptyList() }
    }
}
