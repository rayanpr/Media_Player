package com.example.mediamodern

import android.app.Application
import com.example.mediamodern.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class AudioPlayerApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@AudioPlayerApplication)
            modules(appModule)
        }
    }
}
