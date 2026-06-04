package com.example.mediamodern.service

import android.content.Context
import android.content.Intent
import android.provider.MediaStore
import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import com.example.mediamodern.data.manager.RepeatMode
import com.example.mediamodern.data.model.PlayerState
import com.example.mediamodern.data.model.Track
import com.example.mediamodern.util.LrcParser
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private const val TAG = "ExoPlayerImpl"

@OptIn(UnstableApi::class)
class ExoPlayerImpl(private val context: Context) : AudioPlayer, Player.Listener {

    private var exoPlayer: ExoPlayer? = null
    private val _playerState = MutableStateFlow(PlayerState())
    override val playerState: StateFlow<PlayerState> = _playerState.asStateFlow()

    private var playlist: List<Track> = emptyList()
    private var progressJob: Job? = null
    private var scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var currentVolume: Float = 1.0f
    private var shuffleEnabled: Boolean = false
    private var repeatMode: RepeatMode = RepeatMode.OFF
    private var sleepTimerJob: Job? = null
    private var serviceStarted: Boolean = false
    private var equalizer: android.media.audiofx.Equalizer? = null
    override var onTrackChanged: ((Track) -> Unit)? = null

    init {
        initializePlayer()
    }

    private fun ensurePlayer() {
        if (exoPlayer == null) {
            Log.w(TAG, "exoPlayer was null, reinitializing")
            scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
            initializePlayer()
        }
    }

    private fun initializePlayer() {
        Log.d(TAG, "Initializing ExoPlayer")
        
        val audioAttributes = androidx.media3.common.AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        exoPlayer = ExoPlayer.Builder(context)
            .setAudioAttributes(audioAttributes, true)
            .build()
            .apply {
                addListener(this@ExoPlayerImpl)
                playWhenReady = true
                volume = 1.0f
            }
        
        exoPlayer?.audioSessionId?.let { sessionId ->
            if (sessionId != C.AUDIO_SESSION_ID_UNSET) {
                try {
                    equalizer = android.media.audiofx.Equalizer(0, sessionId).apply {
                        enabled = true
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to initialize Equalizer", e)
                }
            }
        }

        Log.d(TAG, "ExoPlayer initialized with playWhenReady=true, handleAudioFocus=true")
        startProgressUpdate()
    }

    override fun setEqualizerPreset(preset: Int) {
        try {
            equalizer?.usePreset(preset.toShort())
        } catch (e: Exception) {
            Log.e(TAG, "Failed to set Equalizer preset", e)
        }
    }

    override fun getEqualizerPresets(): List<String> {
        val presets = mutableListOf<String>()
        equalizer?.let { eq ->
            for (i in 0 until eq.numberOfPresets) {
                presets.add(eq.getPresetName(i.toShort()))
            }
        }
        return presets
    }

    override fun setPlaybackSpeed(speed: Float) {
        ensurePlayer()
        exoPlayer?.setPlaybackSpeed(speed)
    }

    override fun getPlaybackSpeed(): Float {
        return exoPlayer?.playbackParameters?.speed ?: 1.0f
    }

    override fun loadLyrics(track: Track): List<LrcParser.LrcLine> {
        val uri = track.audioUri
        var filePath: String? = null
        try {
            if (uri.scheme == "content") {
                val projection = arrayOf(MediaStore.Audio.Media.DATA)
                context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val columnIndex = cursor.getColumnIndex(MediaStore.Audio.Media.DATA)
                        if (columnIndex >= 0) {
                            filePath = cursor.getString(columnIndex)
                        }
                    }
                }
            } else if (uri.scheme == "file") {
                filePath = uri.path
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to resolve audio file path", e)
            return emptyList()
        }
        if (filePath == null) return emptyList()
        val lrcPath = filePath.substringBeforeLast('.') + ".lrc"
        val lrcFile = File(lrcPath)
        if (!lrcFile.exists()) return emptyList()
        return try {
            val content = lrcFile.readText()
            LrcParser.parse(content)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to read LRC file", e)
            emptyList()
        }
    }

    override fun getLyricLineAt(position: Long, lyrics: List<LrcParser.LrcLine>): Int {
        var low = 0
        var high = lyrics.size - 1
        var result = -1
        while (low <= high) {
            val mid = (low + high) / 2
            if (lyrics[mid].timestampMs <= position) {
                result = mid
                low = mid + 1
            } else {
                high = mid - 1
            }
        }
        return result
    }

    override fun play(track: Track) {
        Log.d(TAG, "play called: ${track.title}, URI: ${track.audioUri}")
        ensurePlayer()

        if (track.audioUri == android.net.Uri.EMPTY || track.duration == 0L) {
            _playerState.update {
                it.copy(error = "Fichier invalide")
            }
            return
        }
        
        // Add track to playlist if needed
        if (!playlist.contains(track)) {
            val newPlaylist = playlist + track
            setPlaylist(newPlaylist)
        }
        
        // Find index and play
        val index = playlist.indexOf(track)
        if (index >= 0) {
            playAtIndex(index)
        }
    }

    override fun playAtIndex(index: Int) {
        Log.d(TAG, "playAtIndex called: index=$index, playlist size=${playlist.size}")
        ensurePlayer()
        
        if (index !in playlist.indices) {
            Log.w(TAG, "Index out of bounds: $index")
            return
        }
        
        val track = playlist[index]
        Log.d(TAG, "Playing track: ${track.title}, URI: ${track.audioUri}")
        
        if (track.audioUri == android.net.Uri.EMPTY) return
        
        exoPlayer?.apply {
            seekTo(index, 0L)
            playWhenReady = true
            volume = 1.0f
            Log.d(TAG, "ExoPlayer playWhenReady set to true, volume=1.0")
        }
        
        _playerState.update {
            it.copy(
                currentTrack = track,
                currentIndex = index,
                isPlaying = true,
                currentPosition = 0L,
                duration = track.duration,
                error = null
            )
        }
        onTrackChanged?.invoke(track)
        startForegroundService()
    }

