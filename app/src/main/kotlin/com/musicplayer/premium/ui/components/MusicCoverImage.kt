package com.musicplayer.premium.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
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
import com.musicplayer.premium.core.ui.theme.Gold
import com.musicplayer.premium.core.ui.theme.SurfaceCharcoal
import com.musicplayer.premium.core.ui.theme.Wine

@Composable
fun MusicCoverImage(
    coverArtPath: String?,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    iconSize: Dp = 24.dp
) {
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
                    modifier = modifier.background(Brush.linearGradient(listOf(Wine, SurfaceCharcoal))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = Gold,
                        modifier = Modifier.size(iconSize)
                    )
                }
            },
            loading = {
                Box(
                    modifier = modifier.background(Brush.linearGradient(listOf(Wine, SurfaceCharcoal))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = Gold.copy(alpha = 0.5f),
                        modifier = Modifier.size(iconSize)
                    )
                }
            }
        )
    } else {
        Box(
            modifier = modifier.background(Brush.linearGradient(listOf(Wine, SurfaceCharcoal))),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.MusicNote,
                contentDescription = null,
                tint = Gold,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}
