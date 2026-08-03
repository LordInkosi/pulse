package com.musicplayer.premium.core.ui.components.buttons

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import com.musicplayer.premium.core.ui.theme.*

@Composable
fun PulsePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    backgroundColor: Color = PulseTheme.colors.primaryAccent,
    contentColor: Color = PulseTheme.colors.background
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(PulseSpacing.XXL),
        shape = PulseShapes.Pill,
        colors = ButtonDefaults.buttonColors(containerColor = backgroundColor, contentColor = contentColor),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = PulseElevation.Low)
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(PulseSpacing.L))
            Spacer(modifier = Modifier.width(PulseSpacing.S))
        }
        Text(text = text, style = PulseTypography.labelLarge.copy(fontWeight = FontWeight.Bold))
    }
}

@Composable
fun PulsePillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    isActive: Boolean = false
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = PulseShapes.Pill,
        color = if (isActive) PulseTheme.colors.primaryAccent else PulseTheme.colors.surfaceCharcoal,
        contentColor = if (isActive) PulseTheme.colors.background else PulseTheme.colors.textPrimary
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = PulseSpacing.M, vertical = PulseSpacing.S)
        ) {
            if (icon != null) {
                Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(PulseSpacing.M))
                Spacer(modifier = Modifier.width(PulseSpacing.XS))
            }
            Text(text = text, style = PulseTypography.labelMedium)
        }
    }
}

@Composable
fun PulseIconButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = PulseTheme.colors.textPrimary
) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(imageVector = icon, contentDescription = null, tint = tint)
    }
}
