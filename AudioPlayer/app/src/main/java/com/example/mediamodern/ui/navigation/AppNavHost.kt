package com.example.mediamodern.ui.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility

import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mediamodern.data.manager.SettingsDataStore
import com.example.mediamodern.data.repository.FolderRepository
import com.example.mediamodern.ui.components.MiniPlayer
import com.example.mediamodern.ui.screens.EqualizerScreen
import com.example.mediamodern.ui.screens.FolderBrowserScreen
import com.example.mediamodern.ui.screens.FullPlayerScreen
import com.example.mediamodern.ui.screens.HomeScreen
import com.example.mediamodern.ui.screens.PlaylistDetailScreen
import com.example.mediamodern.ui.screens.PlaylistsScreen
import com.example.mediamodern.ui.screens.SettingsScreen
import com.example.mediamodern.ui.screens.VideoListScreen
import com.example.mediamodern.ui.screens.VideoPlayerScreen
import com.example.mediamodern.viewmodel.MediaPlayerViewModel
import com.example.mediamodern.viewmodel.VideoViewModel
import kotlinx.coroutines.launch

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    data object Home : Screen("home", "Home", Icons.Rounded.Home)
    data object Playlists : Screen("playlists", "Playlists", Icons.AutoMirrored.Filled.PlaylistPlay)
    data object Video : Screen("video", "Video", Icons.Rounded.VideoLibrary)
    data object Folders : Screen("folders", "Dossiers", Icons.Rounded.Folder)
    data object Settings : Screen("settings", "Settings", Icons.Rounded.Settings)
}

object Routes {
    const val PLAYLIST_DETAIL = "playlist/{playlistId}"
    fun playlistDetail(playlistId: Long) = "playlist/$playlistId"
    const val FULL_PLAYER = "full_player"
    const val VIDEO_PLAYER = "video_player"
    const val EQUALIZER = "equalizer"
}

val bottomNavItems = listOf(Screen.Home, Screen.Playlists, Screen.Video, Screen.Folders, Screen.Settings)

