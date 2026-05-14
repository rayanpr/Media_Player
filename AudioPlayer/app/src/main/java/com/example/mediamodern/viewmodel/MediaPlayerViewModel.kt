package com.example.mediamodern.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mediamodern.data.model.PlayerState
import com.example.mediamodern.data.model.Track
import com.example.mediamodern.data.repository.MediaRepository
import com.example.mediamodern.data.manager.RepeatMode
import com.example.mediamodern.data.manager.SettingsManager
import com.example.mediamodern.data.repository.PlaylistRepository
import com.example.mediamodern.service.AudioPlayer
import com.example.mediamodern.service.ExoPlayerImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import android.net.Uri

class MediaPlayerViewModel(
    application: Application,
    private val repository: MediaRepository,
    private val playlistRepository: PlaylistRepository,
    private val audioPlayer: AudioPlayer,
    private val settingsManager: SettingsManager
) : AndroidViewModel(application) {

    private val _allTracks = MutableStateFlow<List<Track>>(emptyList())
    val allTracks: StateFlow<List<Track>> = _allTracks.asStateFlow()

    val playerState: StateFlow<PlayerState> = audioPlayer.playerState
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = PlayerState()
        )

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _hasPermission = MutableStateFlow(false)
    val hasPermission: StateFlow<Boolean> = _hasPermission.asStateFlow()

    private val _showFullPlayer = MutableStateFlow(false)
    val showFullPlayer: StateFlow<Boolean> = _showFullPlayer.asStateFlow()

    val playlists = playlistRepository.getAllPlaylists()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _isTrackInFavorites = MutableStateFlow(false)
    val isTrackInFavorites: StateFlow<Boolean> = _isTrackInFavorites.asStateFlow()

    private val favoriteTracks = MutableStateFlow<Set<Long>>(settingsManager.getFavoriteTrackIds())

    init {
        viewModelScope.launch {
            repository.tracks.collect { tracks ->
                _allTracks.value = tracks
            }
        }
        val settings = settingsManager.getSettings()
        audioPlayer.setShuffleEnabled(settings.shuffleEnabled)
        audioPlayer.setRepeatMode(settings.repeatMode)
    }

    fun setPermissionGranted(granted: Boolean) {
        _hasPermission.value = granted
        if (granted) {
            loadTracks()
        }
    }

    private fun loadTracks() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.loadTracks()
            _isLoading.value = false
        }
    }

    fun refreshTracks() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.loadTracks()
            _isLoading.value = false
        }
    }

    fun openFullPlayer() {
        _showFullPlayer.value = true
    }

    fun closeFullPlayer() {
        _showFullPlayer.value = false
    }

    fun onPlayPause() {
        viewModelScope.launch {
            val currentState = playerState.value
            
            if (currentState.isPlaying) {
                audioPlayer.pause()
            } else {
                val currentTrack = currentState.currentTrack
                
                if (currentTrack != null) {
                    audioPlayer.play(currentTrack)
                } else {
                    _allTracks.value.firstOrNull { 
                        it.audioUri != Uri.EMPTY && it.duration > 0 
                    }?.let { track ->
                        audioPlayer.play(track)
                        openFullPlayer()
                    }
                }
            }
        }
    }

    fun onStop() {
        audioPlayer.stop()
    }

    fun onNext() {
        audioPlayer.next()
    }

    fun onPrevious() {
        audioPlayer.previous()
    }

    fun onSeek(position: Long) {
        audioPlayer.seekTo(position)
    }

    fun setVolume(volume: Float) {
        audioPlayer.setVolume(volume)
    }

    fun setShuffleEnabled(enabled: Boolean) {
        audioPlayer.setShuffleEnabled(enabled)
    }

    fun setRepeatMode(mode: RepeatMode) {
        audioPlayer.setRepeatMode(mode)
    }

    fun setSleepTimer(minutes: Int) {
        audioPlayer.setSleepTimer(minutes)
    }

    fun cancelSleepTimer() {
        audioPlayer.cancelSleepTimer()
    }

    fun onTrackSelected(track: Track) {
        viewModelScope.launch {
            if (track.audioUri != Uri.EMPTY && track.duration > 0) {
                audioPlayer.play(track)
                openFullPlayer()
            }
        }
    }

    fun onPlaylistSelected(playlistId: Long, tracks: List<Track>) {
        viewModelScope.launch {
            if (tracks.isNotEmpty()) {
                audioPlayer.setPlaylist(tracks)
                audioPlayer.playAtIndex(0)
                openFullPlayer()
            }
        }
    }

    fun createPlaylist(name: String) {
        viewModelScope.launch {
            playlistRepository.createPlaylist(name)
        }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch {
            playlistRepository.deletePlaylist(playlistId)
        }
    }

    fun renamePlaylist(playlistId: Long, newName: String) {
        viewModelScope.launch {
            playlistRepository.renamePlaylist(playlistId, newName)
        }
    }

    fun addToPlaylist(playlistId: Long, track: Track) {
        viewModelScope.launch {
            playlistRepository.addTrackToPlaylist(playlistId, track)
        }
    }

    fun removeFromPlaylist(playlistId: Long, trackId: Long) {
        viewModelScope.launch {
            playlistRepository.removeTrackFromPlaylist(playlistId, trackId)
        }
    }

    fun getPlaylistTracks(playlistId: Long) = playlistRepository.getPlaylistTracks(playlistId, _allTracks.value)

    fun playPlaylist(tracks: List<Track>) {
        viewModelScope.launch {
            if (tracks.isNotEmpty()) {
                audioPlayer.setPlaylist(tracks)
                audioPlayer.playAtIndex(0)
                openFullPlayer()
            }
        }
    }

    fun checkIfTrackInFavorites() {
        val currentTrack = playerState.value.currentTrack
        _isTrackInFavorites.value = currentTrack?.id?.let { favoriteTracks.value.contains(it) } ?: false
    }

    fun toggleFavorite(track: Track) {
        viewModelScope.launch {
            val currentFavorites = favoriteTracks.value.toMutableSet()
            if (currentFavorites.contains(track.id)) {
                currentFavorites.remove(track.id)
            } else {
                currentFavorites.add(track.id)
            }
            favoriteTracks.value = currentFavorites
            settingsManager.saveFavoriteTrackIds(currentFavorites)
            checkIfTrackInFavorites()
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.release()
    }

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                    val context = application.applicationContext
                    val audioPlayer = ExoPlayerImpl(context)
                    val mediaRepository = MediaRepository(context)
                    val playlistRepository = PlaylistRepository(context)
                    val settingsManager = SettingsManager(context)
                    return MediaPlayerViewModel(
                        application,
                        mediaRepository,
                        playlistRepository,
                        audioPlayer,
                        settingsManager
                    ) as T
                }
            }
        }
    }
}