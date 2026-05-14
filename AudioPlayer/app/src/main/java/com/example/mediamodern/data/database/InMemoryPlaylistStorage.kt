package com.example.mediamodern.data.database

import android.content.Context
import android.content.SharedPreferences
import com.example.mediamodern.data.model.Playlist
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PlaylistData(
    val id: Long,
    val name: String,
    val trackIds: List<Long>,
    val createdAt: Long
)

class InMemoryPlaylistStorage(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("playlists", Context.MODE_PRIVATE)
    private val gson = Gson()
    
    private val _playlists = MutableStateFlow<List<Playlist>>(loadPlaylists())
    
    fun getAllPlaylists(): Flow<List<Playlist>> = _playlists.asStateFlow()
    
    fun getPlaylistById(id: Long): Playlist? {
        return _playlists.value.find { it.id == id }
    }
    
    fun createPlaylist(name: String): Long {
        val newId = System.currentTimeMillis()
        val newPlaylist = Playlist(id = newId, name = name, trackCount = 0, createdAt = System.currentTimeMillis())
        val updatedList = _playlists.value + newPlaylist
        savePlaylists(updatedList)
        _playlists.value = updatedList
        return newId
    }
    
    fun deletePlaylist(playlistId: Long) {
        val updatedList = _playlists.value.filter { it.id != playlistId }
        savePlaylists(updatedList)
        _playlists.value = updatedList
    }
    
    fun renamePlaylist(playlistId: Long, newName: String) {
        val updatedList = _playlists.value.map {
            if (it.id == playlistId) it.copy(name = newName) else it
        }
        savePlaylists(updatedList)
        _playlists.value = updatedList
    }
    
    fun addTrackToPlaylist(playlistId: Long, trackId: Long) {
        val playlistData = loadPlaylistData(playlistId).toMutableList()
        if (!playlistData.contains(trackId)) {
            playlistData.add(trackId)
            savePlaylistTracks(playlistId, playlistData)
        }
        
        val updatedList = _playlists.value.map {
            if (it.id == playlistId) it.copy(trackCount = playlistData.size) else it
        }
        _playlists.value = updatedList
    }
    
    fun removeTrackFromPlaylist(playlistId: Long, trackId: Long) {
        val playlistData = loadPlaylistData(playlistId).toMutableList()
        playlistData.remove(trackId)
        savePlaylistTracks(playlistId, playlistData)
        
        val updatedList = _playlists.value.map {
            if (it.id == playlistId) it.copy(trackCount = playlistData.size) else it
        }
        _playlists.value = updatedList
    }
    
    fun getPlaylistTrackIds(playlistId: Long): List<Long> {
        return loadPlaylistData(playlistId)
    }
    
    private fun loadPlaylists(): List<Playlist> {
        val json = prefs.getString("playlists", null)
        return if (json != null) {
            try {
                val type = object : TypeToken<List<Playlist>>() {}.type
                gson.fromJson(json, type)
            } catch (e: Exception) {
                emptyList()
            }
        } else {
            emptyList()
        }
    }
    
    private fun savePlaylists(playlists: List<Playlist>) {
        prefs.edit().putString("playlists", gson.toJson(playlists)).apply()
    }
    
    private fun loadPlaylistData(playlistId: Long): List<Long> {
        val json = prefs.getString("playlist_$playlistId", null)
        return if (json != null) {
            try {
                val type = object : TypeToken<List<Long>>() {}.type
                gson.fromJson(json, type)
            } catch (e: Exception) {
                emptyList()
            }
        } else {
            emptyList()
        }
    }
    
    private fun savePlaylistTracks(playlistId: Long, trackIds: List<Long>) {
        prefs.edit().putString("playlist_$playlistId", gson.toJson(trackIds)).apply()
    }
}