package com.musicplayer.premium.core.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

object PulseShapes {
    val Sharp = RoundedCornerShape(0.dp)
    val Rounded = RoundedCornerShape(8.dp)
    val LargeRounded = RoundedCornerShape(16.dp)
    val ExtraLargeRounded = RoundedCornerShape(24.dp)
    val Pill = RoundedCornerShape(50)
    val Circle = CircleShape
    val Squircle = RoundedCornerShape(32.dp) // Representação temporária para Squircle native
    val CardPremium = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 8.dp, bottomEnd = 8.dp)
}
