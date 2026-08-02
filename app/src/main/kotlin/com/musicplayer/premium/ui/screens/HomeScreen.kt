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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.musicplayer.premium.ui.components.*
import com.musicplayer.premium.core.ui.theme.*
import com.musicplayer.premium.viewmodel.HomeViewModel
import com.musicplayer.premium.viewmodel.PlayerViewModel

@Composable
fun HomeScreen(
    onNavigateToSearch: () -> Unit = {},
    onNavigateToPlayer: () -> Unit = {},
    onNavigateToLibrary: () -> Unit = {},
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
        contentPadding = PaddingValues(0.dp, 0.dp, 0.dp, 120.dp)
    ) {
        // 1. Cabeçalho Elegante + Campo de Busca
        item {
            HomeHeader(
                userName = "Julio",
                isScanning = isScanning,
                onScanClick = { homeViewModel.scanMusic() },
                onSearchClick = onNavigateToSearch,
                onProfileClick = { }
            )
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
                EmptyMusicCard(
                    onRescanClick = { homeViewModel.scanMusic() }
                )
            }
        }

        // 2. Recomendação do Dia (Hero Card)
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                RecommendationHeroCard(
                    title = "Sessão Audiófila Noturna",
                    subtitle = "Seleção especial em alta fidelidade",
                    onListenClick = {
                        if (allSongs.isNotEmpty()) {
                            playerViewModel.playQueue(allSongs, 0)
                            onNavigateToPlayer()
                        }
                    }
                )
            }
        }

        // 3. Continuar Ouvindo (se existirem faixas escaneadas)
        if (allSongs.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Continuar Ouvindo",
                    actionText = "Ver tudo",
                    onActionClick = onNavigateToPlayer
                )
                LazyRow(
                    contentPadding = PaddingValues(16.dp, 0.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    itemsIndexed(allSongs.take(5)) { index, song ->
                        ContinueListeningCard(
                            title = song.title,
                            artist = song.artist,
                            timeLeft = formatMs(song.durationMs),
                            progress = 0.35f,
                            coverArtPath = song.coverArtPath,
                            onClick = {
                                playerViewModel.playQueue(allSongs, index)
                                onNavigateToPlayer()
                            },
                            onPlayClick = {
                                playerViewModel.playQueue(allSongs, index)
                            }
                        )
                    }
                }
            }
        }

        // 4. Adicionadas Recentemente (Músicas reais escaneadas)
        if (allSongs.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                SectionHeader(
                    title = "Adicionadas Recentemente (${allSongs.size})",
                    actionText = "Explorar",
                    onActionClick = onNavigateToLibrary
                )
                LazyRow(
                    contentPadding = PaddingValues(16.dp, 0.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    itemsIndexed(allSongs.take(15)) { index, song ->
                        MusicCard(
                            title = song.title,
                            subtitle = song.artist,
                            badgeText = song.format.name,
                            coverArtPath = song.coverArtPath,
                            onClick = {
                                playerViewModel.playQueue(allSongs, index)
                                onNavigateToPlayer()
                            }
                        )
                    }
                }
            }
        }

        // 5. Playlists Favoritas
        if (favoritePlaylists.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                SectionHeader(
                    title = "Playlists Favoritas",
                    actionText = "Todas as Playlists",
                    onActionClick = onNavigateToLibrary
                )
                val playlistGradients = listOf(
                    listOf(Wine, SurfaceCharcoal),
                    listOf(Gold.copy(alpha = 0.8f), SurfaceCharcoal),
                    listOf(# 1. Entrar na pasta do projeto
                        cd caminho/do/projeto

                    # 2. Inicializar o Git (caso ainda não exista)
                git init

                # 3. Adicionar todos os arquivos
                git add .

                # 4. Criar o primeiro commit
                git commit -m "Initial commit"

                # 5. Adicionar o repositório remoto
                git remote add origin https://github.com/LordInkosi/pulse.git

                # 6. Definir a branch principal
                git branch -M main

                # 7. Enviar para o GitHub
                git push -u origin mainWineLight, SurfaceCharcoal),
                    listOf(GoldLight, SurfaceCharcoal)
                )
                LazyRow(
                    contentPadding = PaddingValues(16.dp, 0.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    itemsIndexed(favoritePlaylists) { index, playlist ->
                        val gradient = playlistGradients[index % playlistGradients.size]
                        PlaylistCard(
                            title = playlist.name,
                            songCount = playlist.songCount,
                            gradientColors = gradient,
                            onClick = onNavigateToLibrary
                        )
                    }
                }
            }
        }

        // 6. Artistas em Destaque (Dínâmicos)
        if (dynamicArtists.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                SectionHeader(
                    title = "Artistas (${dynamicArtists.size})",
                    actionText = "Ver todos",
                    onActionClick = onNavigateToLibrary
                )
                LazyRow(
                    contentPadding = PaddingValues(16.dp, 0.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(dynamicArtists) { artist ->
                        ArtistAvatarCard(
                            name = artist.name,
                            songCount = artist.songCount,
                            onClick = onNavigateToLibrary
                        )
                    }
                }
            }
        }

        // 7. Álbuns em Destaque (Dínâmicos)
        if (dynamicAlbums.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                SectionHeader(
                    title = "Álbuns (${dynamicAlbums.size})",
                    actionText = "Ver acervo",
                    onActionClick = onNavigateToLibrary
                )
                LazyRow(
                    contentPadding = PaddingValues(16.dp, 0.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(dynamicAlbums) { album ->
                        MusicCard(
                            title = album.title,
                            subtitle = "${album.artist} • ${album.year ?: ""}",
                            badgeText = "ÁLBUM",
                            coverArtPath = album.coverArtPath,
                            onClick = onNavigateToLibrary
                        )
                    }
                }
            }
        }

        // 8. Gêneros & Moods
        item {
            Spacer(modifier = Modifier.height(8.dp))
            SectionHeader(
                title = "Gêneros & Estilos",
                actionText = null
            )
            LazyRow(
                contentPadding = PaddingValues(16.dp, 0.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                Spacer(modifier = Modifier.height(8.dp))
                SectionHeader(
                    title = "Mais Reproduzidas",
                    actionText = "Top Faixas",
                    onActionClick = onNavigateToLibrary
                )
            }

            itemsIndexed(allSongs.take(10)) { index, song ->
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    TopTrackRow(
                        rank = index + 1,
                        title = song.title,
                        artist = song.artist,
                        duration = formatMs(song.durationMs),
                        plays = "${song.playCount}",
                        coverArtPath = song.coverArtPath,
                        onClick = {
                            playerViewModel.playQueue(allSongs, index)
                            onNavigateToPlayer()
                        }
                    )
                }
            }
        }
    }
}
