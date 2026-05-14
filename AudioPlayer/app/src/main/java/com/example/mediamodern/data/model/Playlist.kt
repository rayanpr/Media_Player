package com.example.mediamodern.data.model

data class Playlist(
    val id: Long,
    val name: String,
    val trackCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val isFavorites: Boolean = false
)