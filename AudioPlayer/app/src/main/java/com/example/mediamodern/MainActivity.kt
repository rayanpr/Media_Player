package com.example.mediamodern

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mediamodern.data.manager.SettingsManager
import com.example.mediamodern.ui.navigation.AppNavHost
import com.example.mediamodern.ui.screens.PermissionScreen
import com.example.mediamodern.ui.theme.AudioPlayerTheme
import com.example.mediamodern.viewmodel.MediaPlayerViewModel
import com.example.mediamodern.viewmodel.VideoViewModel

class MainActivity : ComponentActivity() {

    private var permissionDeniedPermanently by mutableStateOf(false)
    private var audioGranted by mutableStateOf(false)
    private var videoGranted by mutableStateOf(false)
    private lateinit var settingsManager: SettingsManager
    private var isDarkMode by mutableStateOf(false)

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val audioPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        
        audioGranted = permissions[audioPermission] == true
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            videoGranted = permissions[Manifest.permission.READ_MEDIA_VIDEO] == true
        } else {
            videoGranted = true
        }

        if (!audioGranted) {
            val shouldShowRationale = shouldShowRequestPermissionRationale(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) Manifest.permission.READ_MEDIA_AUDIO 
                else Manifest.permission.READ_EXTERNAL_STORAGE
            )
            if (!shouldShowRationale) {
                permissionDeniedPermanently = true
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        settingsManager = SettingsManager(this)
        isDarkMode = settingsManager.getSettings().isDarkMode

        setContent {
            MainScreen(
                onRequestPermission = { requestPermissions() },
                onOpenSettings = { openAppSettings() }
            )
        }
    }

    private fun requestPermissions() {
        val permissions = mutableListOf<String>().apply {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.READ_MEDIA_AUDIO)
                add(Manifest.permission.READ_MEDIA_VIDEO)
            } else {
                add(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
        }.toTypedArray()
        permissionLauncher.launch(permissions)
    }

    private fun openAppSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
        }
        startActivity(intent)
    }

    @Composable
    private fun MainScreen(
        onRequestPermission: () -> Unit,
        onOpenSettings: () -> Unit
    ) {
        var isFirstLaunch by remember { mutableStateOf(true) }
        
        val audioPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        LaunchedEffect(Unit) {
            if (isFirstLaunch) {
                audioGranted = ContextCompat.checkSelfPermission(this@MainActivity, audioPermission) == PackageManager.PERMISSION_GRANTED
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    videoGranted = ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.READ_MEDIA_VIDEO) == PackageManager.PERMISSION_GRANTED
                } else {
                    videoGranted = true
                }
                isFirstLaunch = false
            }
        }

        val hasPermissions = audioGranted && videoGranted

        val viewModel: MediaPlayerViewModel = viewModel(
            factory = MediaPlayerViewModel.factory(application)
        )
        val videoViewModel: VideoViewModel = viewModel(
            factory = VideoViewModel.factory(application)
        )

        LaunchedEffect(hasPermissions) {
            viewModel.setPermissionGranted(hasPermissions)
            videoViewModel.setPermissionGranted(hasPermissions)
        }

        LaunchedEffect(Unit) {
            val settings = settingsManager.getSettings()
            viewModel.setVolume(settings.volume)
        }

        AudioPlayerTheme(darkTheme = isDarkMode) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                if (!isFirstLaunch && hasPermissions) {
                    AppNavHost(
                        viewModel = viewModel,
                        videoViewModel = videoViewModel,
                        settingsManager = settingsManager,
                        onThemeChange = { isDarkMode = it }
                    )
                } else if (!isFirstLaunch) {
                    PermissionScreen(
                        onRequestPermission = onRequestPermission,
                        onOpenSettings = onOpenSettings,
                        showSettingsButton = false
                    )
                }
            }
        }
    }
}