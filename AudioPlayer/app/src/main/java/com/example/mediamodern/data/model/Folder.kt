package com.example.mediamodern.data.model

data class Folder(
    val name: String,
    val path: String,
    val tracks: List<Track> = emptyList()
) {
    val trackCount: Int get() = tracks.size
}
