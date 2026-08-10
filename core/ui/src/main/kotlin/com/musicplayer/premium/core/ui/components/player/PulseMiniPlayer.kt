package com.musicplayer.premium.core.ui.components.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.filled.Close
import com.musicplayer.premium.core.ui.components.buttons.PulseIconButton
import com.musicplayer.premium.core.ui.components.PulseCoverImage
import com.musicplayer.premium.core.ui.theme.*

@Composable
fun PulseMiniPlayer(
    title: String,
    artist: String,
    coverArtPath: String?,
    isPlaying: Boolean,
    progress: Float,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onClick: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(PulseSpacing.S)
            .clip(PulseShapes.ExtraLargeRounded)
            .background(PulseTheme.colors.surfaceCharcoal)
            .clickable(onClick = onClick)
    ) {
        // Barra de progresso base
        Box(
            modifier = Modifier
                .fillMaxWidth(progress)
                .height(3.dp)
                .background(PulseTheme.colors.primaryAccent.copy(alpha = 0.5f))
                .align(Alignment.BottomStart)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(PulseSpacing.S),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PulseCoverImage(
                coverArtPath = coverArtPath,
                modifier = Modifier
                    .size(48.dp)
                    .clip(PulseShapes.Circle),
                iconSize = 20.dp
            )
            Spacer(modifier = Modifier.width(PulseSpacing.M))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = PulseTypography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = PulseTheme.colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = artist,
                    style = PulseTypography.labelSmall,
                    color = PulseTheme.colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            PulseIconButton(
                icon = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                onClick = onPlayPause,
                tint = PulseTheme.colors.primaryAccent
            )
            PulseIconButton(
                icon = Icons.Default.SkipNext,
                onClick = onNext,
                tint = PulseTheme.colors.textPrimary
            )
            PulseIconButton(
                icon = Icons.Default.Close,
                onClick = onClose,
                tint = PulseTheme.colors.textSecondary
            )
        }
    }
}
