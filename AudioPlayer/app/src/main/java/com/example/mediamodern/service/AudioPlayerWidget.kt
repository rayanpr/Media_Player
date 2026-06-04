package com.example.mediamodern.service

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.mediamodern.R

class AudioPlayerWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        // Handle widget specific updates if needed
    }

    companion object {
        fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_audio_player)

            // Intent for Prev
            val prevIntent = Intent(context, PlaybackService::class.java).apply { action = ACTION_PREV }
            views.setOnClickPendingIntent(R.id.widget_prev, PendingIntent.getService(context, 1, prevIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))

            // Intent for Play/Pause
            val playPauseIntent = Intent(context, PlaybackService::class.java).apply { action = ACTION_PLAY_PAUSE }
            views.setOnClickPendingIntent(R.id.widget_play_pause, PendingIntent.getService(context, 2, playPauseIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))

            // Intent for Next
            val nextIntent = Intent(context, PlaybackService::class.java).apply { action = ACTION_NEXT }
            views.setOnClickPendingIntent(R.id.widget_next, PendingIntent.getService(context, 3, nextIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        fun updateAllWidgets(context: Context, title: String?, artist: String?, isPlaying: Boolean) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val componentName = ComponentName(context, AudioPlayerWidget::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
            
            val views = RemoteViews(context.packageName, R.layout.widget_audio_player)
            views.setTextViewText(R.id.widget_title, title ?: "Audio Player")
            views.setTextViewText(R.id.widget_artist, artist ?: "Lecture en cours")
            views.setImageViewResource(R.id.widget_play_pause, if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play)
            
            for (appWidgetId in appWidgetIds) {
                appWidgetManager.updateAppWidget(appWidgetId, views)
            }
        }

        const val ACTION_PLAY_PAUSE = "com.example.mediamodern.ACTION_PLAY_PAUSE"
        const val ACTION_NEXT = "com.example.mediamodern.ACTION_NEXT"
        const val ACTION_PREV = "com.example.mediamodern.ACTION_PREV"
    }
}
