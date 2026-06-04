package com.example.mediamodern.ui.screens

import android.app.Activity
import android.content.pm.ActivityInfo
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.example.mediamodern.data.manager.SettingsDataStore
import com.example.mediamodern.data.model.VideoTrack
import com.example.mediamodern.ui.theme.*
import com.example.mediamodern.viewmodel.VideoViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private fun Long.formatDuration(): String {
    val hours = this / 3600000
    val minutes = (this % 3600000) / 60000
    val seconds = (this % 60000) / 1000
    return if (hours > 0) {
        String.format("%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format("%d:%02d", minutes, seconds)
    }
}

@OptIn(UnstableApi::class)
@Composable
fun VideoPlayerScreen(
    viewModel: VideoViewModel,
    settingsDataStore: SettingsDataStore,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val currentVideo = playerState.currentVideo
    val isPlaying = playerState.isPlaying
    val currentPosition = playerState.currentPosition
    val duration = playerState.duration
    val playlist = playerState.playlist

    var showControls by rememberSaveable { mutableStateOf(true) }
    var isFullscreen by rememberSaveable { mutableStateOf(false) }
    var isLocked by rememberSaveable { mutableStateOf(false) }
    var playbackSpeed by rememberSaveable { mutableStateOf(1.0f) }
    var showSeekFeedback by remember { mutableStateOf<String?>(null) }
    var showTracksDialog by remember { mutableStateOf(false) }
    
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val activity = context as? Activity
    val exoPlayer = viewModel.player

    LaunchedEffect(playbackSpeed) {
        exoPlayer?.setPlaybackSpeed(playbackSpeed)
    }

    LaunchedEffect(isFullscreen) {
        activity?.requestedOrientation = if (isFullscreen) {
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        } else {
            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    LaunchedEffect(showControls, isPlaying, isLocked) {
        if (showControls && isPlaying && !isLocked) {
            delay(4000)
            showControls = false
        }
    }

    if (currentVideo == null) return

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                if (!isLocked) showControls = !showControls else showControls = true
            }
    ) {
        // Player View
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                }
            },
            update = { playerView -> playerView.player = exoPlayer },
            modifier = Modifier.fillMaxSize()
        )

        // Seek Feedback
        SeekFeedbackOverlay(showSeekFeedback)

        // Controls Overlay
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn() + slideInVertically { if (isFullscreen) 0 else it / 4 },
            exit = fadeOut() + slideOutVertically { if (isFullscreen) 0 else it / 4 }
        ) {
            VideoControlsOverlay(
                currentVideo = currentVideo,
                currentPosition = currentPosition,
                duration = duration,
                isPlaying = isPlaying,
                isLocked = isLocked,
                isFullscreen = isFullscreen,
                playbackSpeed = playbackSpeed,
                playerState = playerState,
                onBack = onNavigateBack,
                onPlayPause = { if (isPlaying) viewModel.pause() else viewModel.resume() },
                onSeek = { viewModel.seekTo(it) },
                onPrevious = { viewModel.playPrevious() },
                onNext = { viewModel.playNext() },
                onToggleLock = { isLocked = !isLocked },
                onToggleFullscreen = { isFullscreen = !isFullscreen },
                onShowTracks = { showTracksDialog = true },
                onSpeedChange = { playbackSpeed = it }
            )
        }
        
        // Track Selection Dialog
        if (showTracksDialog) {
            TrackSelectionDialog(
                audioTracks = playerState.audioTracks,
                subtitleTracks = playerState.subtitleTracks,
                onAudioTrackSelected = { viewModel.selectAudioTrack(it.id) },
                onSubtitleTrackSelected = { viewModel.selectSubtitleTrack(it?.id) },
                onAddExternalSubtitle = { uri ->
                    val mimeType = if (uri.toString().endsWith(".vtt", ignoreCase = true)) "text/vtt" else "application/x-subrip"
                    viewModel.addExternalSubtitle(uri, mimeType, label = "Externe")
                },
                onDismiss = { showTracksDialog = false }
            )
        }
    }
}

