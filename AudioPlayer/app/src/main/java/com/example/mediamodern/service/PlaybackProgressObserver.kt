package com.example.mediamodern.service

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class PlaybackProgressObserver(
    private val scope: CoroutineScope,
    private val intervalMs: Long = 250L
) {
    private var job: Job? = null

    fun start(
        getIsPlaying: () -> Boolean,
        getPosition: () -> Long,
        getDuration: () -> Long,
        onUpdate: (position: Long, duration: Long) -> Unit
    ) {
        stop()
        job = scope.launch {
            while (isActive) {
                if (getIsPlaying()) {
                    onUpdate(getPosition(), getDuration())
                }
                delay(intervalMs)
            }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
    }
}
