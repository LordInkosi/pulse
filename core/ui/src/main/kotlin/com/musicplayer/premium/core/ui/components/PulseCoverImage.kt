package com.musicplayer.premium.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.musicplayer.premium.core.ui.theme.PulseTheme

enum class CoverFallbackType {
    SONG, ALBUM, ARTIST
}

@Composable
fun PulseCoverImage(
    coverArtPath: String?,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    iconSize: Dp = 24.dp,
    fallbackType: CoverFallbackType = CoverFallbackType.SONG
) {
    val fallbackIcon = when (fallbackType) {
        CoverFallbackType.SONG -> Icons.Default.MusicNote
        CoverFallbackType.ALBUM -> Icons.Default.Album
        CoverFallbackType.ARTIST -> Icons.Default.Person
    }

    if (!coverArtPath.isNullOrBlank()) {
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(coverArtPath)
                .crossfade(true)
                .build(),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier,
            error = {
                Box(
                    modifier = Modifier.fillMaxSize().background(Brush.linearGradient(listOf(PulseTheme.colors.secondaryAccent, PulseTheme.colors.surfaceCharcoal))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = fallbackIcon,
                        contentDescription = null,
                        tint = PulseTheme.colors.primaryAccent,
                        modifier = Modifier.size(iconSize)
                    )
                }
            },
            loading = {
                Box(
                    modifier = Modifier.fillMaxSize().background(Brush.linearGradient(listOf(PulseTheme.colors.secondaryAccent, PulseTheme.colors.surfaceCharcoal))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = fallbackIcon,
                        contentDescription = null,
                        tint = PulseTheme.colors.primaryAccent.copy(alpha = 0.5f),
                        modifier = Modifier.size(iconSize)
                    )
                }
            }
        )
    } else {
        Box(
            modifier = modifier.background(Brush.linearGradient(listOf(PulseTheme.colors.secondaryAccent, PulseTheme.colors.surfaceCharcoal))),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = fallbackIcon,
                contentDescription = null,
                tint = PulseTheme.colors.primaryAccent,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}
