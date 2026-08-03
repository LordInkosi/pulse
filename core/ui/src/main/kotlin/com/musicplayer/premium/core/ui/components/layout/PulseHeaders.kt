package com.musicplayer.premium.core.ui.components.layout

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.musicplayer.premium.core.ui.theme.*

@Composable
fun PulseSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = PulseSpacing.M, vertical = PulseSpacing.S),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = PulseTypography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = PulseTheme.colors.textPrimary,
            modifier = Modifier.weight(1f)
        )
        if (actionText != null && onActionClick != null) {
            Text(
                text = actionText,
                style = PulseTypography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = PulseTheme.colors.primaryAccent,
                modifier = Modifier
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = PulseSpacing.S, vertical = PulseSpacing.XS)
            )
        }
    }
}
