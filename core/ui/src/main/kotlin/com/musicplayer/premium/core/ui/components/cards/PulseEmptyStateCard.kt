package com.musicplayer.premium.core.ui.components.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.musicplayer.premium.core.ui.theme.*

@Composable
fun PulseEmptyStateCard(
    title: String,
    description: String,
    icon: ImageVector,
    buttonText: String? = null,
    buttonIcon: ImageVector? = null,
    onButtonClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = PulseSpacing.M, vertical = PulseSpacing.M)
            .clip(PulseShapes.ExtraLargeRounded)
            .border(0.5.dp, PulseTheme.colors.textMuted.copy(alpha = 0.2f), PulseShapes.ExtraLargeRounded),
        color = PulseTheme.colors.surfaceCharcoal
    ) {
        Column(
            modifier = Modifier.padding(PulseSpacing.XL),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(PulseShapes.ExtraLargeRounded)
                    .background(PulseTheme.colors.primaryAccent.copy(alpha = 0.1f))
                    .border(0.5.dp, PulseTheme.colors.primaryAccent.copy(alpha = 0.3f), PulseShapes.ExtraLargeRounded),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = PulseTheme.colors.primaryAccent,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(PulseSpacing.M))

            Text(
                text = title,
                style = PulseTypography.titleMedium,
                color = PulseTheme.colors.textPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(PulseSpacing.S))

            Text(
                text = description,
                style = PulseTypography.bodyMedium,
                color = PulseTheme.colors.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = PulseSpacing.S)
            )

            if (buttonText != null && onButtonClick != null) {
                Spacer(modifier = Modifier.height(PulseSpacing.L))

                Button(
                    onClick = onButtonClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PulseTheme.colors.primaryAccent,
                        contentColor = PulseTheme.colors.background
                    ),
                    shape = PulseShapes.Pill,
                    contentPadding = PaddingValues(horizontal = PulseSpacing.XL, vertical = PulseSpacing.M)
                ) {
                    if (buttonIcon != null) {
                        Icon(
                            imageVector = buttonIcon,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(PulseSpacing.S))
                    }
                    Text(text = buttonText, style = PulseTypography.labelMedium)
                }
            }
        }
    }
}
