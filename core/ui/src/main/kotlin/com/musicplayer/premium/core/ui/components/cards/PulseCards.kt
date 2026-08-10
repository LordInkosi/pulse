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
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import com.musicplayer.premium.core.ui.components.buttons.PulseIconButton
import com.musicplayer.premium.core.ui.components.CoverFallbackType
import com.musicplayer.premium.core.ui.components.PulseCoverImage
import com.musicplayer.premium.core.ui.theme.*

@Composable
fun PulseSongCard(
    title: String,
    artist: String,
    coverArtPath: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    isFavorite: Boolean = false,
    onFavoriteClick: (() -> Unit)? = null,
    onMenuClick: (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(targetValue = if (isPressed) 0.97f else 1f, animationSpec = PulseMotion.Specs.Scale)

    Row(
        modifier = modifier
            .scale(scale)
            .clip(PulseShapes.Rounded)
            .clickable(interactionSource = interactionSource, indication = LocalIndication.current, onClick = onClick)
            .padding(vertical = PulseSpacing.S, horizontal = PulseSpacing.M),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(contentAlignment = Alignment.Center) {
            PulseCoverImage(
                coverArtPath = coverArtPath,
                modifier = Modifier
                    .size(PulseSpacing.XXL)
                    .clip(PulseShapes.Rounded),
                iconSize = 20.dp,
                fallbackType = CoverFallbackType.SONG
            )
        }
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
        if (onFavoriteClick != null) {
            IconButton(onClick = onFavoriteClick, modifier = Modifier.size(PulseSpacing.XL)) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Favoritar",
                    tint = if (isFavorite) PulseTheme.colors.primaryAccent else PulseTheme.colors.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        if (onMenuClick != null) {
            IconButton(onClick = onMenuClick, modifier = Modifier.size(PulseSpacing.XL)) {
                Icon(Icons.Default.MoreVert, contentDescription = "Opções", tint = PulseTheme.colors.textSecondary, modifier = Modifier.size(20.dp))
            }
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
    modifier: Modifier = Modifier.width(140.dp),
    onPlayClick: (() -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(targetValue = if (isPressed) 0.95f else 1f, animationSpec = PulseMotion.Specs.Scale)

    Column(
        modifier = modifier
            .scale(scale)
            .clip(PulseShapes.Rounded)
            .clickable(interactionSource = interactionSource, indication = LocalIndication.current, onClick = onClick)
            .padding(PulseSpacing.S)
    ) {
        Box(contentAlignment = Alignment.Center) {
            PulseCoverImage(
                coverArtPath = coverArtPath,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(PulseShapes.Rounded),
                iconSize = 36.dp,
                fallbackType = CoverFallbackType.ALBUM
            )
            if (onPlayClick != null) {
                IconButton(
                    onClick = onPlayClick,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(PulseSpacing.XS)
                        .size(32.dp)
                        .background(PulseTheme.colors.surfaceCharcoal.copy(alpha = 0.8f), PulseShapes.Circle)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = PulseTheme.colors.primaryAccent, modifier = Modifier.size(20.dp))
                }
            }
        }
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
    modifier: Modifier = Modifier.width(100.dp),
    avatarUrl: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(targetValue = if (isPressed) 0.95f else 1f, animationSpec = PulseMotion.Specs.Scale)

    Column(
        modifier = modifier
            .scale(scale)
            .clip(PulseShapes.Rounded)
            .clickable(interactionSource = interactionSource, indication = LocalIndication.current, onClick = onClick)
            .padding(PulseSpacing.S),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PulseCoverImage(
            coverArtPath = avatarUrl,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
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
    modifier: Modifier = Modifier.width(160.dp),
    coverArtPath: String? = null,
    gradient: Brush = PulseTheme.colors.secondaryGradient,
    onPlayClick: (() -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(targetValue = if (isPressed) 0.95f else 1f, animationSpec = PulseMotion.Specs.Scale)

    Box(
        modifier = modifier
            .height(160.dp)
            .scale(scale)
            .clip(PulseShapes.LargeRounded)
            .background(PulseTheme.colors.surfaceCharcoal)
            .clickable(interactionSource = interactionSource, indication = LocalIndication.current, onClick = onClick)
    ) {
        if (coverArtPath != null) {
            PulseCoverImage(
                coverArtPath = coverArtPath,
                modifier = Modifier.fillMaxSize()
            )
            // Escurecer um pouco a imagem para a tag branca se destacar
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.4f))
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(gradient)
            )
        }

        Column(modifier = Modifier.align(Alignment.BottomStart).padding(PulseSpacing.M)) {
            Text(
                text = title,
                style = PulseTypography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            val countText = if (songCount == 1) "1 música" else "$songCount músicas"
            Text(
                text = countText,
                style = PulseTypography.labelMedium,
                color = Color.White.copy(alpha = 0.7f)
            )
        }
        if (onPlayClick != null) {
            IconButton(
                onClick = onPlayClick,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(PulseSpacing.S)
                    .size(36.dp)
                    .background(Color.Black.copy(alpha = 0.3f), PulseShapes.Circle)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = Color.White, modifier = Modifier.size(24.dp))
            }
        }
    }
}