@Composable
private fun VideoControlsOverlay(
    currentVideo: com.example.mediamodern.data.model.Video,
    currentPosition: Long,
    duration: Long,
    isPlaying: Boolean,
    isLocked: Boolean,
    isFullscreen: Boolean,
    playbackSpeed: Float,
    playerState: com.example.mediamodern.data.model.VideoPlayerState,
    onBack: () -> Unit,
    onPlayPause: () -> Unit,
    onSeek: (Long) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToggleLock: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onShowTracks: () -> Unit,
    onSpeedChange: (Float) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.7f),
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.7f)
                    )
                )
            )
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.background(Color.White.copy(alpha = 0.15f), CircleShape)
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = Color.White)
            }
            
            Spacer(Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    currentVideo.title,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "Lecture en cours",
                    color = Color.White.copy(alpha = 0.6f),
                    style = MaterialTheme.typography.labelSmall
                )
            }

            IconButton(onClick = onShowTracks, modifier = Modifier.background(Color.White.copy(alpha = 0.15f), CircleShape)) {
                Icon(Icons.Rounded.Settings, null, tint = Color.White)
            }
        }

        // Center Controls
        if (!isLocked) {
            Row(
                modifier = Modifier.fillMaxWidth().align(Alignment.Center),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onPrevious, modifier = Modifier.size(56.dp)) {
                    Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White, modifier = Modifier.size(32.dp))
                }
                
                Spacer(Modifier.width(32.dp))
                
                Surface(
                    onClick = onPlayPause,
                    modifier = Modifier.size(80.dp).shadow(24.dp, CircleShape),
                    shape = CircleShape,
                    color = ModernPrimary
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(42.dp)
                        )
                    }
                }

                Spacer(Modifier.width(32.dp))

                IconButton(onClick = onNext, modifier = Modifier.size(56.dp)) {
                    Icon(Icons.Rounded.SkipNext, null, tint = Color.White, modifier = Modifier.size(32.dp))
                }
            }
        }

        // Bottom Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(24.dp)
        ) {
            if (!isLocked) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(currentPosition.formatDuration(), color = Color.White, style = MaterialTheme.typography.labelMedium)
                    
                    var showSpeedMenu by remember { mutableStateOf(false) }
                    Box {
                        TextButton(onClick = { showSpeedMenu = true }) {
                            Text("${playbackSpeed}x", color = ModernPrimary, fontWeight = FontWeight.Bold)
                        }
                        DropdownMenu(expanded = showSpeedMenu, onDismissRequest = { showSpeedMenu = false }) {
                            listOf(0.5f, 1.0f, 1.5f, 2.0f).forEach { speed ->
                                DropdownMenuItem(
                                    text = { Text("${speed}x") },
                                    onClick = { onSpeedChange(speed); showSpeedMenu = false }
                                )
                            }
                        }
                    }

                    Text(duration.formatDuration(), color = Color.White.copy(alpha = 0.6f), style = MaterialTheme.typography.labelMedium)
                }

                Slider(
                    value = if (duration > 0) currentPosition.toFloat() / duration.toFloat() else 0f,
                    onValueChange = { onSeek((it * duration).toLong()) },
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = ModernPrimary,
                        inactiveTrackColor = Color.White.copy(alpha = 0.24f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onToggleLock) {
                        Icon(if (isLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen, null, tint = Color.White)
                    }
                    
                    IconButton(onClick = onToggleFullscreen) {
                        Icon(if (isFullscreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen, null, tint = Color.White)
                    }
                }
            } else {
                // Only lock button when locked
                IconButton(
                    onClick = onToggleLock,
                    modifier = Modifier.align(Alignment.CenterHorizontally).background(Color.White.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(Icons.Rounded.Lock, null, tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun SeekFeedbackOverlay(feedback: String?) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        AnimatedVisibility(visible = feedback != null, enter = fadeIn() + scaleIn(), exit = fadeOut() + scaleOut()) {
            feedback?.let {
                Surface(
                    color = Color.Black.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        it,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun TrackSelectionDialog(
    audioTracks: List<VideoTrack>,
    subtitleTracks: List<VideoTrack>,
    onAudioTrackSelected: (VideoTrack) -> Unit,
    onSubtitleTrackSelected: (VideoTrack?) -> Unit,
    onAddExternalSubtitle: (android.net.Uri) -> Unit,
    onDismiss: () -> Unit
) {
    val subtitlePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        uri?.let { onAddExternalSubtitle(it) }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.padding(24.dp).fillMaxWidth().verticalScroll(rememberScrollState())) {
                Text("Options de lecture", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(24.dp))
                
                Text("AUDIO", style = MaterialTheme.typography.labelLarge, color = ModernPrimary, fontWeight = FontWeight.ExtraBold)
                audioTracks.forEach { track ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { onAudioTrackSelected(track) }.padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = track.isSelected, onClick = null)
                        Spacer(Modifier.width(12.dp))
                        Text(track.name, style = MaterialTheme.typography.bodyLarge)
                    }
                }

                Spacer(Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("SOUS-TITRES", style = MaterialTheme.typography.labelLarge, color = ModernPrimary, fontWeight = FontWeight.ExtraBold)
                    TextButton(onClick = { subtitlePickerLauncher.launch("*/*") }) {
                        Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Ajouter")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().clickable { onSubtitleTrackSelected(null) }.padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = subtitleTracks.none { it.isSelected }, onClick = null)
                    Spacer(Modifier.width(12.dp))
                    Text("Aucun", style = MaterialTheme.typography.bodyLarge)
                }
                subtitleTracks.forEach { track ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { onSubtitleTrackSelected(track) }.padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = track.isSelected, onClick = null)
                        Spacer(Modifier.width(12.dp))
                        Text(track.name, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Fermer")
                }
            }
        }
    }
}
