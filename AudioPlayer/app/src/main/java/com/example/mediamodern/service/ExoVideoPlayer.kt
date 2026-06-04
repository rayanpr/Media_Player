package com.example.mediamodern.service

import android.content.Context
import android.net.Uri
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.TrackSelectionParameters
import androidx.media3.common.Tracks
import androidx.media3.exoplayer.ExoPlayer
import com.example.mediamodern.data.model.Video
import com.example.mediamodern.data.model.VideoPlayerState
import com.example.mediamodern.data.model.VideoTrack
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

class ExoVideoPlayer(private val context: Context) : VideoPlayer, Player.Listener {

    private var exoPlayer: ExoPlayer? = null
    override val player: Player? get() = exoPlayer
    private val _playerState = MutableStateFlow(VideoPlayerState())
    override val playerState: StateFlow<VideoPlayerState> = _playerState.asStateFlow()

    private var playlist: List<Video> = emptyList()
    private var progressJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var currentVolume: Float = 1.0f

    init {
        initializePlayer()
    }

    private fun initializePlayer() {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
            .build()

        exoPlayer = ExoPlayer.Builder(context)
            .setAudioAttributes(audioAttributes, true)
            .build()
            .apply {
                addListener(this@ExoVideoPlayer)
                playWhenReady = false
                volume = 1.0f
                
                trackSelectionParameters = TrackSelectionParameters.Builder(context)
                    .build()
            }
        startProgressUpdate()
    }

    override fun play(video: Video) {
        if (video.videoUri == Uri.EMPTY || video.duration == 0L) {
            _playerState.update { it.copy(error = "Video invalide") }
            return
        }

        if (!playlist.contains(video)) {
            val newPlaylist = playlist + video
            setPlaylist(newPlaylist)
        }

        val index = playlist.indexOf(video)
        if (index >= 0) {
            playAtIndex(index)
        }
    }

    override fun playAtIndex(index: Int) {
        if (index !in playlist.indices) return

        val video = playlist[index]
        if (video.videoUri == Uri.EMPTY) return

        exoPlayer?.apply {
            seekTo(index, 0L)
            playWhenReady = true
            volume = currentVolume
        }

        _playerState.update {
            it.copy(
                currentVideo = video,
                currentIndex = index,
                isPlaying = true,
                currentPosition = 0L,
                duration = video.duration,
                error = null
            )
        }
    }

    override fun pause() {
        exoPlayer?.pause()
        _playerState.update { it.copy(isPlaying = false) }
    }

    override fun resume() {
        exoPlayer?.play()
        _playerState.update { it.copy(isPlaying = true) }
    }

    override fun stop() {
        exoPlayer?.apply {
            seekTo(0)
            playWhenReady = false
        }
        _playerState.update { it.copy(isPlaying = false, currentPosition = 0L) }
    }

    override fun seekTo(position: Long) {
        exoPlayer?.seekTo(position)
    }

    override fun setVolume(volume: Float) {
        currentVolume = volume.coerceIn(0f, 1f)
        exoPlayer?.volume = currentVolume
    }

    override fun setPlaylist(videos: List<Video>) {
        this.playlist = videos
        if (videos.isNotEmpty()) {
            val mediaItems = videos.map { video ->
                MediaItem.Builder()
                    .setUri(video.videoUri)
                    .setMediaId(video.id.toString())
                    .build()
            }
            exoPlayer?.apply {
                setMediaItems(mediaItems)
                prepare()
            }
            _playerState.update { it.copy(playlist = videos) }
        }
    }

    override fun selectAudioTrack(trackId: String) {
        exoPlayer?.let { player ->
            val tracks = player.currentTracks
            for (group in tracks.groups) {
                if (group.type == C.TRACK_TYPE_AUDIO) {
                    for (i in 0 until group.length) {
                        val format = group.getTrackFormat(i)
                        if ((format.id ?: i.toString()) == trackId) {
                            player.trackSelectionParameters = player.trackSelectionParameters
                                .buildUpon()
                                .setOverrideForType(
                                    TrackSelectionOverride(group.mediaTrackGroup, i)
                                )
                                .build()
                            return
                        }
                    }
                }
            }
        }
    }

