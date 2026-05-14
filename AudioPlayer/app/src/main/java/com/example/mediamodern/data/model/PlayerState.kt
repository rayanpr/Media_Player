package com.example.mediamodern.data.model

data class PlayerState(
    val currentTrack: Track? = null,
    val isPlaying: Boolean = false,
    val currentPosition: Long = 0L,
    val duration: Long = 0L,
    val error: String? = null,
    val playlist: List<Track> = emptyList(),
    val currentIndex: Int = 0
)