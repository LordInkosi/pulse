package com.musicplayer.premium.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.musicplayer.premium.ui.components.GenreChipCard
import com.musicplayer.premium.core.ui.components.layout.PulseSectionHeader
import com.musicplayer.premium.core.ui.theme.*
import com.musicplayer.premium.viewmodel.LibraryViewModel
import com.musicplayer.premium.viewmodel.PlayerViewModel

@Composable
fun SearchScreen(
    onNavigateToPlayer: () -> Unit = {},
    libraryViewModel: LibraryViewModel = hiltViewModel(),
    playerViewModel: PlayerViewModel = hiltViewModel()
) {
    var query by remember { mutableStateOf("") }
    val recentSearches = remember { mutableStateListOf("FLAC", "Hi-Res", "Symphony") }
    val realSongs by libraryViewModel.allSongs.collectAsState()

    val filteredSongs = remember(query, realSongs) {
        if (query.isBlank()) realSongs
        else realSongs.filter {
            it.title.contains(query, ignoreCase = true) ||
            it.artist.contains(query, ignoreCase = true) ||
            it.album.contains(query, ignoreCase = true)
        }
    }

    val categories = remember {
        listOf(
            Pair("Synthwave & Cyber", Gold),
            Pair("Jazz Noir & Lounge", Wine),
            Pair("Symphonic Classical", GoldLight),
            Pair("Lo-Fi Beats & Chill", WineLight),
            Pair("Deep House & EDM", Gold),
            Pair("Hi-Res Audiophile", SurfaceCharcoal)
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 0.dp, top = 0.dp, end = 0.dp, bottom = 120.dp)
    ) {
        // Campo de Busca Principal
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(4.dp, 22.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(GoldGradient)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Buscar Músicas & Artistas",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        ),
                        color = TextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(CardBackground),
                    placeholder = {
                        Text(
                            text = "Pesquisar por título, artista ou álbum...",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = Gold)
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Limpar", tint = TextSecondary)
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = GoldMuted,
                        cursorColor = Gold,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp)
                )
            }
        }

        // Buscas Recentes
        if (query.isEmpty() && recentSearches.isNotEmpty()) {
            item {
                PulseSectionHeader(
                    title = "Buscas Recentes",
                    actionText = "Limpar histórico",
                    onActionClick = { recentSearches.clear() }
                )
                LazyRow(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(recentSearches) { term ->
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .border(0.5.dp, GoldMuted, RoundedCornerShape(16.dp))
                                .clickable { query = term },
                            color = SurfaceCharcoal
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.History,
                                    contentDescription = null,
                                    tint = Gold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = term, fontSize = 12.sp, color = TextPrimary)
                            }
                        }
                    }
                }
            }
        }

        // Categorias de Navegação Rápida
        if (query.isEmpty()) {
            item {
                Spacer(modifier = Modifier.height(12.dp))
                PulseSectionHeader(title = "Navegar por Categoria")
                LazyRow(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(categories) { cat ->
                        GenreChipCard(
                            genre = cat.first,
                            color = cat.second,
                            onClick = { query = cat.first }
                        )
                    }
                }
            }
        }

        // Resultados da Busca
        item {
            Spacer(modifier = Modifier.height(12.dp))
            PulseSectionHeader(
                title = if (query.isEmpty()) "Músicas Encontradas (${filteredSongs.size})" else "Resultados (${filteredSongs.size})"
            )
        }

        itemsIndexed(filteredSongs) { index, song ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                        playerViewModel.playQueue(filteredSongs, index)
                        onNavigateToPlayer()
                    },
                color = CardBackground
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(0.5.dp, GoldMuted, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        com.musicplayer.premium.core.ui.components.PulseCoverImage(
                            coverArtPath = song.coverArtPath,
                            modifier = Modifier.fillMaxSize(),
                            iconSize = 22.dp
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = song.title,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${song.artist} • ${song.album}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = {
                            playerViewModel.playQueue(filteredSongs, index)
                            onNavigateToPlayer()
                        },
                        modifier = Modifier
                            .size(36.dp)
                            .background(GoldGradient, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Ouvir",
                            tint = Color.Black,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