    override fun selectSubtitleTrack(trackId: String?) {
        exoPlayer?.let { player ->
            if (trackId == null) {
                player.trackSelectionParameters = player.trackSelectionParameters
                    .buildUpon()
                    .setDisabledTrackTypes(setOf(C.TRACK_TYPE_TEXT))
                    .build()
            } else {
                val tracks = player.currentTracks
                for (group in tracks.groups) {
                    if (group.type == C.TRACK_TYPE_TEXT) {
                        for (i in 0 until group.length) {
                            val format = group.getTrackFormat(i)
                            if ((format.id ?: i.toString()) == trackId) {
                                player.trackSelectionParameters = player.trackSelectionParameters
                                    .buildUpon()
                                    .setDisabledTrackTypes(emptySet())
                                    .setOverrideForType(
                                        TrackSelectionOverride(group.mediaTrackGroup, i)
                                    )
                                    .build()
                                return
                            }
                        }
                    }
                }
            }
        }
    }

    override fun addExternalSubtitle(uri: android.net.Uri, mimeType: String, language: String?, label: String?) {
        exoPlayer?.let { player ->
            val currentItem = player.currentMediaItem ?: return
            val subtitleConfig = MediaItem.SubtitleConfiguration.Builder(uri)
                .setMimeType(mimeType)
                .setLanguage(language)
                .setLabel(label)
                .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                .build()

            val newItem = currentItem.buildUpon()
                .setSubtitleConfigurations(currentItem.localConfiguration?.subtitleConfigurations.orEmpty() + subtitleConfig)
                .build()

            val currentPosition = player.currentPosition
            val playWhenReady = player.playWhenReady
            
            player.setMediaItem(newItem, false)
            player.prepare()
            player.seekTo(currentPosition)
            player.playWhenReady = playWhenReady
        }
    }

    override fun release() {
        scope.cancel()
        progressJob?.cancel()
        exoPlayer?.removeListener(this)
        exoPlayer?.release()
        exoPlayer = null
    }

    override fun onIsPlayingChanged(isPlaying: Boolean) {
        _playerState.update { it.copy(isPlaying = isPlaying) }
    }

    override fun onTracksChanged(tracks: Tracks) {
        val audioTracks = mutableListOf<VideoTrack>()
        val subtitleTracks = mutableListOf<VideoTrack>()

        for (group in tracks.groups) {
            when (group.type) {
                C.TRACK_TYPE_AUDIO -> {
                    for (i in 0 until group.length) {
                        val format = group.getTrackFormat(i)
                        audioTracks.add(
                            VideoTrack(
                                id = format.id ?: i.toString(),
                                name = format.label ?: format.language ?: "Audio ${audioTracks.size + 1}",
                                language = format.language,
                                isSelected = group.isTrackSelected(i)
                            )
                        )
                    }
                }
                C.TRACK_TYPE_TEXT -> {
                    for (i in 0 until group.length) {
                        val format = group.getTrackFormat(i)
                        subtitleTracks.add(
                            VideoTrack(
                                id = format.id ?: i.toString(),
                                name = format.label ?: format.language ?: "Subtitle ${subtitleTracks.size + 1}",
                                language = format.language,
                                isSelected = group.isTrackSelected(i)
                            )
                        )
                    }
                }
            }
        }

        _playerState.update {
            it.copy(
                audioTracks = audioTracks,
                subtitleTracks = subtitleTracks
            )
        }
    }

    override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
        val currentIndex = exoPlayer?.currentMediaItemIndex ?: -1
        if (currentIndex >= 0 && currentIndex < playlist.size) {
            val video = playlist[currentIndex]
            _playerState.update {
                it.copy(
                    currentVideo = video,
                    currentIndex = currentIndex,
                    duration = video.duration,
                    currentPosition = 0L
                )
            }
        }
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
                // Auto play next
                val nextIndex = (_playerState.value.currentIndex + 1) % playlist.size
                if (nextIndex > 0) playAtIndex(nextIndex)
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
}