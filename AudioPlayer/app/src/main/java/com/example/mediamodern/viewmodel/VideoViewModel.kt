package com.example.mediamodern.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mediamodern.data.model.Video
import com.example.mediamodern.data.model.VideoPlayerState
import com.example.mediamodern.data.repository.VideoRepository
import com.example.mediamodern.service.VideoPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class VideoViewModel(
    application: Application,
    private val repository: VideoRepository,
    private val videoPlayer: VideoPlayer
) : AndroidViewModel(application) {

    val videos: StateFlow<List<Video>> = repository.videos
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val player: androidx.media3.common.Player? get() = videoPlayer.player

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val playerState: StateFlow<VideoPlayerState> = videoPlayer.playerState

    var shouldPlay: Boolean = true

    fun setPermissionGranted(granted: Boolean) {
        if (granted) {
            loadVideos()
        }
    }

    private fun loadVideos() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.loadVideos()
            _isLoading.value = false
        }
    }

    fun refreshVideos() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.loadVideos()
            _isLoading.value = false
        }
    }

    fun playVideo(video: Video) {
        shouldPlay = true
        videoPlayer.play(video)
    }

    fun playAtIndex(index: Int) {
        shouldPlay = true
        videoPlayer.playAtIndex(index)
    }

    fun pause() {
        videoPlayer.pause()
    }

    fun resume() {
        videoPlayer.resume()
    }

    fun stop() {
        videoPlayer.stop()
    }

    fun seekTo(position: Long) {
        videoPlayer.seekTo(position)
    }

    fun setVolume(volume: Float) {
        videoPlayer.setVolume(volume)
    }

    fun selectAudioTrack(trackId: String) {
        videoPlayer.selectAudioTrack(trackId)
    }

    fun selectSubtitleTrack(trackId: String?) {
        videoPlayer.selectSubtitleTrack(trackId)
    }

    fun addExternalSubtitle(uri: android.net.Uri, mimeType: String, language: String? = null, label: String? = null) {
        videoPlayer.addExternalSubtitle(uri, mimeType, language, label)
    }

    fun playPrevious() {
        val currentIndex = playerState.value.currentIndex
        if (currentIndex > 0) {
            videoPlayer.playAtIndex(currentIndex - 1)
        }
    }

    fun playNext() {
        val currentIndex = playerState.value.currentIndex
        val playlist = playerState.value.playlist
        if (currentIndex < playlist.size - 1) {
            videoPlayer.playAtIndex(currentIndex + 1)
        }
    }

    fun setPlaylist(videos: List<Video>) {
        videoPlayer.setPlaylist(videos)
    }

    override fun onCleared() {
        super.onCleared()
        videoPlayer.release()
    }
}
