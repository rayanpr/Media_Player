package com.example.mediamodern.di

import com.example.mediamodern.data.manager.PlaybackHistoryDataStore
import com.example.mediamodern.data.manager.PlaylistDataStore
import com.example.mediamodern.data.manager.SettingsDataStore
import com.example.mediamodern.data.repository.FolderRepository
import com.example.mediamodern.data.repository.MediaRepository
import com.example.mediamodern.data.repository.PlaylistRepository
import com.example.mediamodern.data.repository.VideoRepository
import com.example.mediamodern.service.AudioPlayer
import com.example.mediamodern.service.ExoPlayerImpl
import com.example.mediamodern.service.ExoVideoPlayer
import com.example.mediamodern.service.VideoPlayer
import com.example.mediamodern.viewmodel.MediaPlayerViewModel
import com.example.mediamodern.viewmodel.VideoViewModel
import org.koin.android.ext.koin.androidApplication
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {

    singleOf(::SettingsDataStore)
    singleOf(::PlaylistDataStore)
    singleOf(::PlaybackHistoryDataStore)

    singleOf(::MediaRepository)
    singleOf(::VideoRepository)
    singleOf(::FolderRepository)

    single { PlaylistRepository(get(), get()) }

    single<AudioPlayer> { ExoPlayerImpl(get()) }

    single<VideoPlayer> { ExoVideoPlayer(get()) }

    viewModel {
        MediaPlayerViewModel(
            application = androidApplication(),
            repository = get(),
            playlistRepository = get(),
            audioPlayer = get(),
            settingsDataStore = get(),
            folderRepository = get(),
            playbackHistoryDataStore = get()
        )
    }

    viewModel {
        VideoViewModel(
            application = androidApplication(),
            repository = get(),
            videoPlayer = get()
        )
    }
}
