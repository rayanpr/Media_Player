package com.example.mediamodern.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistPlay
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mediamodern.ui.theme.ModernPrimary
import com.example.mediamodern.viewmodel.MediaPlayerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistDetailScreen(
    viewModel: MediaPlayerViewModel,
    playlistId: Long,
    onNavigateBack: () -> Unit,
    onOpenFullPlayer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val playlist = playlists.find { it.id == playlistId } ?: return
    val tracks by viewModel.getPlaylistTracks(playlistId).collectAsStateWithLifecycle(initialValue = emptyList())
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Scaffold(
            topBar = {
                LargeTopAppBar(
                    title = {
                        Column {
                            Text(
                                playlist.name,
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = (-1).sp
                                )
                            )
                            Text(
                                "${tracks.size} morceaux",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, null)
                        }
                    },
                    colors = TopAppBarDefaults.largeTopAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.9f)
                    ),
                    scrollBehavior = scrollBehavior
                )
            },
            floatingActionButton = {
                if (tracks.isNotEmpty()) {
                    ExtendedFloatingActionButton(
                        onClick = {
                            viewModel.onTrackSelected(tracks.first())
                            onOpenFullPlayer()
                        },
                        containerColor = ModernPrimary,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.shadow(12.dp, RoundedCornerShape(20.dp), spotColor = ModernPrimary)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, null)
                        Spacer(Modifier.width(8.dp))
                        Text("TOUT LIRE")
                    }
                }
            },
            containerColor = Color.Transparent
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Playlist Header Card (Visual)
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .shadow(16.dp, RoundedCornerShape(24.dp)),
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        if (playlist.isFavorites) listOf(Color(0xFFFF5252), Color(0xFFFF1744).copy(alpha = 0.6f))
                                        else listOf(ModernPrimary, ModernPrimary.copy(alpha = 0.6f))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (playlist.isFavorites) Icons.Rounded.Favorite else Icons.Rounded.PlaylistPlay,
                                null,
                                modifier = Modifier.size(80.dp),
                                tint = Color.White.copy(alpha = 0.2f)
                            )
                            Text(
                                playlist.name,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            )
                        }
                    }
                }

                itemsIndexed(tracks) { index, track ->
                    TrackItemModern(
                        track = track,
                        index = index,
                        isPlaying = playerState.currentTrack?.audioUri == track.audioUri,
                        onClick = {
                            viewModel.onTrackSelected(track)
                            onOpenFullPlayer()
                        },
                        onMoreClick = { /* Remove from playlist? */ }
                    )
                }
                item { Spacer(Modifier.height(100.dp)) }
            }
        }
    }
}