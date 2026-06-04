package com.example.mediamodern.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.mediamodern.data.model.Track
import com.example.mediamodern.ui.components.SeekBar
import com.example.mediamodern.ui.theme.*
import com.example.mediamodern.viewmodel.MediaPlayerViewModel
import kotlinx.coroutines.delay

@Composable
fun FullPlayerScreen(
    viewModel: MediaPlayerViewModel,
    onNavigateBack: () -> Unit,
    onEqualizerClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val currentTrack = playerState.currentTrack ?: return
    val isPlaying = playerState.isPlaying
    val currentPosition = playerState.currentPosition
    val duration = playerState.duration
    val context = LocalContext.current
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()

    val currentLyrics by viewModel.currentLyrics.collectAsStateWithLifecycle()
    val currentLyricIndex by viewModel.currentLyricIndex.collectAsStateWithLifecycle()
    var showLyrics by remember { mutableStateOf(false) }

    var showAddToPlaylistDialog by remember { mutableStateOf(false) }
    var showSleepTimerDialog by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Dynamic Blurred Background
        Box(modifier = Modifier.fillMaxSize()) {
            if (currentTrack.albumArtUri != null) {
                AsyncImage(
                    model = currentTrack.albumArtUri,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize().alpha(0.4f).blur(50.dp),
                    contentScale = ContentScale.Crop
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                MaterialTheme.colorScheme.background.copy(alpha = 0.5f),
                                MaterialTheme.colorScheme.background
                            )
                        )
                    )
            )
        }

        Column(
            modifier = Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier.background(MaterialTheme.colorScheme.surface.copy(alpha = 0.3f), CircleShape)
                ) {
                    Icon(Icons.Rounded.KeyboardArrowDown, null, modifier = Modifier.size(32.dp))
                }
                Text(
                    "LECTURE EN COURS",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showLyrics = !showLyrics },
                        modifier = Modifier.background(MaterialTheme.colorScheme.surface.copy(alpha = 0.3f), CircleShape)
                    ) {
                        Icon(
                            Icons.Rounded.Mic,
                            null,
                            tint = if (showLyrics) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                Box {
                    var showMenu by remember { mutableStateOf(false) }
                    IconButton(
                        onClick = { showMenu = true },
                        modifier = Modifier.background(MaterialTheme.colorScheme.surface.copy(alpha = 0.3f), CircleShape)
                    ) {
                        Icon(Icons.Rounded.MoreVert, null)
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Ajouter à la playlist") },
                            onClick = { showMenu = false; showAddToPlaylistDialog = true },
                            leadingIcon = { Icon(Icons.Rounded.PlaylistAdd, null) }
                        )
                        DropdownMenuItem(
                            text = { Text("Partager") },
                            onClick = {
                                val sendIntent = android.content.Intent().apply {
                                    action = android.content.Intent.ACTION_SEND
                                    putExtra(android.content.Intent.EXTRA_TEXT, "${currentTrack.title} - ${currentTrack.artist}")
                                    type = "text/plain"
                                }
                                val shareIntent = android.content.Intent.createChooser(sendIntent, null)
                                context.startActivity(shareIntent)
                                showMenu = false
                            },
                            leadingIcon = { Icon(Icons.Rounded.Share, null) }
                        )
                        DropdownMenuItem(
                            text = { Text("Minuteur de sommeil") },
                            onClick = { showMenu = false; showSleepTimerDialog = true },
                            leadingIcon = { Icon(Icons.Rounded.Timer, null) }
                        )
                        DropdownMenuItem(
                            text = { Text("Égaliseur") },
                            onClick = { showMenu = false; onEqualizerClick() },
                            leadingIcon = { Icon(Icons.Rounded.Tune, null) }
                        )
                    }

                    if (showAddToPlaylistDialog) {
                        com.example.mediamodern.ui.components.AddToPlaylistDialog(
                            playlists = playlists,
                            onPlaylistSelected = { playlist ->
                                viewModel.addToPlaylist(playlist.id, currentTrack)
                                showAddToPlaylistDialog = false
                            },
                            onDismiss = { showAddToPlaylistDialog = false },
                            onCreatePlaylist = { showAddToPlaylistDialog = false }
                        )
                    }

                    if (showSleepTimerDialog) {
                        SleepTimerDialog(
                            onSetTimer = { minutes ->
                                viewModel.setSleepTimer(minutes)
                                showSleepTimerDialog = false
                            },
                            onCancelTimer = {
                                viewModel.cancelSleepTimer()
                                showSleepTimerDialog = false
                            },
                            onDismiss = { showSleepTimerDialog = false }
                        )
                    }
                }
                }
            }

            if (showLyrics && currentLyrics.isNotEmpty()) {
                val listState = rememberLazyListState()
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    if (currentTrack.albumArtUri != null) {
                        AsyncImage(
                            model = currentTrack.albumArtUri,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize().alpha(0.4f).blur(50.dp),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Box(
                        modifier = Modifier.fillMaxSize().background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    MaterialTheme.colorScheme.background.copy(alpha = 0.5f),
                                    MaterialTheme.colorScheme.background
                                )
                            )
                        )
                    )
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        itemsIndexed(currentLyrics) { index, line ->
                            val isActive = index == currentLyricIndex
                            Text(
                                text = line.text,
                                fontSize = if (isActive) 24.sp else 16.sp,
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                                color = if (isActive) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    LaunchedEffect(currentLyricIndex) {
                        if (currentLyricIndex >= 0) {
                            listState.animateScrollToItem(maxOf(0, currentLyricIndex - 2))
                        }
                    }
                }
            } else {
                Spacer(Modifier.weight(0.4f))

            // Album Art Hero
            val albumScale by animateFloatAsState(if (isPlaying) 1f else 0.9f, spring(dampingRatio = 0.6f, stiffness = 300f))
            Surface(
                modifier = Modifier
                    .aspectRatio(1f)
                    .fillMaxWidth(0.9f)
                    .scale(albumScale)
                    .shadow(48.dp, RoundedCornerShape(32.dp), spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(32.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                if (currentTrack.albumArtUri != null) {
                    AsyncImage(
                        model = currentTrack.albumArtUri,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.MusicNote, null, modifier = Modifier.size(120.dp), tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            Spacer(Modifier.weight(0.4f))

            // Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        currentTrack.title,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-1).sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        currentTrack.artist,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                        fontWeight = FontWeight.Medium
                    )
                }
                
                IconButton(
                    onClick = { viewModel.toggleFavorite(currentTrack) },
                    modifier = Modifier.background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape)
                ) {
                    val isFavorite by viewModel.isTrackInFavorites.collectAsStateWithLifecycle()
                    Icon(
                        if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        null,
                        tint = if (isFavorite) Color.Red else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // SeekBar
            SeekBar(
                currentPosition = currentPosition,
                duration = duration,
                onSeek = { viewModel.onSeek(it) }
            )

            Spacer(Modifier.height(32.dp))

            // Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { /* Shuffle logic */ }) {
                    Icon(Icons.Rounded.Shuffle, null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
                }

                IconButton(onClick = { viewModel.onPrevious() }, modifier = Modifier.size(56.dp)) {
                    Icon(Icons.Rounded.SkipPrevious, null, modifier = Modifier.size(38.dp))
                }

                Surface(
                    onClick = { viewModel.onPlayPause() },
                    modifier = Modifier.size(80.dp).shadow(24.dp, CircleShape, spotColor = MaterialTheme.colorScheme.primary),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(42.dp)
                        )
                    }
                }

                IconButton(onClick = { viewModel.onNext() }, modifier = Modifier.size(56.dp)) {
                    Icon(Icons.Rounded.SkipNext, null, modifier = Modifier.size(38.dp))
                }

                IconButton(onClick = { /* Repeat logic */ }) {
                    Icon(Icons.Rounded.Repeat, null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
                }
            }

            Spacer(Modifier.height(24.dp))

            // Speed Control
            var showSpeedMenu by remember { mutableStateOf(false) }
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                TextButton(
                    onClick = { showSpeedMenu = true },
                    modifier = Modifier.background(MaterialTheme.colorScheme.primary.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.SlowMotionVideo, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "VITESSE: ${viewModel.getPlaybackSpeed()}x",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                DropdownMenu(expanded = showSpeedMenu, onDismissRequest = { showSpeedMenu = false }) {
                    listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { speed ->
                        DropdownMenuItem(
                            text = { Text("${speed}x") },
                            onClick = {
                                viewModel.setPlaybackSpeed(speed)
                                showSpeedMenu = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.weight(0.2f))
            }
        }
    }
}

@Composable
private fun SleepTimerDialog(
    onSetTimer: (Int) -> Unit,
    onCancelTimer: () -> Unit,
    onDismiss: () -> Unit
) {
    val presets = listOf(5, 10, 15, 30, 45, 60)
    var selectedMinutes by remember { mutableIntStateOf(15) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Minuteur de sommeil", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                presets.forEach { minutes ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedMinutes = minutes }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedMinutes == minutes,
                            onClick = { selectedMinutes = minutes }
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = when {
                                minutes < 60 -> "$minutes min"
                                else -> "${minutes / 60} h"
                            },
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSetTimer(selectedMinutes) }) {
                Text("Démarrer")
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onCancelTimer) {
                    Text("Annuler le minuteur")
                }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onDismiss) {
                    Text("Fermer")
                }
            }
        }
    )
}

private fun formatTime(ms: Long): String {
    val sec = (ms / 1000) % 60
    val min = (ms / 1000) / 60
    return String.format("%d:%02d", min, sec)
}