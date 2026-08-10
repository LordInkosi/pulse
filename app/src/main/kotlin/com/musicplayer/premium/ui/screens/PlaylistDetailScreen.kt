package com.musicplayer.premium.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.musicplayer.premium.core.ui.components.buttons.PulseIconButton
import com.musicplayer.premium.core.ui.components.cards.PulseEmptyStateCard
import com.musicplayer.premium.core.ui.components.cards.PulseSongCard
import com.musicplayer.premium.core.ui.components.PulseCoverImage
import com.musicplayer.premium.core.ui.theme.*
import com.musicplayer.premium.viewmodel.PlayerViewModel
import com.musicplayer.premium.viewmodel.PlaylistDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistDetailScreen(
    playlistId: Long,
    onNavigateBack: () -> Unit = {},
    onNavigateToPlayer: () -> Unit = {},
    viewModel: PlaylistDetailViewModel = hiltViewModel(),
    playerViewModel: PlayerViewModel = hiltViewModel()
) {
    val playlist by viewModel.playlist.collectAsState()
    val songs by viewModel.playlistSongs.collectAsState()
    
    var showAddSongsModal by remember { mutableStateOf(false) }
    var showPlaylistMenu by remember { mutableStateOf(false) }
    var contextMenuSong by remember { mutableStateOf<com.musicplayer.premium.core.domain.model.Song?>(null) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (playlist == null) {
        Box(modifier = Modifier.fillMaxSize().background(PulseTheme.colors.background), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = PulseTheme.colors.primaryAccent)
        }
        return
    }

    Box(modifier = Modifier.fillMaxSize().background(PulseTheme.colors.background)) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PulseSpacing.M, vertical = PulseSpacing.M),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PulseIconButton(
                    icon = Icons.Default.ArrowBack,
                    onClick = onNavigateBack,
                    tint = PulseTheme.colors.textPrimary
                )
                Spacer(modifier = Modifier.width(PulseSpacing.M))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = playlist!!.name,
                        style = PulseTypography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = PulseTheme.colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${songs.size} músicas",
                        style = PulseTypography.labelMedium,
                        color = PulseTheme.colors.textSecondary
                    )
                }
                PulseIconButton(
                    icon = Icons.Rounded.Shuffle,
                    onClick = {
                        if (songs.isNotEmpty()) {
                            playerViewModel.playQueueShuffled(songs)
                            onNavigateToPlayer()
                        }
                    },
                    tint = PulseTheme.colors.primaryAccent
                )
                Spacer(modifier = Modifier.width(PulseSpacing.S))
                PulseIconButton(
                    icon = Icons.Default.PlayArrow,
                    onClick = {
                        if (songs.isNotEmpty()) {
                            playerViewModel.playQueue(songs, 0)
                            onNavigateToPlayer()
                        }
                    },
                    tint = PulseTheme.colors.background,
                    modifier = Modifier.background(PulseTheme.colors.primaryAccent, PulseShapes.Circle)
                )
                Spacer(modifier = Modifier.width(PulseSpacing.S))
                PulseIconButton(
                    icon = Icons.Default.MoreVert,
                    onClick = { showPlaylistMenu = true },
                    tint = PulseTheme.colors.textSecondary
                )
            }

            Spacer(modifier = Modifier.height(PulseSpacing.M))

            if (songs.isEmpty()) {
                PulseEmptyStateCard(
                    title = "Playlist Vazia",
                    description = "Você ainda não adicionou músicas a esta playlist.",
                    icon = Icons.Default.PlaylistPlay,
                    buttonText = "Adicionar músicas",
                    buttonIcon = Icons.Default.Add,
                    onButtonClick = { showAddSongsModal = true },
                    modifier = Modifier.padding(PulseSpacing.M)
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = PulseSpacing.M,
                        end = PulseSpacing.M,
                        bottom = 120.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(PulseSpacing.S)
                ) {
                    itemsIndexed(songs, key = { index, song -> song.id.toString() + index }) { index, song ->
                        PulseSongCard(
                            title = song.title,
                            artist = song.artist,
                            coverArtPath = song.coverArtPath,
                            onClick = {
                                playerViewModel.playQueue(songs, index)
                                onNavigateToPlayer()
                            },
                            trailingIcon = {
                                IconButton(onClick = { contextMenuSong = song }) {
                                    Icon(Icons.Default.MoreVert, contentDescription = "Opções", tint = PulseTheme.colors.textMuted)
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    if (showPlaylistMenu) {
        ModalBottomSheet(
            onDismissRequest = { showPlaylistMenu = false },
            containerColor = PulseTheme.colors.surfaceCharcoal
        ) {
            Column(modifier = Modifier.padding(bottom = PulseSpacing.XXL)) {
                Text(playlist!!.name, modifier = Modifier.padding(PulseSpacing.M), style = PulseTypography.titleMedium, color = PulseTheme.colors.primaryAccent)
                ListItem(headlineContent = { Text("Reproduzir", color = PulseTheme.colors.textPrimary) }, modifier = Modifier.clickable { 
                    if (songs.isNotEmpty()) {
                        playerViewModel.playQueue(songs, 0)
                        onNavigateToPlayer()
                    }
                    showPlaylistMenu = false 
                })
                ListItem(headlineContent = { Text("Embaralhar", color = PulseTheme.colors.textPrimary) }, modifier = Modifier.clickable { 
                    if (songs.isNotEmpty()) {
                        playerViewModel.playQueueShuffled(songs)
                        onNavigateToPlayer()
                    }
                    showPlaylistMenu = false 
                })
                ListItem(headlineContent = { Text("Adicionar à fila", color = PulseTheme.colors.textPrimary) }, modifier = Modifier.clickable { 
                    if (songs.isNotEmpty()) {
                        playerViewModel.addQueueToQueue(songs)
                    }
                    showPlaylistMenu = false 
                })
                ListItem(headlineContent = { Text("Editar", color = PulseTheme.colors.textPrimary) }, modifier = Modifier.clickable { 
                    showPlaylistMenu = false
                    showRenameDialog = true
                })
                ListItem(headlineContent = { Text("Adicionar músicas", color = PulseTheme.colors.textPrimary) }, modifier = Modifier.clickable { 
                    showPlaylistMenu = false
                    showAddSongsModal = true
                })
                ListItem(headlineContent = { Text("Excluir", color = Color.Red) }, modifier = Modifier.clickable { 
                    showPlaylistMenu = false
                    showDeleteDialog = true
                })
            }
        }
    }

    if (contextMenuSong != null) {
        ModalBottomSheet(
            onDismissRequest = { contextMenuSong = null },
            containerColor = PulseTheme.colors.surfaceCharcoal
        ) {
            Column(modifier = Modifier.padding(bottom = PulseSpacing.XXL)) {
                Text(contextMenuSong!!.title, modifier = Modifier.padding(PulseSpacing.M), style = PulseTypography.titleMedium, color = PulseTheme.colors.primaryAccent)
                ListItem(headlineContent = { Text("Reproduzir a seguir", color = PulseTheme.colors.textPrimary) }, modifier = Modifier.clickable { 
                    playerViewModel.playNext(contextMenuSong!!)
                    contextMenuSong = null 
                })
                ListItem(headlineContent = { Text("Adicionar à fila", color = PulseTheme.colors.textPrimary) }, modifier = Modifier.clickable { 
                    playerViewModel.addToQueue(contextMenuSong!!)
                    contextMenuSong = null 
                })
                ListItem(headlineContent = { Text("Remover da playlist", color = Color.Red) }, modifier = Modifier.clickable { 
                    viewModel.removeSong(contextMenuSong!!.id)
                    contextMenuSong = null 
                })
            }
        }
    }

    if (showRenameDialog) {
        var newName by remember { mutableStateOf(playlist!!.name) }
        var newCoverArtPath by remember { mutableStateOf(playlist!!.coverArtPath ?: "") }
        
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Editar Playlist", color = PulseTheme.colors.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(PulseSpacing.M)) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Nome", color = PulseTheme.colors.textMuted) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = PulseTheme.colors.textPrimary,
                            unfocusedTextColor = PulseTheme.colors.textPrimary,
                            focusedBorderColor = PulseTheme.colors.primaryAccent
                        )
                    )
                    OutlinedTextField(
                        value = newCoverArtPath,
                        onValueChange = { newCoverArtPath = it },
                        label = { Text("Caminho da Capa (Opcional)", color = PulseTheme.colors.textMuted) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = PulseTheme.colors.textPrimary,
                            unfocusedTextColor = PulseTheme.colors.textPrimary,
                            focusedBorderColor = PulseTheme.colors.primaryAccent
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newName.isNotBlank()) {
                        val path = newCoverArtPath.takeIf { it.isNotBlank() }
                        viewModel.editPlaylist(newName, path)
                    }
                    showRenameDialog = false
                }) { Text("Salvar", color = PulseTheme.colors.primaryAccent) }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) { Text("Cancelar", color = PulseTheme.colors.textSecondary) }
            },
            containerColor = PulseTheme.colors.cardBackground
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Excluir playlist?", color = PulseTheme.colors.textPrimary) },
            text = { Text("Esta ação removerá a playlist, mas não apagará nenhuma música do dispositivo.", color = PulseTheme.colors.textSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.deletePlaylist { onNavigateBack() }
                }) { Text("Excluir", color = Color.Red) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancelar", color = PulseTheme.colors.textSecondary) }
            },
            containerColor = PulseTheme.colors.cardBackground
        )
    }

    if (showAddSongsModal) {
        val allSongs by viewModel.allLibrarySongs.collectAsState()
        var searchQuery by rememberSaveable { mutableStateOf("") }
        var selectedSongIds by rememberSaveable { mutableStateOf(setOf<Long>()) }

        val existingSongIds = remember(songs) { songs.map { it.id }.toSet() }

        val filteredSongs by remember {
            derivedStateOf {
                if (searchQuery.isEmpty()) allSongs
                else allSongs.filter { it.title.contains(searchQuery, ignoreCase = true) || it.artist.contains(searchQuery, ignoreCase = true) }
            }
        }

        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showAddSongsModal = false },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .fillMaxHeight(0.85f),
                shape = PulseShapes.ExtraLargeRounded,
                colors = CardDefaults.cardColors(containerColor = PulseTheme.colors.cardBackground)
            ) {
                Column(modifier = Modifier.fillMaxSize().padding(PulseSpacing.S)) {
                    // Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = PulseSpacing.S, horizontal = PulseSpacing.S),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                    Text(
                        text = "Adicionar músicas", 
                        style = PulseTypography.titleMedium, 
                        color = PulseTheme.colors.textPrimary
                    )
                        IconButton(onClick = { showAddSongsModal = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Fechar", tint = PulseTheme.colors.textSecondary)
                        }
                    }
                    
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Buscar músicas...", color = PulseTheme.colors.textMuted) },
                        leadingIcon = { Icon(Icons.Default.Search, tint = PulseTheme.colors.textMuted, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = PulseSpacing.S, vertical = PulseSpacing.M),
                        shape = PulseShapes.Pill,
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = PulseTheme.colors.textPrimary,
                            unfocusedTextColor = PulseTheme.colors.textPrimary,
                            focusedBorderColor = PulseTheme.colors.primaryAccent,
                            unfocusedBorderColor = PulseTheme.colors.surfaceCharcoal
                        )
                    )

                    if (filteredSongs.isEmpty()) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.weight(1f).fillMaxWidth()) {
                            PulseEmptyStateCard(
                                title = "Nenhuma música",
                                description = "Sua busca não encontrou resultados.",
                                icon = Icons.Default.Search
                            )
                        }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f)) {
                            itemsIndexed(filteredSongs, key = { _, s -> s.id }) { _, song ->
                                val isAlreadyInPlaylist = existingSongIds.contains(song.id)
                                val isSelected = selectedSongIds.contains(song.id)
                                
                                PulseSongCard(
                                    title = song.title,
                                    artist = song.artist,
                                    coverArtPath = song.coverArtPath,
                                    trailingIcon = {
                                        if (isAlreadyInPlaylist) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Já adicionada",
                                                tint = PulseTheme.colors.primaryAccent
                                            )
                                        } else {
                                            Checkbox(
                                                checked = isSelected,
                                                onCheckedChange = {
                                                    selectedSongIds = if (isSelected) selectedSongIds - song.id else selectedSongIds + song.id
                                                },
                                                colors = CheckboxDefaults.colors(checkedColor = PulseTheme.colors.primaryAccent)
                                            )
                                        }
                                    },
                                    onClick = {
                                        if (!isAlreadyInPlaylist) {
                                            selectedSongIds = if (isSelected) selectedSongIds - song.id else selectedSongIds + song.id
                                        }
                                    }
                                )
                            }
                        }
                    }

                    // Bottom Bar
                    HorizontalDivider(color = PulseTheme.colors.surfaceCharcoal)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = PulseSpacing.S, vertical = PulseSpacing.M),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val countText = if (selectedSongIds.size == 1) "1 selecionada" else "${selectedSongIds.size} selecionadas"
                        Text(countText, color = PulseTheme.colors.textPrimary, fontWeight = FontWeight.Bold)
                        
                        com.musicplayer.premium.core.ui.components.buttons.PulsePillButton(
                            text = "Adicionar",
                            icon = Icons.Default.Add,
                            onClick = { 
                                if (selectedSongIds.isNotEmpty()) {
                                    viewModel.addSongs(selectedSongIds.toList())
                                    showAddSongsModal = false
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
