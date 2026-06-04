package com.example.mediamodern.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mediamodern.data.model.Folder
import com.example.mediamodern.data.model.PlayerState
import com.example.mediamodern.data.model.Track
import com.example.mediamodern.data.repository.FolderRepository
import com.example.mediamodern.data.repository.MediaRepository
import com.example.mediamodern.data.manager.PlaybackHistoryDataStore
import com.example.mediamodern.data.manager.RepeatMode
import com.example.mediamodern.data.manager.SettingsDataStore
import com.example.mediamodern.data.repository.PlaylistRepository
import com.example.mediamodern.service.AudioPlayer
import com.example.mediamodern.util.LrcParser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import android.net.Uri

class MediaPlayerViewModel(
    application: Application,
    private val repository: MediaRepository,
    private val playlistRepository: PlaylistRepository,
    private val audioPlayer: AudioPlayer,
    private val settingsDataStore: SettingsDataStore,
    private val folderRepository: FolderRepository,
    private val playbackHistoryDataStore: PlaybackHistoryDataStore
) : AndroidViewModel(application) {

    private val _allTracks = MutableStateFlow<List<Track>>(emptyList())
    
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _sortOrder = MutableStateFlow(SortOrder.TITLE_ASC)
    val sortOrder = _sortOrder.asStateFlow()

    val filteredTracks: StateFlow<List<Track>> = combine(_allTracks, _searchQuery, _sortOrder) { tracks, query, sort ->
        val filtered = if (query.isEmpty()) {
            tracks
        } else {
            tracks.filter { 
                it.title.contains(query, ignoreCase = true) || 
                it.artist.contains(query, ignoreCase = true) 
            }
        }
        
        when (sort) {
            SortOrder.TITLE_ASC -> filtered.sortedBy { it.title.lowercase() }
            SortOrder.TITLE_DESC -> filtered.sortedByDescending { it.title.lowercase() }
            SortOrder.ARTIST_ASC -> filtered.sortedBy { it.artist.lowercase() }
            SortOrder.DURATION_DESC -> filtered.sortedByDescending { it.duration }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTracks: StateFlow<List<Track>> = _allTracks.asStateFlow()

    enum class SortOrder {
        TITLE_ASC, TITLE_DESC, ARTIST_ASC, DURATION_DESC
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSortOrder(order: SortOrder) {
        _sortOrder.value = order
    }

    val playerState: StateFlow<PlayerState> = audioPlayer.playerState
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = PlayerState()
        )

    val folders: StateFlow<List<Folder>> = folderRepository.getFolders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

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

    private val _favoriteTracks = MutableStateFlow<Set<Long>>(emptySet())

    private val _currentLyrics = MutableStateFlow<List<LrcParser.LrcLine>>(emptyList())
    val currentLyrics: StateFlow<List<LrcParser.LrcLine>> = _currentLyrics.asStateFlow()

    private val _currentLyricIndex = MutableStateFlow(-1)
    val currentLyricIndex: StateFlow<Int> = _currentLyricIndex.asStateFlow()

    private var lastLoadedTrackId: Long? = null

    val recentTracks: StateFlow<List<Track>> = combine(
        playbackHistoryDataStore.getRecentTracks(),
        _allTracks
    ) { trackIds, allTracks ->
        trackIds.mapNotNull { id -> allTracks.find { it.id == id } }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mostPlayedTracks: StateFlow<List<Track>> = combine(
        playbackHistoryDataStore.getMostPlayed(),
        _allTracks
    ) { trackIds, allTracks ->
        trackIds.mapNotNull { id -> allTracks.find { it.id == id } }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.tracks.collect { tracks ->
                _allTracks.value = tracks
            }
        }
        viewModelScope.launch {
            folderRepository.loadFolders()
        }
        viewModelScope.launch {
            val settings = settingsDataStore.settings.first()
            audioPlayer.setShuffleEnabled(settings.shuffleEnabled)
            audioPlayer.setRepeatMode(settings.repeatMode)
            audioPlayer.setEqualizerPreset(settings.equalizerPreset)
        }
        viewModelScope.launch {
            _favoriteTracks.value = settingsDataStore.getFavoriteTrackIdsSync()
        }
        viewModelScope.launch {
            settingsDataStore.favoriteTrackIds.collect { ids ->
                _favoriteTracks.value = ids
            }
        }
        viewModelScope.launch {
            playlistRepository.ensureFavoritesPlaylist()
        }
        viewModelScope.launch {
            audioPlayer.playerState.collect { state ->
                state.currentTrack?.let { track ->
                    if (track.id != lastLoadedTrackId) {
                        lastLoadedTrackId = track.id
                        _currentLyrics.value = audioPlayer.loadLyrics(track)
                    }
                }
                val lyrics = _currentLyrics.value
                if (lyrics.isNotEmpty()) {
                    _currentLyricIndex.value = audioPlayer.getLyricLineAt(state.currentPosition, lyrics)
                }
            }
        }
        audioPlayer.onTrackChanged = { track ->
            viewModelScope.launch {
                playbackHistoryDataStore.recordPlay(track.id)
            }
        }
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
            folderRepository.loadFolders()
            _isLoading.value = false
        }
    }

    fun playFolder(folder: Folder) {
        viewModelScope.launch {
            if (folder.tracks.isNotEmpty()) {
                audioPlayer.setPlaylist(folder.tracks)
                audioPlayer.playAtIndex(0)
                openFullPlayer()
            }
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
                    audioPlayer.resume()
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

    fun getEqualizerPresets(): List<String> = audioPlayer.getEqualizerPresets()

    fun setEqualizerPreset(preset: Int) {
        viewModelScope.launch {
            audioPlayer.setEqualizerPreset(preset)
            settingsDataStore.setEqualizerPreset(preset)
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        audioPlayer.setPlaybackSpeed(speed)
    }

    fun getPlaybackSpeed(): Float = audioPlayer.getPlaybackSpeed()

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

    fun createPlaylistAndAddTrack(name: String, track: Track) {
        viewModelScope.launch {
            val id = playlistRepository.createPlaylist(name)
            playlistRepository.addTrackToPlaylist(id, track)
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

    fun getPlaylistTracks(playlistId: Long) = playlistRepository.getPlaylistTracks(playlistId)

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
        _isTrackInFavorites.value = currentTrack?.id?.let { _favoriteTracks.value.contains(it) } ?: false
    }

    fun toggleFavorite(track: Track) {
        viewModelScope.launch {
            val currentFavorites = _favoriteTracks.value.toMutableSet()
            if (currentFavorites.contains(track.id)) {
                currentFavorites.remove(track.id)
            } else {
                currentFavorites.add(track.id)
            }
            _favoriteTracks.value = currentFavorites
            settingsDataStore.saveFavoriteTrackIds(currentFavorites)
            checkIfTrackInFavorites()
        }
    }

    fun clearPlaybackHistory() {
        viewModelScope.launch {
            playbackHistoryDataStore.clearHistory()
        }
    }

    override fun onCleared() {
        super.onCleared()
    }
}