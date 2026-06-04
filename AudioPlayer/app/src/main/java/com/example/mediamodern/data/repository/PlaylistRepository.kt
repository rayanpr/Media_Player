package com.example.mediamodern.data.repository

import android.net.Uri
import com.example.mediamodern.data.manager.PlaylistDataStore
import com.example.mediamodern.data.manager.PlaylistEntry
import com.example.mediamodern.data.model.Playlist
import com.example.mediamodern.data.model.Track
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class PlaylistRepository(
    private val playlistDataStore: PlaylistDataStore,
    private val mediaRepository: MediaRepository
) {

    fun getAllPlaylists(): Flow<List<Playlist>> {
        return playlistDataStore.allPlaylists.map { entries ->
            entries.map { it.toPlaylist() }
        }
    }

    fun getPlaylistTracks(playlistId: Long): Flow<List<Track>> {
        return combine(
            playlistDataStore.getPlaylistTrackIds(playlistId),
            mediaRepository.tracks
        ) { trackIds, allTracks ->
            trackIds.mapNotNull { id -> allTracks.find { it.id == id } }
        }
    }

    suspend fun createPlaylist(name: String): Long {
        return playlistDataStore.createPlaylist(name).id
    }

    suspend fun deletePlaylist(playlistId: Long) {
        playlistDataStore.deletePlaylist(playlistId)
    }

    suspend fun renamePlaylist(playlistId: Long, newName: String) {
        playlistDataStore.renamePlaylist(playlistId, newName)
    }

    suspend fun addTrackToPlaylist(playlistId: Long, track: Track) {
        playlistDataStore.addTrackToPlaylist(playlistId, track.id)
    }

    suspend fun removeTrackFromPlaylist(playlistId: Long, trackId: Long) {
        playlistDataStore.removeTrackFromPlaylist(playlistId, trackId)
    }

    suspend fun ensureFavoritesPlaylist() {
        val entries = playlistDataStore.allPlaylists.first()
        if (entries.none { it.isFavorites }) {
            playlistDataStore.createPlaylist("Favorites", isFavorites = true)
        }
    }

    private fun PlaylistEntry.toPlaylist() = Playlist(
        id = id,
        name = name,
        trackCount = trackIds.size,
        createdAt = createdAt,
        isFavorites = isFavorites
    )
}
