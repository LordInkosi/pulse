package com.musicplayer.premium.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

enum class PlayerStyleOption { TRADITIONAL_BAR, CIRCULAR_BAR, MINIMAL }
enum class CoverStyleOption { ROUNDED, SQUARE, SHADOWED, GLASS }
enum class ButtonStyleOption { MATERIAL, NEON, MINIMAL }

@Stable
data class ComponentStyles(
    val playerStyle: PlayerStyleOption = PlayerStyleOption.TRADITIONAL_BAR,
    val coverStyle: CoverStyleOption = CoverStyleOption.ROUNDED,
    val buttonStyle: ButtonStyleOption = ButtonStyleOption.MATERIAL
)

val LocalComponentStyles = staticCompositionLocalOf { ComponentStyles() }

@Stable
data class PulseColors(
    val background: Color,
    val cardBackground: Color,
    val surfaceCharcoal: Color,
    val primaryAccent: Color,
    val primaryAccentLight: Color,
    val primaryAccentMuted: Color,
    val primaryGradient: Brush,
    val secondaryAccent: Color,
    val secondaryGradient: Brush,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val isDark: Boolean
)

val LocalPulseColors = staticCompositionLocalOf {
    createPulseColors("#C5A059", "DARK")
}

object PulseTheme {
    val colors: PulseColors
        @Composable
        get() = LocalPulseColors.current

    val componentStyles: ComponentStyles
        @Composable
        get() = LocalComponentStyles.current
}

fun parseColorHex(hex: String, fallback: Color): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        fallback
    }
}

fun createPulseColors(accentHex: String, modeStr: String): PulseColors {
    val isLight = modeStr.equals("LIGHT_MODE", ignoreCase = true) || modeStr.equals("LIGHT", ignoreCase = true)
    val isAmoled = modeStr.equals("AMOLED", ignoreCase = true)
    val isMidnight = modeStr.equals("MIDNIGHT", ignoreCase = true)

    val primaryAccent = parseColorHex(accentHex, Color(0xFFC5A059))

    val primaryLight = when (accentHex.uppercase()) {
        "#7A2234" -> Color(0xFFA52A4A)
        "#1565C0" -> Color(0xFF42A5F5)
        "#2E7D32" -> Color(0xFF66BB6A)
        "#8E24AA" -> Color(0xFFBA68C8)
        "#FF5722" -> Color(0xFFFF8A65)
        "#D32F2F" -> Color(0xFFE57373)
        "#00BFA5" -> Color(0xFF64FFDA)
        else -> Color(0xFFE5C158)
    }

    val primaryGradient = when (accentHex.uppercase()) {
        "#7A2234" -> Brush.horizontalGradient(listOf(Color(0xFFA52A4A), Color(0xFF7A2234), Color(0xFF581825)))
        "#1565C0" -> Brush.horizontalGradient(listOf(Color(0xFF1E88E5), Color(0xFF1565C0), Color(0xFF0D47A1)))
        "#2E7D32" -> Brush.horizontalGradient(listOf(Color(0xFF43A047), Color(0xFF2E7D32), Color(0xFF1B5E20)))
        "#8E24AA" -> Brush.horizontalGradient(listOf(Color(0xFFAB47BC), Color(0xFF8E24AA), Color(0xFF4A148C)))
        "#FF5722" -> Brush.horizontalGradient(listOf(Color(0xFFFF7043), Color(0xFFFF5722), Color(0xFFBF360C)))
        "#D32F2F" -> Brush.horizontalGradient(listOf(Color(0xFFEF5350), Color(0xFFD32F2F), Color(0xFFB71C1C)))
        "#00BFA5" -> Brush.horizontalGradient(listOf(Color(0xFF26A69A), Color(0xFF00BFA5), Color(0xFF004D40)))
        else -> Brush.horizontalGradient(listOf(Color(0xFFD4AF37), Color(0xFFC5A059), Color(0xFFE5C158)))
    }

    val primaryMuted = primaryAccent.copy(alpha = 0.30f)
    val secondaryAccent = Color(0xFF581825)
    val secondaryGradient = Brush.verticalGradient(listOf(secondaryAccent, Color(0xFF2B0A11)))

    return when {
        isLight -> {
            PulseColors(
                background = Color(0xFFF4F4F6),
                cardBackground = Color(0xFFFFFFFF),
                surfaceCharcoal = Color(0xFFE5E5EA),
                primaryAccent = primaryAccent,
                primaryAccentLight = primaryLight,
                primaryAccentMuted = primaryMuted,
                primaryGradient = primaryGradient,
                secondaryAccent = secondaryAccent,
                secondaryGradient = secondaryGradient,
                textPrimary = Color(0xFF1C1C1E),
                textSecondary = Color(0xFF636366),
                textMuted = Color(0xFF8E8E93),
                isDark = false
            )
        }
        isAmoled -> {
            // Pure Pitch Black OLED with high-contrast subtle borders
            PulseColors(
                background = Color(0xFF000000),
                cardBackground = Color(0xFF0A0A0A),
                surfaceCharcoal = Color(0xFF141414),
                primaryAccent = primaryAccent,
                primaryAccentLight = primaryLight,
                primaryAccentMuted = primaryMuted,
                primaryGradient = primaryGradient,
                secondaryAccent = secondaryAccent,
                secondaryGradient = secondaryGradient,
                textPrimary = Color(0xFFFFFFFF),
                textSecondary = Color(0xFFB5B5B5),
                textMuted = Color(0xFF757575),
                isDark = true
            )
        }
        isMidnight -> {
            // Midnight Navy Black
            PulseColors(
                background = Color(0xFF090D16),
                cardBackground = Color(0xFF111726),
                surfaceCharcoal = Color(0xFF1A2238),
                primaryAccent = primaryAccent,
                primaryAccentLight = primaryLight,
                primaryAccentMuted = primaryMuted,
                primaryGradient = primaryGradient,
                secondaryAccent = secondaryAccent,
                secondaryGradient = secondaryGradient,
                textPrimary = Color(0xFFFFFFFF),
                textSecondary = Color(0xFFA5B4FC),
                textMuted = Color(0xFF64748B),
                isDark = true
            )
        }
        else -> {
            // Deep Black OLED (Default)
            PulseColors(
                background = Color(0xFF090909),
                cardBackground = Color(0xFF171717),
                surfaceCharcoal = Color(0xFF222222),
                primaryAccent = primaryAccent,
                primaryAccentLight = primaryLight,
                primaryAccentMuted = primaryMuted,
                primaryGradient = primaryGradient,
                secondaryAccent = secondaryAccent,
                secondaryGradient = secondaryGradient,
                textPrimary = Color(0xFFFFFFFF),
                textSecondary = Color(0xFFB0B0B0),
                textMuted = Color(0xFF757575),
                isDark = true
            )
        }
    }
}

