package com.musicplayer.premium.core.ui.components.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.musicplayer.premium.core.ui.components.CoverFallbackType
import com.musicplayer.premium.core.ui.components.PulseCoverImage
import com.musicplayer.premium.core.ui.theme.*

@Composable
fun PulseSongCard(
    title: String,
    artist: String,
    coverArtPath: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(PulseShapes.Rounded)
            .clickable(onClick = onClick)
            .padding(vertical = PulseSpacing.S, horizontal = PulseSpacing.M),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PulseCoverImage(
            coverArtPath = coverArtPath,
            modifier = Modifier
                .size(PulseSpacing.XXL)
                .clip(PulseShapes.Rounded),
            iconSize = 20.dp,
            fallbackType = CoverFallbackType.SONG
        )
        Spacer(modifier = Modifier.width(PulseSpacing.M))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = PulseTypography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = PulseTheme.colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = artist,
                style = PulseTypography.bodySmall,
                color = PulseTheme.colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (trailingIcon != null) {
            trailingIcon()
        }
    }
}

@Composable
fun PulseAlbumCard(
    title: String,
    artist: String,
    coverArtPath: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(140.dp)
            .clip(PulseShapes.Rounded)
            .clickable(onClick = onClick)
            .padding(PulseSpacing.S)
    ) {
        PulseCoverImage(
            coverArtPath = coverArtPath,
            modifier = Modifier
                .size(120.dp)
                .clip(PulseShapes.Rounded),
            iconSize = 36.dp,
            fallbackType = CoverFallbackType.ALBUM
        )
        Spacer(modifier = Modifier.height(PulseSpacing.S))
        Text(
            text = title,
            style = PulseTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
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
}

@Composable
fun PulseArtistCard(
    name: String,
    songCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    avatarUrl: String? = null
) {
    Column(
        modifier = modifier
            .width(100.dp)
            .clip(PulseShapes.Rounded)
            .clickable(onClick = onClick)
            .padding(PulseSpacing.S),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PulseCoverImage(
            coverArtPath = avatarUrl,
            modifier = Modifier
                .size(80.dp)
                .clip(PulseShapes.Circle),
            iconSize = 36.dp,
            fallbackType = CoverFallbackType.ARTIST
        )
        Spacer(modifier = Modifier.height(PulseSpacing.S))
        Text(
            text = name,
            style = PulseTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = PulseTheme.colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "$songCount faixas",
            style = PulseTypography.labelSmall,
            color = PulseTheme.colors.textMuted
        )
    }
}

@Composable
fun PulsePlaylistCard(
    title: String,
    songCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    gradient: Brush = PulseTheme.colors.secondaryGradient
) {
    Box(
        modifier = modifier
            .width(160.dp)
            .height(100.dp)
            .clip(PulseShapes.LargeRounded)
            .background(gradient)
            .clickable(onClick = onClick)
            .padding(PulseSpacing.M)
    ) {
        Column(modifier = Modifier.align(Alignment.BottomStart)) {
            Text(
                text = title,
                style = PulseTypography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Text(
                text = "$songCount músicas",
                style = PulseTypography.labelMedium,
                color = Color.White.copy(alpha = 0.7f)
            )
        }
    }
}
