package com.musicplayer.premium.core.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween

object PulseMotion {
    object Durations {
        const val Fast = 150
        const val Medium = 300
        const val Slow = 500
        const val ExtraSlow = 800
    }
    
    object Easing {
        val Emphasized = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
        val Standard = FastOutSlowInEasing
        val Decelerate = LinearOutSlowInEasing
    }

    object Springs {
        val Bouncy = spring<Float>(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
        val Damped = spring<Float>(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium)
        val Stiff = spring<Float>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessHigh)
    }
    
    object Specs {
        val Fade = tween<Float>(durationMillis = Durations.Medium, easing = Easing.Standard)
        val Scale = tween<Float>(durationMillis = Durations.Fast, easing = Easing.Emphasized)
        val Slide = tween<Int>(durationMillis = Durations.Medium, easing = Easing.Emphasized)
    }
}
