package com.example.mediamodern.ui.screens

import android.app.Activity
import android.content.pm.ActivityInfo
import android.view.ViewGroup
import android.widget.FrameLayout
import kotlin.OptIn
import androidx.annotation.OptIn as AndroidOptIn
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.mediamodern.ui.theme.ModernAccent
import com.example.mediamodern.ui.theme.ModernGradientEnd
import com.example.mediamodern.ui.theme.ModernGradientStart
import com.example.mediamodern.ui.theme.ModernPrimary
import com.example.mediamodern.viewmodel.VideoViewModel
import kotlinx.coroutines.delay
import android.content.pm.PackageManager
import android.os.Build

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

private fun Long.formatFileSize(): String {
    val mb = this / (1024.0 * 1024.0)
    return if (mb >= 1024) {
        String.format("%.1f GB", mb / 1024.0)
    } else {
        String.format("%.1f MB", mb)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@AndroidOptIn(UnstableApi::class)
@Composable
fun VideoPlayerScreen(
    viewModel: VideoViewModel,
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
    var showQualityMenu by rememberSaveable { mutableStateOf(false) }
    var showSpeedMenu by rememberSaveable { mutableStateOf(false) }
    val isFullscreen = true
    val isLandscape = true
    var isLocked by rememberSaveable { mutableStateOf(false) }
    var playbackSpeed by rememberSaveable { mutableStateOf(1.0f) }
    var showSeekFeedback by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val context = LocalContext.current
    val activity = context as? Activity

    val exoPlayer = viewModel.player

    LaunchedEffect(playbackSpeed) {
        exoPlayer?.setPlaybackSpeed(playbackSpeed)
    }

    LaunchedEffect(Unit) {
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
    }

    BackHandler(enabled = isLocked) {
        // Do nothing while locked
    }

    LaunchedEffect(isPlaying) {
        exoPlayer?.playWhenReady = isPlaying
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

    if (currentVideo == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(
                    color = ModernPrimary,
                    strokeWidth = 3.dp
                )
                Spacer(modifier = Modifier.height(20.dp))
                Text("Chargement...", color = Color.White.copy(alpha = 0.7f))
            }
        }
        return
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .then(
                if (isFullscreen) Modifier else Modifier.windowInsetsPadding(WindowInsets.statusBars)
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                if (!isLocked) {
                    showControls = !showControls
                } else {
                    // Show a small lock icon briefly?
                    showControls = true
                    // and hide it quickly
                }
            }
    ) {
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
                    setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
                }
            },
            update = { playerView ->
                playerView.player = exoPlayer
                playerView.resizeMode = if (isFullscreen) AspectRatioFrameLayout.RESIZE_MODE_FIT else AspectRatioFrameLayout.RESIZE_MODE_FIT
            },
            modifier = if (isFullscreen) {
                Modifier.fillMaxSize()
            } else {
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .align(Alignment.Center)
            }
        )

        // Gesture overlays for double tap to seek
        Row(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = {
                                if (!isLocked) showControls = !showControls
                                else showControls = true
                            },
                            onDoubleTap = {
                                if (!isLocked) {
                                    val newPos = (currentPosition - 10000).coerceAtLeast(0)
                                    viewModel.seekTo(newPos)
                                    showSeekFeedback = "« 10s"
                                }
                            }
                        )
                    }
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = {
                                if (!isLocked) showControls = !showControls
                                else showControls = true
                            },
                            onDoubleTap = {
                                if (!isLocked) {
                                    val newPos = (currentPosition + 10000).coerceAtMost(duration)
                                    viewModel.seekTo(newPos)
                                    showSeekFeedback = "10s »"
                                }
                            }
                        )
                    }
            )
        }

        // Seek feedback animation
        LaunchedEffect(showSeekFeedback) {
            if (showSeekFeedback != null) {
                delay(600)
                showSeekFeedback = null
            }
        }

        AnimatedVisibility(
            visible = showSeekFeedback != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            showSeekFeedback?.let { feedback ->
                Surface(
                    color = Color.Black.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Text(
                        text = feedback,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(animationSpec = tween(400)),
            exit = fadeOut(animationSpec = tween(400))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (!isLocked) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.8f),
                                        Color.Transparent,
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.8f)
                                    )
                                )
                            )
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (isFullscreen) Modifier else Modifier.padding(bottom = if (isLocked) 0.dp else 40.dp)
                        )
                ) {
                    GlassTopControls(
                        title = currentVideo.title,
                        duration = currentVideo.duration,
                        onBack = onNavigateBack,
                        showQualityMenu = showQualityMenu,
                        onDismissQuality = { showQualityMenu = false },
                        onQualityClick = { showQualityMenu = true },
                        showSpeedMenu = showSpeedMenu,
                        onDismissSpeed = { showSpeedMenu = false },
                        onSpeedClick = { showSpeedMenu = true },
                        playbackSpeed = playbackSpeed,
                        onSpeedSelect = { playbackSpeed = it },
                        isFullscreen = isFullscreen,
                        isLocked = isLocked
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    GlassCenterControls(
                        isPlaying = isPlaying,
                        onPlayPause = { if (isPlaying) viewModel.pause() else viewModel.resume() },
                        isLocked = isLocked,
                        onToggleLock = { isLocked = !isLocked },
                        onRewind = {
                            val newPosition = (currentPosition - 10000).coerceAtLeast(0)
                            viewModel.seekTo(newPosition)
                        },
                        onForward = {
                            val newPosition = (currentPosition + 10000).coerceAtMost(duration)
                            viewModel.seekTo(newPosition)
                        }
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    if (!isLocked) {
                        GlassBottomControls(
                            currentPosition = currentPosition,
                            duration = duration,
                            onSeek = { viewModel.seekTo(it.toLong()) },
                            onPrevious = { viewModel.playPrevious() },
                            onNext = { viewModel.playNext() },
                            hasPrevious = playerState.currentIndex > 0,
                            hasNext = playerState.currentIndex < playlist.size - 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassTopControls(
    title: String,
    duration: Long,
    onBack: () -> Unit,
    showQualityMenu: Boolean,
    onDismissQuality: () -> Unit,
    onQualityClick: () -> Unit,
    showSpeedMenu: Boolean,
    onDismissSpeed: () -> Unit,
    onSpeedClick: () -> Unit,
    playbackSpeed: Float,
    onSpeedSelect: (Float) -> Unit,
    isFullscreen: Boolean,
    isLocked: Boolean
) {
    if (isLocked) return

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.6f),
                        Color.Transparent
                    )
                )
            )
            .padding(horizontal = 12.dp, vertical = if (isFullscreen) 16.dp else 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.15f))
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.ArrowBack,
                contentDescription = "Retour",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${duration.formatDuration()}  •  ${duration.formatFileSize()}",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.6f)
            )
        }

        // Speed Selector
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.15f))
                .clickable(onClick = onSpeedClick),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${playbackSpeed}x",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            DropdownMenu(
                expanded = showSpeedMenu,
                onDismissRequest = onDismissSpeed,
                modifier = Modifier
                    .background(
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                        RoundedCornerShape(16.dp)
                    )
            ) {
                listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { speed ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                "${speed}x",
                                fontWeight = if (speed == playbackSpeed) FontWeight.Bold else FontWeight.Medium,
                                color = if (speed == playbackSpeed) ModernPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        },
                        onClick = {
                            onSpeedSelect(speed)
                            onDismissSpeed()
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.15f))
                .clickable(onClick = onQualityClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.HighQuality,
                contentDescription = "Qualité",
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
            DropdownMenu(
                expanded = showQualityMenu,
                onDismissRequest = onDismissQuality,
                modifier = Modifier
                    .background(
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                        RoundedCornerShape(16.dp)
                    )
            ) {
                listOf("Auto", "1080p", "720p", "480p").forEach { quality ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                quality,
                                fontWeight = FontWeight.Medium
                            )
                        },
                        onClick = { onDismissQuality() }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.15f))
                .clickable { },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.Share,
                contentDescription = "Partager",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun GlassCenterControls(
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    isLocked: Boolean,
    onToggleLock: () -> Unit,
    onRewind: () -> Unit,
    onForward: () -> Unit
) {
    val playButtonScale by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 1.1f,
        animationSpec = tween(300),
        label = "playScale"
    )

    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        if (!isLocked) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Rewind 10s
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.15f))
                        .clickable(onClick = onRewind),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.Replay10,
                        contentDescription = "Reculer 10s",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.width(40.dp))

                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .scale(playButtonScale)
                        .shadow(16.dp, CircleShape, spotColor = ModernPrimary)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f))
                        .clickable { onPlayPause() },
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        modifier = Modifier.size(88.dp),
                        shape = CircleShape,
                        color = Color.Transparent,
                        border = androidx.compose.foundation.BorderStroke(2.dp, Brush.linearGradient(listOf(ModernGradientStart, ModernGradientEnd)))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            ModernPrimary.copy(alpha = 0.35f),
                                            Color.Transparent
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Lecture",
                                tint = Color.White,
                                modifier = Modifier.size(52.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(40.dp))

                // Forward 10s
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.15f))
                        .clickable(onClick = onForward),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.Forward10,
                        contentDescription = "Avancer 10s",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }

        // Lock button (always visible when controls are shown)
        Box(
            modifier = Modifier
                .padding(start = 24.dp)
                .align(Alignment.CenterStart)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(if (isLocked) ModernPrimary.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.15f))
                    .clickable(onClick = onToggleLock),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (isLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                    contentDescription = if (isLocked) "Déverrouiller" else "Verrouiller",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GlassBottomControls(
    currentPosition: Long,
    duration: Long,
    onSeek: (Float) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    hasPrevious: Boolean,
    hasNext: Boolean
) {
    val progress = if (duration > 0) currentPosition.toFloat() / duration.toFloat() else 0f

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.6f)
                    )
                )
            )
            .padding(
                start = 24.dp,
                end = 24.dp,
                top = 12.dp,
                bottom = 24.dp
            )
    ) {
        Slider(
            value = progress,
            onValueChange = { onSeek(it * duration) },
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = ModernPrimary,
                inactiveTrackColor = Color.White.copy(alpha = 0.25f),
                activeTickColor = Color.Transparent,
                inactiveTickColor = Color.Transparent
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp),
            thumb = {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .shadow(6.dp, CircleShape)
                )
            }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = currentPosition.formatDuration(),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.9f),
                fontWeight = FontWeight.Bold
            )

            Text(
                text = duration.formatDuration(),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.6f),
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                GlassIconButton(
                    icon = Icons.Rounded.SkipPrevious,
                    contentDescription = "Précedent",
                    enabled = hasPrevious,
                    onClick = onPrevious
                )

                Spacer(modifier = Modifier.width(16.dp))

                GlassIconButton(
                    icon = Icons.Rounded.SkipNext,
                    contentDescription = "Suivant",
                    enabled = hasNext,
                    onClick = onNext
                )
            }
        }
    }
}

@Composable
private fun GlassIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String?,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val alpha = if (enabled) 1f else 0.35f

    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.1f * alpha))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = contentDescription,
            tint = Color.White.copy(alpha = alpha),
            modifier = Modifier.size(22.dp)
        )
    }
}
