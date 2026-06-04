package com.example.mediamodern.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween

object AnimDuration {
    const val Fast = 200
    const val Normal = 400
    const val Slow = 600
    const val Shimmer = 1200
    const val WavePhase = 4000
    const val MeshPhase = 12000
    const val Pulse = 2000
    const val DiscRotation = 8000
    const val StaggerDelay = 40
}

object AnimSpring {
    val Press = spring<Float>(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow)
    val Bouncy = spring<Float>(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium)
    val Smooth = spring<Float>(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow)
    val Stiff = spring<Float>(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium)
}

object AnimTween {
    val Enter = tween<Float>(AnimDuration.Normal)
    val Exit = tween<Float>(AnimDuration.Fast)
    val Slow_ = tween<Float>(AnimDuration.Slow)
}
