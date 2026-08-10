package com.musicplayer.premium.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.clickable
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.musicplayer.premium.core.domain.model.Song
import com.musicplayer.premium.core.ui.components.buttons.PulseIconButton
import com.musicplayer.premium.core.ui.components.cards.PulseAlbumCard
import com.musicplayer.premium.core.ui.components.cards.PulseArtistCard
import com.musicplayer.premium.core.ui.components.cards.PulsePlaylistCard
import com.musicplayer.premium.core.ui.components.cards.PulseSongCard
import com.musicplayer.premium.core.ui.components.cards.PulseEmptyStateCard
import com.musicplayer.premium.core.ui.theme.*
import androidx.compose.ui.text.font.FontWeight
import com.musicplayer.premium.core.ui.components.layout.PulseSectionHeader
import com.musicplayer.premium.viewmodel.LibraryViewModel
import com.musicplayer.premium.viewmodel.PlayerViewModel

enum class LibraryFilterType(val displayName: String) {
    ALL("Músicas"),
    FAVORITES("Favoritos"),
    ALBUMS("Álbuns"),
    ARTISTS("Artistas"),
    PLAYLISTS("Playlists"),
    FOLDERS("Pastas")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    initialFilter: String = "ALL",
    onNavigateToPlayer: () -> Unit = {},
    onNavigateToPlaylistDetail: (Long) -> Unit = {},
    libraryViewModel: LibraryViewModel = hiltViewModel(),
    playerViewModel: PlayerViewModel = hiltViewModel()
) {
    val allSongsState = libraryViewModel.allSongs.collectAsState()
    val allAlbumsState = libraryViewModel.allAlbums.collectAsState()
    val allArtistsState = libraryViewModel.allArtists.collectAsState()
    val allPlaylistsState = libraryViewModel.allPlaylists.collectAsState()
    val allFoldersState = libraryViewModel.allFolders.collectAsState()

    val searchQueryState = rememberSaveable { mutableStateOf("") }
    var multiSelectionMode by remember { mutableStateOf(false) }
    var selectedSongs by remember { mutableStateOf(setOf<Long>()) }
    var showBottomSheet by remember { mutableStateOf(false) }
    var showAddToPlaylistModal by remember { mutableStateOf(false) }
    var contextMenuTarget by remember { mutableStateOf<Song?>(null) }

    var showCreatePlaylistModal by remember { mutableStateOf(false) }

    // Independent Scroll States hoisted to preserve context when tab changes
    val allSongsListState = rememberLazyListState()
    val favoritesListState = rememberLazyListState()
    val albumsGridState = rememberLazyGridState()
    val artistsGridState = rememberLazyGridState()
    val playlistsGridState = rememberLazyGridState()
    val foldersListState = rememberLazyListState()

    var activeFilter by rememberSaveable(initialFilter) {
        mutableStateOf(
            when (initialFilter) {
                "FAVORITES" -> LibraryFilterType.FAVORITES
                "RECENT" -> LibraryFilterType.ALL // Fallback until Recent is on DB
                else -> LibraryFilterType.ALL
            }
        )
    }

    // Performance Optimization: Architecturally correct Derived States 
    val filteredAllSongs by remember {
        derivedStateOf {
            val query = searchQueryState.value
            val songs = allSongsState.value
            if (query.isEmpty()) songs
            else songs.filter { it.title.contains(query, ignoreCase = true) || it.artist.contains(query, ignoreCase = true) }
        }
    }

    val filteredFavoriteSongs by remember {
        derivedStateOf {
            val query = searchQueryState.value
            val songs = allSongsState.value
            val favorites = songs.filter { it.isFavorite }
            if (query.isEmpty()) favorites
            else favorites.filter { it.title.contains(query, ignoreCase = true) || it.artist.contains(query, ignoreCase = true) }
        }
    }

    val filteredAlbums by remember {
        derivedStateOf {
            val query = searchQueryState.value
            val albums = allAlbumsState.value
            if (query.isEmpty()) albums
            else albums.filter { it.title.contains(query, ignoreCase = true) }
        }
    }

    val filteredArtists by remember {
        derivedStateOf {
            val query = searchQueryState.value
            val artists = allArtistsState.value
            if (query.isEmpty()) artists
            else artists.filter { it.name.contains(query, ignoreCase = true) }
        }
    }
    
    val filteredPlaylists by remember {
        derivedStateOf {
            val query = searchQueryState.value
            val playlists = allPlaylistsState.value
            if (query.isEmpty()) playlists
            else playlists.filter { it.name.contains(query, ignoreCase = true) }
        }
    }
    
    val filteredFolders by remember {
        derivedStateOf {
            val query = searchQueryState.value
            val folders = allFoldersState.value
            if (query.isEmpty()) folders
            else folders.filter { it.name.contains(query, ignoreCase = true) }
        }
    }

    val targetSong = contextMenuTarget
    if (showBottomSheet && targetSong != null) {
        ModalBottomSheet(
            onDismissRequest = { showBottomSheet = false },
            containerColor = PulseTheme.colors.surfaceCharcoal
        ) {
            Column(modifier = Modifier.padding(bottom = PulseSpacing.XXL)) {
                Text(targetSong.title, modifier = Modifier.padding(PulseSpacing.M), style = PulseTypography.titleMedium, color = PulseTheme.colors.primaryAccent)
                ListItem(headlineContent = { Text("Reproduzir a seguir", color = PulseTheme.colors.textPrimary) }, modifier = Modifier.clickable { 
                    playerViewModel.playNext(targetSong)
                    showBottomSheet = false 
                })
                ListItem(headlineContent = { Text("Adicionar à fila", color = PulseTheme.colors.textPrimary) }, modifier = Modifier.clickable { 
                    playerViewModel.addToQueue(targetSong)
                    showBottomSheet = false 
                })
                ListItem(headlineContent = { Text("Adicionar à playlist", color = PulseTheme.colors.textPrimary) }, modifier = Modifier.clickable { 
                    showBottomSheet = false
                    showAddToPlaylistModal = true
                })
                ListItem(headlineContent = { Text("Informaçöes", color = PulseTheme.colors.textPrimary) }, modifier = Modifier.clickable { showBottomSheet = false })
                ListItem(headlineContent = { Text("Excluir", color = Color.Red) }, modifier = Modifier.clickable { showBottomSheet = false })
            }
        }
    }

    if (showAddToPlaylistModal && targetSong != null) {
        val userPlaylists = allPlaylistsState.value
        ModalBottomSheet(
            onDismissRequest = { showAddToPlaylistModal = false },
            containerColor = PulseTheme.colors.cardBackground
        ) {
            Column(modifier = Modifier.padding(bottom = PulseSpacing.XXL)) {
                PulseSectionHeader(title = "Adicionar à Playlist")
                if (userPlaylists.isNotEmpty()) {
                    LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                        items(userPlaylists, key = { it.id }) { playlist ->
                            ListItem(
                                headlineContent = { Text(playlist.name, style = PulseTypography.bodyMedium, color = PulseTheme.colors.textPrimary) },
                                modifier = Modifier.clickable {
                                    libraryViewModel.addSongToPlaylist(playlist.id, targetSong.id)
                                    showAddToPlaylistModal = false
                                }
                            )
                        }
                    }
                } else {
                    Text("Nenhuma playlist encontrada.", color = PulseTheme.colors.textSecondary, modifier = Modifier.padding(PulseSpacing.M))
                }
            }
        }
    }

    if (showCreatePlaylistModal) {
        var newPlaylistName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreatePlaylistModal = false },
            title = { Text("Nova Playlist", style = PulseTypography.titleMedium, color = PulseTheme.colors.textPrimary) },
            text = {
                OutlinedTextField(
                    value = newPlaylistName,
                    onValueChange = { newPlaylistName = it },
                    placeholder = { Text("Nome da playlist", color = PulseTheme.colors.textMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = PulseTheme.colors.textPrimary,
                        unfocusedTextColor = PulseTheme.colors.textPrimary,
                        focusedBorderColor = PulseTheme.colors.primaryAccent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { 
                        if (newPlaylistName.isNotBlank()) {
                            libraryViewModel.createPlaylist(newPlaylistName)
                        }
                        showCreatePlaylistModal = false 
                    }
                ) {
                    Text("Criar", color = PulseTheme.colors.primaryAccent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreatePlaylistModal = false }) {
                    Text("Cancelar", color = PulseTheme.colors.textSecondary)
                }
            },
            containerColor = PulseTheme.colors.cardBackground,
            shape = PulseShapes.ExtraLargeRounded
        )
    }

    Scaffold(
        containerColor = PulseTheme.colors.background,
        contentWindowInsets = WindowInsets.systemBars,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = PulseSpacing.M, vertical = PulseSpacing.S)
            ) {
                OutlinedTextField(
                    value = searchQueryState.value,
                    onValueChange = { searchQueryState.value = it },
                    placeholder = { Text("Pesquisar na biblioteca...", color = PulseTheme.colors.textMuted) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar", tint = PulseTheme.colors.textSecondary) },
                    modifier = Modifier.fillMaxWidth().height(PulseSpacing.XXXL),
                    shape = PulseShapes.Pill,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = PulseTheme.colors.surfaceCharcoal,
                        unfocusedContainerColor = PulseTheme.colors.surfaceCharcoal,
                        focusedBorderColor = PulseTheme.colors.primaryAccent,
                        unfocusedBorderColor = PulseTheme.colors.surfaceCharcoal,
                    )
                )
                Spacer(modifier = Modifier.height(PulseSpacing.M))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(PulseSpacing.S)) {
                    items(LibraryFilterType.values()) { filter ->
                        FilterChip(
                            selected = activeFilter == filter,
                            onClick = { activeFilter = filter },
                            label = { Text(filter.displayName, style = PulseTypography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PulseTheme.colors.primaryAccent,
                                selectedLabelColor = PulseTheme.colors.background,
                                containerColor = PulseTheme.colors.surfaceCharcoal,
                                labelColor = PulseTheme.colors.textPrimary
                            ),
                            shape = PulseShapes.Pill
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(top = paddingValues.calculateTopPadding())) {
            val contentPadding = PaddingValues(
                top = PulseSpacing.M,
                bottom = paddingValues.calculateBottomPadding() + 90.dp, // Comfort margin for Mini Player + NavBar
                start = PulseSpacing.M,
                end = PulseSpacing.M
            )

            when (activeFilter) {
                LibraryFilterType.ALL -> {
                    if (filteredAllSongs.isEmpty()) {
                        PulseEmptyStateCard(
                            title = "Nenhuma Música Encontrada",
                            description = "Você ainda não possui músicas na sua biblioteca. Adicione arquivos locais para começar a ouvir.",
                            icon = Icons.Default.MusicOff
                        )
                    } else {
                        LazyColumn(
                            state = allSongsListState,
                            contentPadding = contentPadding,
                            verticalArrangement = Arrangement.spacedBy(PulseSpacing.S)
                        ) {
                            itemsIndexed(filteredAllSongs, key = { _, song -> song.id }) { index, song ->
                                PulseSongCard(
                                    title = song.title,
                                    artist = song.artist,
                                    coverArtPath = song.coverArtPath,
                                    onClick = {
                                        if (multiSelectionMode) {
                                            selectedSongs = if (selectedSongs.contains(song.id)) selectedSongs - song.id else selectedSongs + song.id
                                            if (selectedSongs.isEmpty()) multiSelectionMode = false
                                        } else {
                                            playerViewModel.playQueue(filteredAllSongs, index)
                                            onNavigateToPlayer()
                                        }
                                    },
                                    isFavorite = song.isFavorite,
                                    onFavoriteClick = { libraryViewModel.toggleFavorite(song) },
                                    onMenuClick = {
                                        contextMenuTarget = song
                                        showBottomSheet = true
                                    }
                                )
                            }
                        }
                    }
                }
                LibraryFilterType.FAVORITES -> {
                    if (filteredFavoriteSongs.isEmpty()) {
                        PulseEmptyStateCard(
                            title = "Nada nos Favoritos",
                            description = "Você ainda não marcou nenhuma música como favorita.",
                            icon = Icons.Default.FavoriteBorder
                        )
                    } else {
                        LazyColumn(
                            state = favoritesListState,
                            contentPadding = contentPadding,
                            verticalArrangement = Arrangement.spacedBy(PulseSpacing.S)
                        ) {
                            itemsIndexed(filteredFavoriteSongs, key = { _, song -> song.id }) { index, song ->
                                PulseSongCard(
                                    title = song.title,
                                    artist = song.artist,
                                    coverArtPath = song.coverArtPath,
                                    onClick = {
                                        if (multiSelectionMode) {
                                            selectedSongs = if (selectedSongs.contains(song.id)) selectedSongs - song.id else selectedSongs + song.id
                                            if (selectedSongs.isEmpty()) multiSelectionMode = false
                                        } else {
                                            playerViewModel.playQueue(filteredFavoriteSongs, index)
                                            onNavigateToPlayer()
                                        }
                                    },
                                    isFavorite = true,
                                    onFavoriteClick = { libraryViewModel.toggleFavorite(song) },
                                    onMenuClick = {
                                        contextMenuTarget = song
                                        showBottomSheet = true
                                    }
                                )
                            }
                        }
                    }
                }
                LibraryFilterType.ALBUMS -> {
                    if (filteredAlbums.isEmpty()) {
                        PulseEmptyStateCard(
                            title = "Nenhum Álbum",
                            description = "Nenhum álbum foi detectado nas suas músicas.",
                            icon = Icons.Default.Album
                        )
                    } else {
                        LazyVerticalGrid(
                            state = albumsGridState,
                            columns = GridCells.Fixed(2),
                            contentPadding = contentPadding,
                            horizontalArrangement = Arrangement.spacedBy(PulseSpacing.M),
                            verticalArrangement = Arrangement.spacedBy(PulseSpacing.M)
                        ) {
                            items(filteredAlbums, key = { album -> album.id.toString() + album.title }) { album ->
                                PulseAlbumCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    title = album.title,
                                    artist = album.artist,
                                    coverArtPath = album.coverArtPath,
                                    onClick = { }
                                )
                            }
                        }
                    }
                }
                LibraryFilterType.ARTISTS -> {
                    if (filteredArtists.isEmpty()) {
                        PulseEmptyStateCard(
                            title = "Nenhum Artista",
                            description = "Nenhum artista foi detectado nas suas músicas.",
                            icon = Icons.Default.Person
                        )
                    } else {
                        LazyVerticalGrid(
                            state = artistsGridState,
                            columns = GridCells.Fixed(2),
                            contentPadding = contentPadding,
                            horizontalArrangement = Arrangement.spacedBy(PulseSpacing.M),
                            verticalArrangement = Arrangement.spacedBy(PulseSpacing.M)
                        ) {
                            items(filteredArtists, key = { artist -> artist.id.toString() + artist.name }) { artist ->
                                PulseArtistCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    name = artist.name,
                                    songCount = artist.songCount,
                                    onClick = { }
                                )
                            }
                        }
                    }
                }
                LibraryFilterType.PLAYLISTS -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = PulseSpacing.M, vertical = PulseSpacing.S), horizontalArrangement = Arrangement.End) {
                            com.musicplayer.premium.core.ui.components.buttons.PulsePillButton(
                                text = "Nova Playlist",
                                icon = Icons.Default.Add,
                                onClick = { showCreatePlaylistModal = true }
                            )
                        }
                        if (filteredPlaylists.isEmpty()) {
                                PulseEmptyStateCard(
                                    title = "Sem Playlists",
                                    description = "Você ainda não criou nenhuma playlist. Suas coleções aparecerão aqui.",
                                    icon = Icons.Default.PlaylistPlay,
                                    buttonText = "Criar agora",
                                buttonIcon = Icons.Default.Add,
                                onButtonClick = { showCreatePlaylistModal = true },
                                modifier = Modifier.padding(PulseSpacing.M)
                            )
                        } else {
                            LazyVerticalGrid(
                                state = playlistsGridState,
                                columns = GridCells.Fixed(2),
                                contentPadding = contentPadding,
                                horizontalArrangement = Arrangement.spacedBy(PulseSpacing.M),
                                verticalArrangement = Arrangement.spacedBy(PulseSpacing.M)
                            ) {
                                items(filteredPlaylists, key = { playlist -> playlist.id }) { playlist ->
                                    PulsePlaylistCard(
                                        modifier = Modifier.fillMaxWidth(),
                                        title = playlist.name,
                                        songCount = playlist.songCount,
                                        coverArtPath = playlist.coverArtPath,
                                        onClick = { onNavigateToPlaylistDetail(playlist.id) },
                                        onPlayClick = {
                                            libraryViewModel.playPlaylist(playlist.id, playerViewModel)
                                            onNavigateToPlayer()
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
                LibraryFilterType.FOLDERS -> {
                    if (filteredFolders.isEmpty()) {
                        PulseEmptyStateCard(
                            title = "Nenhuma Pasta",
                            description = "Nenhuma pasta com arquivos de áudio foi encontrada.",
                            icon = Icons.Default.Folder
                        )
                    } else {
                        LazyColumn(
                            state = foldersListState,
                            contentPadding = contentPadding,
                            verticalArrangement = Arrangement.spacedBy(PulseSpacing.S)
                        ) {
                            items(filteredFolders, key = { folder -> folder.path }) { folder ->
                                PulseSongCard(
                                    title = folder.name,
                                    artist = "Pasta de músicas",
                                    coverArtPath = null,
                                    onClick = {
                                        playerViewModel.playQueue(folder.songs, 0)
                                        onNavigateToPlayer()
                                    },
                                    trailingIcon = { PulseIconButton(icon = Icons.Default.Folder, onClick = { }) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
