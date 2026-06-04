package com.example.mediamodern.data.manager

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.playlistDataStore by preferencesDataStore("playlist_storage")

data class PlaylistEntry(
    val id: Long,
    val name: String,
    val trackIds: List<Long> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val isFavorites: Boolean = false
)

private data class PlaylistContainer(
    val playlists: List<PlaylistEntry> = emptyList()
)

class PlaylistDataStore(private val context: Context) {
    private val ds = context.playlistDataStore
    private val gson = Gson()

    companion object {
        private val PLAYLISTS_KEY = stringPreferencesKey("playlists_data")
        private val NEXT_ID_KEY = stringPreferencesKey("next_playlist_id")
    }

    val allPlaylists: Flow<List<PlaylistEntry>> = ds.data.map { prefs ->
        val json = prefs[PLAYLISTS_KEY] ?: return@map emptyList()
        try {
            gson.fromJson(json, PlaylistContainer::class.java).playlists
        } catch (_: Exception) { emptyList() }
    }

    fun getPlaylistTrackIds(playlistId: Long): Flow<List<Long>> = ds.data.map { prefs ->
        val json = prefs[PLAYLISTS_KEY] ?: return@map emptyList()
        try {
            val c = gson.fromJson(json, PlaylistContainer::class.java)
            c.playlists.find { it.id == playlistId }?.trackIds ?: emptyList()
        } catch (_: Exception) { emptyList() }
    }

    suspend fun createPlaylist(name: String, isFavorites: Boolean = false): PlaylistEntry {
        val nextId = ds.data.first().let { prefs ->
            prefs[NEXT_ID_KEY]?.toLongOrNull() ?: 1L
        }
        val entry = PlaylistEntry(
            id = nextId, name = name,
            createdAt = System.currentTimeMillis(), isFavorites = isFavorites
        )
        ds.edit { prefs ->
            val json = prefs[PLAYLISTS_KEY]
            val c = if (json != null) {
                try { gson.fromJson(json, PlaylistContainer::class.java) }
                catch (_: Exception) { PlaylistContainer() }
            } else PlaylistContainer()
            prefs[PLAYLISTS_KEY] = gson.toJson(c.copy(playlists = c.playlists + entry))
            prefs[NEXT_ID_KEY] = (nextId + 1).toString()
        }
        return entry
    }

    suspend fun deletePlaylist(id: Long) {
        ds.edit { prefs ->
            val json = prefs[PLAYLISTS_KEY] ?: return@edit
            try {
                val c = gson.fromJson(json, PlaylistContainer::class.java)
                prefs[PLAYLISTS_KEY] = gson.toJson(
                    c.copy(playlists = c.playlists.filter { it.id != id })
                )
            } catch (_: Exception) {}
        }
    }

    suspend fun renamePlaylist(id: Long, newName: String) {
        ds.edit { prefs ->
            val json = prefs[PLAYLISTS_KEY] ?: return@edit
            try {
                val c = gson.fromJson(json, PlaylistContainer::class.java)
                prefs[PLAYLISTS_KEY] = gson.toJson(
                    c.copy(playlists = c.playlists.map { if (it.id == id) it.copy(name = newName) else it })
                )
            } catch (_: Exception) {}
        }
    }

    suspend fun addTrackToPlaylist(playlistId: Long, trackId: Long) {
        ds.edit { prefs ->
            val json = prefs[PLAYLISTS_KEY] ?: return@edit
            try {
                val c = gson.fromJson(json, PlaylistContainer::class.java)
                prefs[PLAYLISTS_KEY] = gson.toJson(
                    c.copy(playlists = c.playlists.map {
                        if (it.id == playlistId && !it.trackIds.contains(trackId))
                            it.copy(trackIds = it.trackIds + trackId)
                        else it
                    })
                )
            } catch (_: Exception) {}
        }
    }

    suspend fun removeTrackFromPlaylist(playlistId: Long, trackId: Long) {
        ds.edit { prefs ->
            val json = prefs[PLAYLISTS_KEY] ?: return@edit
            try {
                val c = gson.fromJson(json, PlaylistContainer::class.java)
                prefs[PLAYLISTS_KEY] = gson.toJson(
                    c.copy(playlists = c.playlists.map {
                        if (it.id == playlistId)
                            it.copy(trackIds = it.trackIds.filter { id -> id != trackId })
                        else it
                    })
                )
            } catch (_: Exception) {}
        }
    }
}