@Composable
fun AppNavHost(
    viewModel: MediaPlayerViewModel,
    videoViewModel: VideoViewModel,
    settingsDataStore: SettingsDataStore,
    folderRepository: FolderRepository,
    onThemeChange: (Boolean) -> Unit,
    currentThemeStyle: String = "Elegant",
    onThemeStyleChange: (String) -> Unit = {},
    modifier: Modifier = Modifier,
    isInPipMode: Boolean = false
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val scope = rememberCoroutineScope()

    var showVideoPlayer by remember { mutableStateOf(false) }

    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val showFullPlayer by viewModel.showFullPlayer.collectAsStateWithLifecycle()
    val videoPlayerState by videoViewModel.playerState.collectAsStateWithLifecycle()
    val settings by settingsDataStore.settings.collectAsStateWithLifecycle(initialValue = com.example.mediamodern.data.manager.AppSettings())

    LaunchedEffect(videoPlayerState.currentVideo) {
        showVideoPlayer = videoPlayerState.currentVideo != null
    }

    var miniPlayerDismissed by remember { mutableStateOf(false) }

    LaunchedEffect(playerState.currentTrack?.id) {
        miniPlayerDismissed = false
    }

    val showBottomBar = currentRoute in listOf(Screen.Home.route, Screen.Playlists.route, Screen.Video.route, Screen.Folders.route, Screen.Settings.route) && !showFullPlayer && !showVideoPlayer && !isInPipMode

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            bottomBar = {
                if (showBottomBar) {
                    Column {
                        AnimatedVisibility(
                            visible = playerState.currentTrack != null && !miniPlayerDismissed,
                            enter = slideInVertically { it } + fadeIn(),
                            exit = slideOutVertically { it } + fadeOut()
                        ) {
                            MiniPlayer(
                                playerState = playerState,
                                onPlayPause = { viewModel.onPlayPause() },
                                onNext = { viewModel.onNext() },
                                onClick = { viewModel.openFullPlayer() },
                                onDismiss = { miniPlayerDismissed = true }
                            )
                        }
                        ModernNavigationBar(
                            items = bottomNavItems,
                            currentRoute = currentRoute,
                            onItemClick = { screen ->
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
        ) { paddingValues ->
            Box(modifier = Modifier.padding(if (isInPipMode) PaddingValues(0.dp) else paddingValues)) {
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
                    composable(Screen.Folders.route) {
                        FolderBrowserScreen(
                            viewModel = viewModel,
                            onOpenFullPlayer = { viewModel.openFullPlayer() }
                        )
                    }
                    composable(Screen.Settings.route) {
                        SettingsScreen(
                            isDarkMode = settings.isDarkMode,
                            onDarkModeChange = { enabled ->
                                scope.launch {
                                    settingsDataStore.setDarkMode(enabled)
                                    onThemeChange(enabled)
                                }
                            },
                            currentVolume = settings.volume,
                            onVolumeChange = { volume ->
                                scope.launch {
                                    settingsDataStore.setVolume(volume)
                                    viewModel.setVolume(volume)
                                }
                            },
                            autoPlayNext = settings.autoPlayNext,
                            onAutoPlayNextChange = { scope.launch { settingsDataStore.setAutoPlayNext(it) } },
                            shuffleEnabled = settings.shuffleEnabled,
                            onShuffleChange = { enabled ->
                                scope.launch {
                                    settingsDataStore.setShuffleEnabled(enabled)
                                    viewModel.setShuffleEnabled(enabled)
                                }
                            },
                            repeatMode = settings.repeatMode,
                            onRepeatModeChange = { mode ->
                                scope.launch {
                                    settingsDataStore.setRepeatMode(mode)
                                    viewModel.setRepeatMode(mode)
                                }
                            },
                            showAlbumArt = settings.showAlbumArt,
                            onShowAlbumArtChange = { scope.launch { settingsDataStore.setShowAlbumArt(it) } },
                            sleepTimerMinutes = settings.sleepTimerMinutes,
                            onSleepTimerChange = { minutes ->
                                scope.launch {
                                    settingsDataStore.setSleepTimer(minutes)
                                    if (minutes > 0) viewModel.setSleepTimer(minutes)
                                    else viewModel.cancelSleepTimer()
                                }
                            },
                            onEqualizerClick = { navController.navigate(Routes.EQUALIZER) },
                            currentThemeStyle = currentThemeStyle,
                            onThemeStyleChange = { style ->
                                scope.launch {
                                    settingsDataStore.setThemeStyle(style)
                                    onThemeStyleChange(style)
                                }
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
                    composable(Routes.EQUALIZER) {
                        EqualizerScreen(
                            viewModel = viewModel,
                            settingsDataStore = settingsDataStore,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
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
                        onNavigateBack = { viewModel.closeFullPlayer() },
                        onEqualizerClick = { navController.navigate(Routes.EQUALIZER) }
                    )
                }
                showVideoPlayer -> {
                    VideoPlayerScreen(
                        viewModel = videoViewModel,
                        settingsDataStore = settingsDataStore,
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

@Composable
fun ModernNavigationBar(
    items: List<Screen>,
    currentRoute: String?,
    onItemClick: (Screen) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 24.dp), // Augmentation des marges
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 40.dp, // Ombre plus prononcée
                    shape = RoundedCornerShape(32.dp),
                    ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                    spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.3f),
                            Color.Transparent
                        )
                    ),
                    shape = RoundedCornerShape(32.dp)
                ),
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            tonalElevation = 12.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp, horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { screen ->
                    val selected = currentRoute == screen.route
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected) 1.25f else 1f,
                        animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f),
                        label = "scale"
                    )

                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(CircleShape)
                            .background(
                                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                                else Color.Transparent
                            )
                            .clickable { onItemClick(screen) }
                            .padding(horizontal = 18.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = screen.icon,
                                contentDescription = screen.title,
                                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier
                                    .size(24.dp)
                                    .scale(iconScale)
                            )

                            AnimatedVisibility(
                                visible = selected,
                                enter = expandHorizontally(expandFrom = Alignment.Start) + fadeIn(),
                                exit = shrinkHorizontally(shrinkTowards = Alignment.Start) + fadeOut()
                            ) {
                                Text(
                                    text = screen.title,
                                    modifier = Modifier.padding(start = 10.dp),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
