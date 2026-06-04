package com.example.mediamodern.service

import com.example.mediamodern.data.model.Track
import com.example.mediamodern.data.model.PlayerState
import com.example.mediamodern.util.LrcParser
import kotlinx.coroutines.flow.StateFlow

import com.example.mediamodern.data.manager.RepeatMode

interface AudioPlayer {
    val playerState: StateFlow<PlayerState>
    var onTrackChanged: ((Track) -> Unit)?
    fun play(track: Track)
    fun playAtIndex(index: Int)
    fun pause()
    fun resume()
    fun stop()
    fun seekTo(position: Long)
    fun next()
    fun previous()
    fun setPlaylist(tracks: List<Track>)
    fun setVolume(volume: Float)
    fun getVolume(): Float
    fun setShuffleEnabled(enabled: Boolean)
    fun setRepeatMode(mode: RepeatMode)
    fun setSleepTimer(minutes: Int)
    fun cancelSleepTimer()
    fun setEqualizerPreset(preset: Int)
    fun getEqualizerPresets(): List<String>
    fun setPlaybackSpeed(speed: Float)
    fun getPlaybackSpeed(): Float
    fun loadLyrics(track: Track): List<LrcParser.LrcLine>
    fun getLyricLineAt(position: Long, lyrics: List<LrcParser.LrcLine>): Int
    fun release()
}