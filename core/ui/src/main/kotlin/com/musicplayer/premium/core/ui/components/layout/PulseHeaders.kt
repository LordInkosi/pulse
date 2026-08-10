package com.musicplayer.premium.core.ui.components.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.musicplayer.premium.core.ui.theme.*
import java.util.Calendar

@Composable
fun PulseHeroHeader(
    userName: String,
    statsText: String,
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = when (hour) {
        in 5..11 -> "Bom dia"
        in 12..17 -> "Boa tarde"
        else -> "Boa noite"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = PulseSpacing.M, vertical = PulseSpacing.L)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "$greeting, $userName",
                    style = PulseTypography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = PulseTheme.colors.textPrimary
                )
                Spacer(modifier = Modifier.height(PulseSpacing.XS))
                Text(
                    text = statsText,
                    style = PulseTypography.labelMedium,
                    color = PulseTheme.colors.textSecondary
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(PulseSpacing.S)) {
                IconButton(onClick = onSearchClick, modifier = Modifier.size(40.dp).background(PulseTheme.colors.surfaceCharcoal, PulseShapes.Circle)) {
                    Icon(Icons.Default.Search, contentDescription = "Buscar", tint = PulseTheme.colors.textPrimary, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onSettingsClick, modifier = Modifier.size(40.dp).background(PulseTheme.colors.surfaceCharcoal, PulseShapes.Circle)) {
                    Icon(Icons.Default.Settings, contentDescription = "Configurações", tint = PulseTheme.colors.textPrimary, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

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
