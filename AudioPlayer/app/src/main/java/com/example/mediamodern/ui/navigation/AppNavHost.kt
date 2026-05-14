package com.example.mediamodern.ui.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mediamodern.data.manager.RepeatMode
import com.example.mediamodern.data.manager.SettingsManager
import com.example.mediamodern.ui.components.MiniPlayer
import com.example.mediamodern.ui.screens.FullPlayerScreen
import com.example.mediamodern.ui.screens.HomeScreen
import com.example.mediamodern.ui.screens.PlaylistDetailScreen
import com.example.mediamodern.ui.screens.PlaylistsScreen
import com.example.mediamodern.ui.screens.SettingsScreen
import com.example.mediamodern.ui.screens.VideoListScreen
import com.example.mediamodern.ui.screens.VideoPlayerScreen
import com.example.mediamodern.viewmodel.MediaPlayerViewModel
import com.example.mediamodern.viewmodel.VideoViewModel

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    data object Home : Screen("home", "Home", Icons.Filled.Home)
    data object Playlists : Screen("playlists", "Playlists", Icons.AutoMirrored.Filled.PlaylistPlay)
    data object Video : Screen("video", "Video", Icons.Filled.VideoLibrary)
    data object Settings : Screen("settings", "Settings", Icons.Filled.Settings)
}

object Routes {
    const val PLAYLIST_DETAIL = "playlist/{playlistId}"
    fun playlistDetail(playlistId: Long) = "playlist/$playlistId"
    const val FULL_PLAYER = "full_player"
    const val VIDEO_PLAYER = "video_player"
}

val bottomNavItems = listOf(Screen.Home, Screen.Playlists, Screen.Video, Screen.Settings)

@Composable
fun AppNavHost(
    viewModel: MediaPlayerViewModel,
    videoViewModel: VideoViewModel,
    settingsManager: SettingsManager,
    onThemeChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    var showVideoPlayer by remember { mutableStateOf(false) }

    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val showFullPlayer by viewModel.showFullPlayer.collectAsStateWithLifecycle()
    val videoPlayerState by videoViewModel.playerState.collectAsStateWithLifecycle()

    LaunchedEffect(videoPlayerState.currentVideo) {
        showVideoPlayer = videoPlayerState.currentVideo != null
    }

    val settings = settingsManager.getSettings()

    val showBottomBar = currentRoute in listOf(Screen.Home.route, Screen.Playlists.route, Screen.Video.route, Screen.Settings.route) && !showFullPlayer && !showVideoPlayer
    val bottomPadding = if (showBottomBar && playerState.currentTrack != null) 140.dp else if (showBottomBar) 80.dp else 0.dp

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar {
                        bottomNavItems.forEach { screen ->
                            NavigationBarItem(
                                icon = { Icon(screen.icon, contentDescription = screen.title) },
                                label = { Text(screen.title) },
                                selected = currentRoute == screen.route,
                                onClick = {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }
                    }
                }
            }
        ) { paddingValues ->
            Box(modifier = Modifier.padding(paddingValues)) {
                NavHost(
                    navController = navController,
                    startDestination = Screen.Home.route,
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable(Screen.Home.route) {
                        HomeScreen(
                            viewModel = viewModel,
                            onOpenFullPlayer = { viewModel.openFullPlayer() }
                        )
                    }
                    composable(Screen.Playlists.route) {
                        PlaylistsScreen(
                            viewModel = viewModel,
                            onPlaylistClick = { playlistId ->
                                navController.navigate(Routes.playlistDetail(playlistId))
                            }
                        )
                    }
                    composable(Screen.Video.route) {
                        VideoListScreen(
                            viewModel = videoViewModel,
                            onVideoClick = { video ->
                                videoViewModel.playVideo(video)
                            }
                        )
                    }
                    composable(Screen.Settings.route) {
                        SettingsScreen(
                            isDarkMode = settings.isDarkMode,
                            onDarkModeChange = { enabled ->
                                settingsManager.setDarkMode(enabled)
                                onThemeChange(enabled)
                            },
                            currentVolume = settings.volume,
                            onVolumeChange = { volume ->
                                settingsManager.setVolume(volume)
                                viewModel.setVolume(volume)
                            },
                            autoPlayNext = settings.autoPlayNext,
                            onAutoPlayNextChange = { settingsManager.setAutoPlayNext(it) },
                            shuffleEnabled = settings.shuffleEnabled,
                            onShuffleChange = { enabled ->
                                settingsManager.setShuffleEnabled(enabled)
                                viewModel.setShuffleEnabled(enabled)
                            },
                            repeatMode = settings.repeatMode,
                            onRepeatModeChange = { mode ->
                                settingsManager.setRepeatMode(mode)
                                viewModel.setRepeatMode(mode)
                            },
                            showAlbumArt = settings.showAlbumArt,
                            onShowAlbumArtChange = { settingsManager.setShowAlbumArt(it) },
                            sleepTimerMinutes = settings.sleepTimerMinutes,
                            onSleepTimerChange = { minutes ->
                                settingsManager.setSleepTimer(minutes)
                                if (minutes > 0) viewModel.setSleepTimer(minutes)
                                else viewModel.cancelSleepTimer()
                            }
                        )
                    }
                    composable(
                        route = Routes.PLAYLIST_DETAIL,
                        arguments = listOf(navArgument("playlistId") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val playlistId = backStackEntry.arguments?.getLong("playlistId") ?: 0L
                        PlaylistDetailScreen(
                            viewModel = viewModel,
                            playlistId = playlistId,
                            onNavigateBack = { navController.popBackStack() },
                            onOpenFullPlayer = { viewModel.openFullPlayer() }
                        )
                    }
                }

                if (showBottomBar && playerState.currentTrack != null) {
                    MiniPlayer(
                        playerState = playerState,
                        onPlayPause = { viewModel.onPlayPause() },
                        onNext = { viewModel.onNext() },
                        onClick = { viewModel.openFullPlayer() },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }

        AnimatedContent(
            targetState = showFullPlayer || showVideoPlayer,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "playerTransition"
        ) { showPlayer ->
            when {
                showFullPlayer -> {
                    FullPlayerScreen(
                        viewModel = viewModel,
                        onNavigateBack = { viewModel.closeFullPlayer() }
                    )
                }
                showVideoPlayer -> {
                    VideoPlayerScreen(
                        viewModel = videoViewModel,
                        onNavigateBack = {
                            videoViewModel.stop()
                            showVideoPlayer = false
                        }
                    )
                }
            }
        }
    }
}
