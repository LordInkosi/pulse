package com.musicplayer.premium.core.ui.theme

import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext

// Pulse Static Colors (Legacy fallbacks for screens)
val Background = Color(0xFF090909)
val CardBackground = Color(0xFF171717)
val SurfaceCharcoal = Color(0xFF222222)
val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFFB0B0B0)
val TextMuted = Color(0xFF757575)

val Gold = Color(0xFFC5A059)
val GoldLight = Color(0xFFE5C158)
val GoldMuted = Gold.copy(alpha = 0.3f)
val PrimaryAccent = Color(0xFFC5A059)
val GradientStart = Color(0xFFD4AF37)
val SecondaryAccent = Color(0xFF581825)
val Wine = Color(0xFF2B0A11)
val WineLight = Color(0xFF581825)
val TransparentBlack = Color(0x66000000)

val GoldGradient = Brush.horizontalGradient(listOf(GradientStart, Gold, Color(0xFFE5C158)))
val PrimaryGradient = GoldGradient

object MusicPlayerColors {
    val Primary = Color(0xFF6750A4)
    val OnPrimary = Color(0xFFFFFFFF)
    val PrimaryContainer = Color(0xFFEADDFF)
    val OnPrimaryContainer = Color(0xFF21005D)
    val Secondary = Color(0xFF625B71)
    val OnSecondary = Color(0xFFFFFFFF)
    val SecondaryContainer = Color(0xFFE8DEF8)
    val OnSecondaryContainer = Color(0xFF1D192B)
    val Tertiary = Color(0xFF7D5260)
    val OnTertiary = Color(0xFFFFFFFF)
    val TertiaryContainer = Color(0xFFFFD8E4)
    val OnTertiaryContainer = Color(0xFF31111D)
    val Error = Color(0xFFB3261E)
    val OnError = Color(0xFFFFFFFF)
    val ErrorContainer = Color(0xFFF9DEDC)
    val OnErrorContainer = Color(0xFF410E0B)
    val Background = Color(0xFFFFFBFE)
    val OnBackground = Color(0xFF1C1B1F)
    val Surface = Color(0xFFFFFBFE)
    val OnSurface = Color(0xFF1C1B1F)
    val SurfaceVariant = Color(0xFFE7E0EC)
    val OnSurfaceVariant = Color(0xFF49454F)
    val Outline = Color(0xFF79747E)
    val OutlineVariant = Color(0xFFCAC4D0)
    val InverseSurface = Color(0xFF313033)
    val InverseOnSurface = Color(0xFFF4EFF4)
    val InversePrimary = Color(0xFFD0BCFF)
}

val DynamicColorScheme
    @Composable get() = dynamicLightColorScheme(LocalContext.current)

val DynamicDarkColorScheme
    @Composable get() = dynamicDarkColorScheme(LocalContext.current)
