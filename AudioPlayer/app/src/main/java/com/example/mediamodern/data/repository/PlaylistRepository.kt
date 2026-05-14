package com.example.mediamodern.data.repository

import android.content.Context
import com.example.mediamodern.data.database.InMemoryPlaylistStorage
import com.example.mediamodern.data.model.Playlist
import com.example.mediamodern.data.model.Track
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine

class PlaylistRepository(context: Context) {
    private val storage = InMemoryPlaylistStorage(context)

    fun getAllPlaylists(): Flow<List<Playlist>> {
        return storage.getAllPlaylists()
    }

    fun getPlaylistTracks(playlistId: Long, allTracks: List<Track>): Flow<List<Track>> {
        val trackIds = storage.getPlaylistTrackIds(playlistId)
        val tracks = allTracks.filter { trackIds.contains(it.id) }
        return MutableStateFlow(tracks)
    }

    suspend fun createPlaylist(name: String): Long {
        return storage.createPlaylist(name)
    }

    suspend fun deletePlaylist(playlistId: Long) {
        storage.deletePlaylist(playlistId)
    }

    suspend fun renamePlaylist(playlistId: Long, newName: String) {
        storage.renamePlaylist(playlistId, newName)
    }

    suspend fun addTrackToPlaylist(playlistId: Long, track: Track) {
        storage.addTrackToPlaylist(playlistId, track.id)
    }

    suspend fun removeTrackFromPlaylist(playlistId: Long, trackId: Long) {
        storage.removeTrackFromPlaylist(playlistId, trackId)
    }
}