package com.example.mediamodern.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.mediamodern.MainActivity
import com.example.mediamodern.R
import org.koin.android.ext.android.inject

class PlaybackService : Service() {

    private val audioPlayer: AudioPlayer by inject()

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            AudioPlayerWidget.ACTION_PLAY_PAUSE -> {
                if (audioPlayer.playerState.value.isPlaying) audioPlayer.pause()
                else audioPlayer.resume()
            }
            AudioPlayerWidget.ACTION_NEXT -> audioPlayer.next()
            AudioPlayerWidget.ACTION_PREV -> audioPlayer.previous()
        }

        updateWidget()
        
        val notification = buildNotification()
        startForeground(NOTIFICATION_ID, notification)
        return START_STICKY
    }

    private fun updateWidget() {
        val state = audioPlayer.playerState.value
        AudioPlayerWidget.updateAllWidgets(
            this,
            state.currentTrack?.title,
            state.currentTrack?.artist,
            state.isPlaying
        )
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Lecture audio",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Audio Player")
            .setContentText("Lecture en cours")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    companion object {
        const val CHANNEL_ID = "playback_channel"
        const val NOTIFICATION_ID = 1
    }
}
