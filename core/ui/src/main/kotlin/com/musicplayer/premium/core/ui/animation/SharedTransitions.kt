package com.musicplayer.premium.core.ui.animation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut

object MusicAnimations {
    val FadeIn = fadeIn(animationSpec = tween(durationMillis = 300))
    val FadeOut = fadeOut(animationSpec = tween(durationMillis = 300))
    val ScaleIn = scaleIn(animationSpec = tween(durationMillis = 300))
    val ScaleOut = scaleOut(animationSpec = tween(durationMillis = 300))
    val SpringDuration = 400
    val SharedElementDuration = 350
}