@Composable
fun AppTheme(
    accentColorHex: String = "#C5A059",
    themeModeStr: String = "DARK",
    playerStyleOption: PlayerStyleOption = PlayerStyleOption.TRADITIONAL_BAR,
    coverStyleOption: CoverStyleOption = CoverStyleOption.ROUNDED,
    buttonStyleOption: ButtonStyleOption = ButtonStyleOption.MATERIAL,
    content: @Composable () -> Unit
) {
    val pulseColors = remember(accentColorHex, themeModeStr) {
        createPulseColors(accentColorHex, themeModeStr)
    }

    val componentStyles = remember(playerStyleOption, coverStyleOption, buttonStyleOption) {
        ComponentStyles(
            playerStyle = playerStyleOption,
            coverStyle = coverStyleOption,
            buttonStyle = buttonStyleOption
        )
    }

    val materialColorScheme = if (pulseColors.isDark) {
        darkColorScheme(
            background = pulseColors.background,
            surface = pulseColors.cardBackground,
            surfaceVariant = pulseColors.surfaceCharcoal,
            primary = pulseColors.primaryAccent,
            secondary = pulseColors.secondaryAccent,
            onBackground = pulseColors.textPrimary,
            onSurface = pulseColors.textPrimary
        )
    } else {
        lightColorScheme(
            background = pulseColors.background,
            surface = pulseColors.cardBackground,
            surfaceVariant = pulseColors.surfaceCharcoal,
            primary = pulseColors.primaryAccent,
            secondary = pulseColors.secondaryAccent,
            onBackground = pulseColors.textPrimary,
            onSurface = pulseColors.textPrimary
        )
    }

    CompositionLocalProvider(
        LocalPulseColors provides pulseColors,
        LocalComponentStyles provides componentStyles
    ) {
        MaterialTheme(
            colorScheme = materialColorScheme,
            typography = MusicPlayerTypography,
            content = content
        )
    }
}
