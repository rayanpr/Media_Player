package com.example.mediamodern.service

import androidx.media3.common.Player
import com.example.mediamodern.data.model.Video
import com.example.mediamodern.data.model.VideoPlayerState
import kotlinx.coroutines.flow.StateFlow

interface VideoPlayer {
    val player: Player?
    val playerState: StateFlow<VideoPlayerState>
    fun play(video: Video)
    fun playAtIndex(index: Int)
    fun pause()
    fun resume()
    fun stop()
    fun seekTo(position: Long)
    fun setVolume(volume: Float)
    fun setPlaylist(videos: List<Video>)
    fun selectAudioTrack(trackId: String)
    fun selectSubtitleTrack(trackId: String?)
    fun addExternalSubtitle(uri: android.net.Uri, mimeType: String, language: String? = null, label: String? = null)
    fun release()
}