package com.musicplayer.premium.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.foundation.clickable
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import com.musicplayer.premium.core.ui.components.buttons.PulseIconButton
import com.musicplayer.premium.core.ui.components.buttons.PulsePillButton
import com.musicplayer.premium.core.ui.components.cards.*
import com.musicplayer.premium.core.ui.components.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import com.musicplayer.premium.ui.components.ScanProgressModal
import com.musicplayer.premium.ui.components.RequestAudioPermissionCard
import com.musicplayer.premium.ui.components.RecommendationHeroCard
import com.musicplayer.premium.core.ui.components.cards.PulseEmptyStateCard
import com.musicplayer.premium.ui.components.GenreChipCard
import com.musicplayer.premium.ui.screens.formatMs
import com.musicplayer.premium.core.ui.theme.*
import com.musicplayer.premium.viewmodel.HomeViewModel
import com.musicplayer.premium.viewmodel.PlayerViewModel

@Composable
fun HomeScreen(
    onNavigateToSearch: () -> Unit = {},
    onNavigateToPlayer: () -> Unit = {},
    onNavigateToLibrary: (String) -> Unit = {},
    homeViewModel: HomeViewModel = hiltViewModel(),
    playerViewModel: PlayerViewModel = hiltViewModel()
) {
    val isScanning by homeViewModel.isScanning.collectAsState()
    val scanProgress by homeViewModel.scanProgress.collectAsState()
    val allSongs by homeViewModel.allSongs.collectAsState()
    val dynamicArtists by homeViewModel.dynamicArtists.collectAsState()
    val dynamicAlbums by homeViewModel.dynamicAlbums.collectAsState()
    val favoritePlaylists by homeViewModel.favoritePlaylists.collectAsState()
    val hasAttemptedScan by homeViewModel.hasAttemptedInitialScan.collectAsState()

    val showEmptyState = hasAttemptedScan && !isScanning && allSongs.isEmpty()

    // Modal de Progresso do Scanner
    ScanProgressModal(
        scanProgress = scanProgress,
        isScanning = isScanning
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = PulseSpacing.XXXL)
    ) {
        // 1. Hero Header
        item {
            PulseHeroHeader(
                userName = "Julio",
                statsText = if (allSongs.isNotEmpty()) "${allSongs.size} faixas na biblioteca" else "Nenhuma música encontrada",
                onSearchClick = onNavigateToSearch,
                onSettingsClick = { /* Abre configs nativas no futuro */ }
            )
        }

        // Ações Rápidas em Pílula
        if (allSongs.isNotEmpty()) {
            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = PulseSpacing.M, vertical = PulseSpacing.S),
                    horizontalArrangement = Arrangement.spacedBy(PulseSpacing.S)
                ) {
                    item {
                        PulsePillButton(text = "Reproduzir Tudo", icon = Icons.Default.PlayArrow, isActive = true, onClick = {
                            playerViewModel.playQueue(allSongs, 0)
                            onNavigateToPlayer()
                        })
                    }
                    item {
                        PulsePillButton(text = "Embaralhar", icon = Icons.Default.Shuffle, onClick = {
                            if (allSongs.isNotEmpty()) {
                                playerViewModel.playQueue(allSongs.shuffled(), 0)
                                onNavigateToPlayer()
                            }
                        })
                    }
                    item {
                        PulsePillButton(text = "Favoritos", icon = Icons.Default.Favorite, onClick = { onNavigateToLibrary("FAVORITES") })
                    }
                    item {
                        PulsePillButton(text = "Recentes", icon = Icons.Default.History, onClick = { onNavigateToLibrary("RECENT") })
                    }
                }
            }
        }

        // Card de Solicitação de Permissão se ainda não escaneou
        if (!hasAttemptedScan && allSongs.isEmpty()) {
            item {
                RequestAudioPermissionCard(
                    onPermissionGranted = { homeViewModel.scanMusic() }
                )
            }
        }

        // Estado Vazio se o escaneamento não encontrar nenhuma música
        if (showEmptyState) {
            item {
                PulseEmptyStateCard(
                    title = "Nenhuma mǧsica localizada",
                    description = "Nǜo encontramos arquivos de ǭudio no seu dispositivo. Verifique se o armazenamento contǸm mǧsicas em formatos suportados.",
                    icon = Icons.Default.MusicOff,
                    buttonText = "Escanear novamente",
                    buttonIcon = Icons.Default.Refresh,
                    onButtonClick = { homeViewModel.scanMusic() }
                )
            }
        }
        // 2. Recomendacao do Dia (Hero Card)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PulseSpacing.M, vertical = PulseSpacing.S)
                    .height(180.dp)
                    .background(PulseTheme.colors.primaryGradient, PulseShapes.ExtraLargeRounded)
                    .clickable {
                        if (allSongs.isNotEmpty()) {
                            playerViewModel.playQueue(allSongs, 0)
                            onNavigateToPlayer()
                        }
                    }
                    .padding(PulseSpacing.L)
            ) {
                Column(modifier = Modifier.align(Alignment.BottomStart)) {
                    androidx.compose.material3.Text("Sessao Audiofila Noturna", style = PulseTypography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = androidx.compose.ui.graphics.Color.White)
                    Spacer(modifier = Modifier.height(PulseSpacing.XS))
                    androidx.compose.material3.Text("Selecao especial em alta fidelidade", style = PulseTypography.bodyMedium, color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.8f))
                }
                PulseIconButton(
                    icon = Icons.Default.PlayArrow,
                    onClick = {
                        if (allSongs.isNotEmpty()) {
                            playerViewModel.playQueue(allSongs, 0)
                            onNavigateToPlayer()
                        }
                    },
                    modifier = Modifier.align(Alignment.BottomEnd).background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.3f), PulseShapes.Circle)
                )
            }
        }
        // 3. Continuar Ouvindo (se existirem faixas escaneadas)
        if (allSongs.isNotEmpty()) {
            item {
                PulseSectionHeader(
                    title = "Continuar Ouvindo",
                    actionText = "Ver tudo",
                    onActionClick = onNavigateToPlayer
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = PulseSpacing.M),
                    horizontalArrangement = Arrangement.spacedBy(PulseSpacing.M)
                ) {
                    itemsIndexed(allSongs.take(5)) { index, song ->
                        Box(modifier = Modifier.width(280.dp).background(PulseTheme.colors.cardBackground, PulseShapes.Rounded)) {
                            PulseSongCard(
                                title = song.title,
                                artist = song.artist,
                                coverArtPath = song.coverArtPath,
                                onClick = {
                                    playerViewModel.playQueue(allSongs, index)
                                    onNavigateToPlayer()
                                },
                                onMenuClick = { },
                                trailingIcon = {
                                    PulseIconButton(
                                        icon = Icons.Default.PlayArrow,
                                        onClick = { playerViewModel.playQueue(allSongs, index) }
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }

        // 4. Adicionadas Recentemente (Músicas reais escaneadas)
        if (allSongs.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(PulseSpacing.S))
                PulseSectionHeader(
                    title = "Adicionadas Recentemente (${allSongs.size})",
                    actionText = "Explorar",
                    onActionClick = { onNavigateToLibrary("ALL") }
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = PulseSpacing.M),
                    horizontalArrangement = Arrangement.spacedBy(PulseSpacing.M)
                ) {
                    itemsIndexed(allSongs.take(15)) { index, song ->
                        PulseSongCard(
                            modifier = Modifier.width(260.dp),
                            title = song.title,
                            artist = song.artist,
                            coverArtPath = song.coverArtPath,
                            onClick = {
                                playerViewModel.playQueue(allSongs, index)
                                onNavigateToPlayer()
                            },
                            isFavorite = false,
                            onFavoriteClick = { },
                            onMenuClick = { }
                        )
                    }
                }
            }
        }

        // 5. Playlists Favoritas
        if (favoritePlaylists.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(PulseSpacing.S))
                PulseSectionHeader(
                    title = "Playlists Favoritas",
                    actionText = "Todas as Playlists",
                    onActionClick = { onNavigateToLibrary("ALL") }
                )
                val playlistGradients = listOf(
                    listOf(Wine, SurfaceCharcoal),
                    listOf(Gold.copy(alpha = 0.8f), SurfaceCharcoal),
                    listOf(WineLight, SurfaceCharcoal),
                    listOf(GoldLight, SurfaceCharcoal)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = PulseSpacing.M),
                    horizontalArrangement = Arrangement.spacedBy(PulseSpacing.M)
                ) {
                    itemsIndexed(favoritePlaylists) { index, playlist ->
                        val gradientColors = playlistGradients[index % playlistGradients.size]
                        PulsePlaylistCard(
                            title = playlist.name,
                            songCount = playlist.songCount,
                            gradient = Brush.verticalGradient(gradientColors),
                            onClick = { onNavigateToLibrary("ALL") }
                        )
                    }
                }
            }
        }

        // 6. Artistas em Destaque (Dínâmicos)
        if (dynamicArtists.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(PulseSpacing.S))
                PulseSectionHeader(
                    title = "Artistas (${dynamicArtists.size})",
                    actionText = "Ver todos",
                    onActionClick = { onNavigateToLibrary("ALL") }
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = PulseSpacing.M),
                    horizontalArrangement = Arrangement.spacedBy(PulseSpacing.M)
                ) {
                    items(dynamicArtists) { artist ->
                        PulseArtistCard(
                            name = artist.name,
                            songCount = artist.songCount,
                            onClick = { onNavigateToLibrary("ALL") }
                        )
                    }
                }
            }
        }

        // 7. Álbuns em Destaque (Dínâmicos)
        if (dynamicAlbums.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(PulseSpacing.S))
                PulseSectionHeader(
                    title = "Álbuns (${dynamicAlbums.size})",
                    actionText = "Ver acervo",
                    onActionClick = { onNavigateToLibrary("ALL") }
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = PulseSpacing.M),
                    horizontalArrangement = Arrangement.spacedBy(PulseSpacing.M)
                ) {
                    items(dynamicAlbums) { album ->
                        PulseAlbumCard(
                            title = album.title,
                            artist = "${album.artist} • ${album.year ?: ""}",
                            coverArtPath = album.coverArtPath,
                            onClick = { onNavigateToLibrary("ALL") }
                        )
                    }
                }
            }
        }

        // 8. Gêneros & Moods
        item {
            Spacer(modifier = Modifier.height(PulseSpacing.S))
            PulseSectionHeader(
                title = "Gêneros & Estilos",
                actionText = null
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = PulseSpacing.M),
                horizontalArrangement = Arrangement.spacedBy(PulseSpacing.S)
            ) {
                items(homeViewModel.genres) { genre ->
                    GenreChipCard(
                        genre = genre.name,
                        color = genre.color,
                        onClick = onNavigateToSearch
                    )
                }
            }
        }

        // 9. Mais Reproduzidas (Scanned Songs)
        if (allSongs.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(PulseSpacing.S))
                PulseSectionHeader(
                    title = "Mais Reproduzidas",
                    actionText = "Top Faixas",
                    onActionClick = { onNavigateToLibrary("ALL") }
                )
            }

            itemsIndexed(allSongs.take(10)) { index, song ->
                Box(modifier = Modifier.padding(horizontal = PulseSpacing.M, vertical = PulseSpacing.XS)) {
                    PulseSongCard(
                        title = "${index + 1}. ${song.title}",
                        artist = song.artist,
                        coverArtPath = song.coverArtPath,
                        onClick = {
                            playerViewModel.playQueue(allSongs, index)
                            onNavigateToPlayer()
                        },
                        onMenuClick = { }
                    )
                }
            }
        }
    }
}
