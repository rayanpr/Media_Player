package com.example.mediamodern.data.model

import android.net.Uri

data class Video(
    val id: Long,
    val title: String,
    val artist: String = "",
    val album: String = "",
    val duration: Long,
    val videoUri: Uri,
    val thumbnailUri: Uri? = null,
    val size: Long = 0,
    val dateAdded: Long = 0
)

data class VideoTrack(
    val id: String,
    val name: String,
    val language: String? = null,
    val isSelected: Boolean = false
)

data class VideoPlayerState(
    val currentVideo: Video? = null,
    val isPlaying: Boolean = false,
    val currentPosition: Long = 0L,
    val duration: Long = 0L,
    val error: String? = null,
    val playlist: List<Video> = emptyList(),
    val currentIndex: Int = 0,
    val audioTracks: List<VideoTrack> = emptyList(),
    val subtitleTracks: List<VideoTrack> = emptyList()
)