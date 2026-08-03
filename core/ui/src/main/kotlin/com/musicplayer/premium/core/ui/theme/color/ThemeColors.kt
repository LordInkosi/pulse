package com.musicplayer.premium.core.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Sistema de Cores e Estilos Expandido (Fase 1: Infraestrutura Visual)
enum class PulseThemeType {
    NOBLE, GLASS, SHADOW, MINIMAL, AMOLED, MATERIAL_YOU, LIGHT
}

data class PulseColorPalette(
    val type: PulseThemeType,
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val primary: Color,
    val primaryVariant: Color,
    val primaryGradient: Brush,
    val secondary: Color,
    val secondaryVariant: Color,
    val secondaryGradient: Brush,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val divider: Color,
    val isDark: Boolean
)

object PulsePalettes {
    // Exemplo Base: AMOLED
    fun amoled(accent: Color = Color(0xFFC5A059)) = PulseColorPalette(
        type = PulseThemeType.AMOLED,
        background = Color(0xFF000000),
        surface = Color(0xFF0A0A0A),
        surfaceVariant = Color(0xFF141414),
        primary = accent,
        primaryVariant = accent.copy(alpha = 0.3f),
        primaryGradient = Brush.horizontalGradient(listOf(accent.copy(alpha=0.8f), accent)),
        secondary = Color(0xFF581825),
        secondaryVariant = Color(0xFF2B0A11),
        secondaryGradient = Brush.verticalGradient(listOf(Color(0xFF581825), Color(0xFF2B0A11))),
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFFB5B5B5),
        textMuted = Color(0xFF757575),
        divider = Color(0xFF1A1A1A),
        isDark = true
    )

    // Exemplo Base: NOBLE
    fun noble(accent: Color = Color(0xFFC5A059)) = PulseColorPalette(
        type = PulseThemeType.NOBLE,
        background = Color(0xFF090D16),
        surface = Color(0xFF111726),
        surfaceVariant = Color(0xFF1A2238),
        primary = accent,
        primaryVariant = accent.copy(alpha = 0.3f),
        primaryGradient = Brush.horizontalGradient(listOf(Color(0xFFD4AF37), accent, Color(0xFFE5C158))),
        secondary = Color(0xFF581825),
        secondaryVariant = Color(0xFF2B0A11),
        secondaryGradient = Brush.verticalGradient(listOf(Color(0xFF581825), Color(0xFF2B0A11))),
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFFA5B4FC),
        textMuted = Color(0xFF64748B),
        divider = Color(0xFF1E293B),
        isDark = true
    )
}