    override fun pause() {
        exoPlayer?.pause()
        _playerState.update { it.copy(isPlaying = false) }
    }

    override fun resume() {
        ensurePlayer()
        val currentTrack = playerState.value.currentTrack
        val currentIndex = playerState.value.currentIndex
        
        if (currentTrack != null && currentIndex in playlist.indices) {
            exoPlayer?.apply {
                seekTo(currentIndex, playerState.value.currentPosition)
                playWhenReady = true
            }
            _playerState.update { it.copy(isPlaying = true) }
        } else if (playlist.isNotEmpty()) {
            playAtIndex(0)
        }
    }

    override fun stop() {
        val savedTrack = playerState.value.currentTrack
        val savedIndex = playerState.value.currentIndex
        
        exoPlayer?.apply {
            seekTo(0)
            playWhenReady = false
        }
        
        _playerState.update {
            it.copy(
                isPlaying = false,
                currentPosition = 0L,
                currentTrack = savedTrack,
                currentIndex = savedIndex
            )
        }
        stopForegroundService()
    }

    override fun seekTo(position: Long) {
        ensurePlayer()
        exoPlayer?.seekTo(position)
    }

    override fun next() {
        if (playlist.isEmpty()) return
        val nextIndex = (playerState.value.currentIndex + 1) % playlist.size
        playAtIndex(nextIndex)
    }

    override fun previous() {
        if (playlist.isEmpty()) return
        
        val currentPosition = exoPlayer?.currentPosition ?: 0L
        if (currentPosition > 3000) {
            seekTo(0)
        } else {
            val prevIndex = if (playerState.value.currentIndex > 0) 
                playerState.value.currentIndex - 1 
            else 
                playlist.size - 1
            playAtIndex(prevIndex)
        }
    }

    override fun setPlaylist(tracks: List<Track>) {
        ensurePlayer()
        this.playlist = tracks
        if (tracks.isNotEmpty()) {
            val mediaItems = tracks.map { track ->
                MediaItem.Builder()
                    .setUri(track.audioUri)
                    .setMediaId(track.id.toString())
                    .build()
            }
            exoPlayer?.apply {
                setMediaItems(mediaItems)
                prepare()
            }
            _playerState.update { it.copy(playlist = tracks) }
        }
    }

    override fun release() {
        progressJob?.cancel()
        sleepTimerJob?.cancel()
        exoPlayer?.stop()
        exoPlayer?.clearMediaItems()
        exoPlayer?.playWhenReady = false
        _playerState.value = PlayerState()
        stopForegroundService()
    }

    override fun onIsPlayingChanged(isPlaying: Boolean) {
        _playerState.update { it.copy(isPlaying = isPlaying) }
        updateWidget()
    }

    override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
        val currentIndex = exoPlayer?.currentMediaItemIndex ?: -1
        if (currentIndex >= 0 && currentIndex < playlist.size) {
            val track = playlist[currentIndex]
            _playerState.update {
                it.copy(
                    currentTrack = track,
                    currentIndex = currentIndex,
                    duration = track.duration,
                    currentPosition = 0L
                )
            }
            updateWidget()
        }
    }

    private fun updateWidget() {
        val state = _playerState.value
        AudioPlayerWidget.updateAllWidgets(
            context,
            state.currentTrack?.title,
            state.currentTrack?.artist,
            state.isPlaying
        )
    }

    override fun onPlaybackStateChanged(state: Int) {
        when (state) {
            Player.STATE_READY -> {
                exoPlayer?.duration?.let { duration ->
                    if (duration > 0) {
                        _playerState.update { it.copy(duration = duration) }
                    }
                }
            }
            Player.STATE_ENDED -> {
                next()
            }
            else -> {}
        }
    }

    override fun onPlayerError(error: PlaybackException) {
        _playerState.update {
            it.copy(error = error.localizedMessage, isPlaying = false)
        }
    }

    private fun startProgressUpdate() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                exoPlayer?.let { player ->
                    if (player.isPlaying) {
                        _playerState.update {
                            it.copy(
                                currentPosition = player.currentPosition,
                                duration = if (player.duration > 0) player.duration else it.duration
                            )
                        }
                    }
                }
                delay(250)
            }
        }
    }

    override fun setVolume(volume: Float) {
        currentVolume = volume.coerceIn(0f, 1f)
        exoPlayer?.volume = currentVolume
    }

    override fun getVolume(): Float = currentVolume

    override fun setShuffleEnabled(enabled: Boolean) {
        shuffleEnabled = enabled
        exoPlayer?.shuffleModeEnabled = enabled
    }

    override fun setRepeatMode(mode: RepeatMode) {
        repeatMode = mode
        exoPlayer?.repeatMode = when (mode) {
            RepeatMode.OFF -> Player.REPEAT_MODE_OFF
            RepeatMode.ONE -> Player.REPEAT_MODE_ONE
            RepeatMode.ALL -> Player.REPEAT_MODE_ALL
        }
    }

    override fun setSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        if (minutes <= 0) return
        sleepTimerJob = scope.launch {
            delay(minutes * 60_000L)
            pause()
            _playerState.update { it.copy(isPlaying = false) }
        }
    }

    override fun cancelSleepTimer() {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
    }

    private fun startForegroundService() {
        if (serviceStarted) return
        serviceStarted = true
        val intent = Intent(context, PlaybackService::class.java)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
    }

    private fun stopForegroundService() {
        if (!serviceStarted) return
        serviceStarted = false
        val intent = Intent(context, PlaybackService::class.java)
        context.stopService(intent)
    }
}