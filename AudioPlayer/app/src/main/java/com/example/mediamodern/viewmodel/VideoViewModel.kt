package com.example.mediamodern.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mediamodern.data.model.Video
import com.example.mediamodern.data.model.VideoPlayerState
import com.example.mediamodern.data.repository.VideoRepository
import com.example.mediamodern.service.ExoVideoPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class VideoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = VideoRepository(application)
    private val videoPlayer = ExoVideoPlayer(application)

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

    init {
        // We will load videos when permission is granted
    }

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

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                    return VideoViewModel(application) as T
                }
            }
        }
    }
}