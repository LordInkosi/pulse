package com.musicplayer.premium.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import com.musicplayer.premium.core.domain.model.Album
import com.musicplayer.premium.core.domain.model.Artist
import com.musicplayer.premium.core.domain.model.Playlist
import com.musicplayer.premium.core.domain.model.Song
import com.musicplayer.premium.ui.components.EmptyMusicCard
import com.musicplayer.premium.ui.components.MusicCard

import com.musicplayer.premium.core.ui.theme.*
import com.musicplayer.premium.viewmodel.HomeViewModel
import com.musicplayer.premium.viewmodel.LibraryViewModel
import com.musicplayer.premium.viewmodel.PlayerViewModel
import com.musicplayer.premium.viewmodel.SortOption

@Composable
fun LibraryScreen(
    onNavigateToPlayer: () -> Unit = {},
    libraryViewModel: LibraryViewModel = hiltViewModel(),
    playerViewModel: PlayerViewModel = hiltViewModel(),
    homeViewModel: HomeViewModel = hiltViewModel()
) {
    val realSongs by libraryViewModel.allSongs.collectAsState()
    val allAlbums by libraryViewModel.allAlbums.collectAsState()
    val allArtists by libraryViewModel.allArtists.collectAsState()
    val allPlaylists by libraryViewModel.allPlaylists.collectAsState()
    val allFolders by libraryViewModel.allFolders.collectAsState()
    val currentSort by libraryViewModel.sortOption.collectAsState()

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }

    var playlistForMultiAdd by remember { mutableStateOf<Playlist?>(null) }
    var playlistForEdit by remember { mutableStateOf<Playlist?>(null) }
    var playlistForOptions by remember { mutableStateOf<Playlist?>(null) }

    var selectedSongForPlaylist by remember { mutableStateOf<Song?>(null) }
    var selectedFilterAlbum by remember { mutableStateOf<Album?>(null) }
    var selectedFilterArtist by remember { mutableStateOf<Artist?>(null) }
    var selectedPlaylistForDetail by remember { mutableStateOf<Playlist?>(null) }

    val tabs = listOf("Músicas", "Álbuns", "Artistas", "Playlists", "Pastas")

    // Filter songs based on selection
    val displayedSongs = remember(realSongs, selectedFilterAlbum, selectedFilterArtist) {
        var list = realSongs
        if (selectedFilterAlbum != null) {
            list = list.filter { it.album.equals(selectedFilterAlbum!!.title, ignoreCase = true) }
        }
        if (selectedFilterArtist != null) {
            list = list.filter { it.artist.equals(selectedFilterArtist!!.name, ignoreCase = true) }
        }
        list
    }

    // Modal: Criar Nova Playlist
    if (showCreatePlaylistDialog) {
        var playlistName by remember { mutableStateOf("") }
        var playlistDesc by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showCreatePlaylistDialog = false },
            title = {
                Text("Nova Playlist", color = TextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = playlistName,
                        onValueChange = { playlistName = it },
                        label = { Text("Nome da Playlist", color = TextSecondary) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Gold,
                            unfocusedBorderColor = GoldMuted,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = playlistDesc,
                        onValueChange = { playlistDesc = it },
                        label = { Text("Descrição (Opcional)", color = TextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Gold,
                            unfocusedBorderColor = GoldMuted,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (playlistName.isNotBlank()) {
                            libraryViewModel.createPlaylist(playlistName, playlistDesc.takeIf { it.isNotBlank() })
                            showCreatePlaylistDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black)
                ) {
                    Text("Criar Playlist", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreatePlaylistDialog = false }) {
                    Text("Cancelar", color = TextSecondary)
                }
            },
            containerColor = CardBackground,
            shape = RoundedCornerShape(20.dp)
        )
    }

    // Modal: Editar Playlist
    if (playlistForEdit != null) {
        val targetPlaylist = playlistForEdit!!
        var playlistName by remember { mutableStateOf(targetPlaylist.name) }
        var playlistDesc by remember { mutableStateOf(targetPlaylist.description ?: "") }

        AlertDialog(
            onDismissRequest = { playlistForEdit = null },
            title = {
                Text("Editar Playlist", color = TextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = playlistName,
                        onValueChange = { playlistName = it },
                        label = { Text("Nome da Playlist", color = TextSecondary) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Gold,
                            unfocusedBorderColor = GoldMuted,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = playlistDesc,
                        onValueChange = { playlistDesc = it },
                        label = { Text("Descrição", color = TextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Gold,
                            unfocusedBorderColor = GoldMuted,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (playlistName.isNotBlank()) {
                            libraryViewModel.updatePlaylist(targetPlaylist, playlistName, playlistDesc.takeIf { it.isNotBlank() })
                            playlistForEdit = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black)
                ) {
                    Text("Salvar Alterações", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { playlistForEdit = null }) {
                    Text("Cancelar", color = TextSecondary)
                }
            },
            containerColor = CardBackground,
            shape = RoundedCornerShape(20.dp)
        )
    }

    // Modal POPUP: Adicionar Múltiplas Faixas à Playlist em Lote
    if (playlistForMultiAdd != null) {
        val playlist = playlistForMultiAdd!!
        var searchQuery by remember { mutableStateOf("") }
        val selectedSongIds = remember { mutableStateListOf<Long>() }

        val availableSongsToChoose = remember(realSongs, searchQuery) {
            if (searchQuery.isBlank()) realSongs
            else realSongs.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                it.artist.contains(searchQuery, ignoreCase = true) ||
                it.album.contains(searchQuery, ignoreCase = true)
            }
        }

        AlertDialog(
            onDismissRequest = { playlistForMultiAdd = null },
            title = {
                Column {
                    Text(
                        text = "Adicionar Músicas à Playlist",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = playlist.name,
                        color = Gold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Filtrar faixas...", fontSize = 12.sp, color = TextSecondary) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Gold) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Gold,
                            unfocusedBorderColor = GoldMuted,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = {
                                selectedSongIds.clear()
                                selectedSongIds.addAll(availableSongsToChoose.map { it.id })
                            }
                        ) {
                            Text("Selecionar Todas", fontSize = 11.sp, color = Gold)
                        }

                        TextButton(
                            onClick = { selectedSongIds.clear() }
                        ) {
                            Text("Desmarcar Todas", fontSize = 11.sp, color = TextSecondary)
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    if (availableSongsToChoose.isEmpty()) {
                        Text("Nenhuma música encontrada.", color = TextSecondary, fontSize = 12.sp, modifier = Modifier.padding(vertical = 20.dp))
                    } else {
                        LazyColumn(modifier = Modifier.heightIn(max = 280.dp)) {
                            items(availableSongsToChoose) { song ->
                                val isSelected = song.id in selectedSongIds
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            if (isSelected) selectedSongIds.remove(song.id)
                                            else selectedSongIds.add(song.id)
                                        }
                                        .padding(vertical = 8.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = isSelected,
                                        onCheckedChange = { checked ->
                                            if (checked == true) selectedSongIds.add(song.id)
                                            else selectedSongIds.remove(song.id)
                                        },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = Gold,
                                            checkmarkColor = Color.Black,
                                            uncheckedColor = GoldMuted
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .border(0.5.dp, GoldMuted, RoundedCornerShape(8.dp))
                                    ) {
                                        com.musicplayer.premium.core.ui.components.PulseCoverImage(coverArtPath = song.coverArtPath, modifier = Modifier.fillMaxSize(), iconSize = 16.dp)
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(song.title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(song.artist, color = TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        libraryViewModel.addSongsToPlaylist(playlist.id, selectedSongIds.toList())
                        playlistForMultiAdd = null
                    },
                    enabled = selectedSongIds.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Adicionar (${selectedSongIds.size}) Faixas", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { playlistForMultiAdd = null }) {
                    Text("Cancelar", color = TextSecondary)
                }
            },
            containerColor = CardBackground,
            shape = RoundedCornerShape(24.dp)
        )
    }

    // Modal: Opções da Playlist (ao clicar no botão de opções)
    if (playlistForOptions != null) {
        val targetPlaylist = playlistForOptions!!
        AlertDialog(
            onDismissRequest = { playlistForOptions = null },
            title = {
                Text(targetPlaylist.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            },
            text = {
                Column {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                playlistForMultiAdd = targetPlaylist
                                playlistForOptions = null
                            }
                            .padding(14.dp),
                        color = SurfaceCharcoal
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LibraryAdd, contentDescription = null, tint = Gold)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Adicionar Faixas em Lote", color = TextPrimary, fontWeight = FontWeight.Bold)
                                Text("Selecione várias faixas com caixas de seleção", color = TextSecondary, fontSize = 11.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                playlistForEdit = targetPlaylist
                                playlistForOptions = null
                            }
                            .padding(14.dp),
                        color = SurfaceCharcoal
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Edit, contentDescription = null, tint = Gold)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Editar Nome & Descrição", color = TextPrimary, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                libraryViewModel.deletePlaylist(targetPlaylist.id)
                                playlistForOptions = null
                            }
                            .padding(14.dp),
                        color = SurfaceCharcoal
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = Color(0xFFE53935))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Excluir Playlist", color = Color(0xFFE53935), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { playlistForOptions = null }) {
                    Text("Fechar", color = TextSecondary)
                }
            },
            containerColor = CardBackground,
            shape = RoundedCornerShape(20.dp)
        )
    }

    // Modal simples para adicionar faixa individual à Playlist
    if (selectedSongForPlaylist != null) {
        val songToAdd = selectedSongForPlaylist!!
        AlertDialog(
            onDismissRequest = { selectedSongForPlaylist = null },
            title = {
                Column {
                    Text("Adicionar à Playlist", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(songToAdd.title, color = Gold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            },
            text = {
                Column {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .border(0.5.dp, Gold, RoundedCornerShape(12.dp))
                            .clickable { showCreatePlaylistDialog = true },
                        color = SurfaceCharcoal
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Gold)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Criar Nova Playlist", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (allPlaylists.isEmpty()) {
                        Text("Nenhuma playlist criada.", color = TextSecondary, fontSize = 12.sp)
                    } else {
                        LazyColumn(modifier = Modifier.heightIn(max = 200.dp)) {
                            items(allPlaylists) { playlist ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            libraryViewModel.addSongToPlaylist(playlist.id, songToAdd.id)
                                            selectedSongForPlaylist = null
                                        }
                                        .padding(vertical = 10.dp, horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.QueueMusic, contentDescription = null, tint = Gold)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(playlist.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text("${playlist.songCount} faixas", color = TextSecondary, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedSongForPlaylist = null }) {
                    Text("Fechar", color = Gold)
                }
            },
            containerColor = CardBackground,
            shape = RoundedCornerShape(20.dp)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .statusBarsPadding()
    ) {
        // Cabeçalho da Biblioteca
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(4.dp, 22.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(GoldGradient)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Sua Biblioteca",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        ),
                        color = TextPrimary
                    )
                    if (selectedFilterAlbum != null || selectedFilterArtist != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable {
                                selectedFilterAlbum = null
                                selectedFilterArtist = null
                            }
                        ) {
                            Text(
                                text = "Filtro: ${selectedFilterAlbum?.title ?: selectedFilterArtist?.name}",
                                fontSize = 11.sp,
                                color = Gold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Default.Close, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }

            Row {
                Box {
                    IconButton(
                        onClick = { showSortMenu = true },
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CardBackground)
                            .border(0.5.dp, GoldMuted, RoundedCornerShape(12.dp))
                    ) {
                        Icon(Icons.Default.Sort, contentDescription = "Ordenar", tint = Gold, modifier = Modifier.size(20.dp))
                    }

                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = { showSortMenu = false },
                        modifier = Modifier.background(CardBackground)
                    ) {
                        SortOption.values().forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = option.displayName,
                                        color = if (currentSort == option) Gold else TextPrimary,
                                        fontWeight = if (currentSort == option) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    libraryViewModel.setSortOption(option)
                                    showSortMenu = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = { showCreatePlaylistDialog = true },
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(GoldGradient)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Nova Playlist", tint = Color.Black, modifier = Modifier.size(22.dp))
                }
            }
        }

        // Abas Elegantes (Músicas, Álbuns, Artistas, Playlists, Pastas)
        ScrollableTabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = CardBackground,
            contentColor = Gold,
            edgePadding = 16.dp,
            indicator = { tabPositions ->
                if (selectedTabIndex < tabPositions.size) {
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                        height = 3.dp,
                        color = Gold
                    )
                }
            }
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = {
                        selectedTabIndex = index
                        selectedPlaylistForDetail = null
                    },
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 14.sp,
                            color = if (selectedTabIndex == index) Gold else TextSecondary
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Exibição do Detalhe da Playlist Selecionada
        if (selectedPlaylistForDetail != null) {
            val playlist = selectedPlaylistForDetail!!
            val playlistSongs by libraryViewModel.getSongsForPlaylist(playlist.id).collectAsState(initial = emptyList())

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { selectedPlaylistForDetail = null },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(SurfaceCharcoal)
                        ) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Gold)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(playlist.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                            Text("${playlistSongs.size} faixas na playlist", fontSize = 12.sp, color = TextSecondary)
                        }
                    }

                    Row {
                        IconButton(
                            onClick = { playlistForMultiAdd = playlist }
                        ) {
                            Icon(Icons.Default.LibraryAdd, contentDescription = "Adicionar Músicas", tint = Gold, modifier = Modifier.size(24.dp))
                        }

                        if (playlistSongs.isNotEmpty()) {
                            Button(
                                onClick = {
                                    playerViewModel.playQueue(playlistSongs, 0)
                                    onNavigateToPlayer()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Tocar", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                if (playlistSongs.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Esta playlist ainda não contém faixas.", color = TextSecondary, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = { playlistForMultiAdd = playlist },
                                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Adicionar Várias Músicas em Lote", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(0.dp, 0.dp, 0.dp, 120.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        itemsIndexed(playlistSongs) { index, song ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        // LOG: INICIO FLUXO
                                        android.util.Log.e("PLAYER_CRASH_DEBUG_A1", "LibraryScreen: Item clicado -> playlistSongs (index $index)")
                                        playerViewModel.playQueue(playlistSongs, index)
                                        onNavigateToPlayer()
                                    },
                                color = CardBackground
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .border(0.5.dp, GoldMuted, RoundedCornerShape(12.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        com.musicplayer.premium.core.ui.components.PulseCoverImage(coverArtPath = song.coverArtPath, modifier = Modifier.fillMaxSize(), iconSize = 22.dp)
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(song.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${song.artist} • ${song.album}", fontSize = 12.sp, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    IconButton(
                                        onClick = { libraryViewModel.removeSongFromPlaylist(playlist.id, song.id) }
                                    ) {
                                        Icon(Icons.Default.RemoveCircleOutline, contentDescription = "Remover", tint = TextSecondary, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Conteúdo conforme a Aba Selecionada
            when (selectedTabIndex) {
                // ABA 0: MÚSICAS
                0 -> {
                    if (displayedSongs.isEmpty()) {
                        EmptyMusicCard(onRescanClick = { homeViewModel.scanMusic() })
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp, 0.dp, 16.dp, 120.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            itemsIndexed(displayedSongs) { index, song ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            // LOG: INICIO FLUXO
                                            android.util.Log.e("PLAYER_CRASH_DEBUG_A2", "LibraryScreen: Todas as musicas clicado -> displayedSongs (index $index)")
                                            playerViewModel.playQueue(displayedSongs, index)
                                            onNavigateToPlayer()
                                        }
                                        .padding(vertical = 2.dp),
                                    color = Color.Transparent
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp, horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${index + 1}",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            ),
                                            color = if (index < 3) Gold else TextMuted,
                                            modifier = Modifier.width(26.dp)
                                        )

                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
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
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = song.title,
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 14.sp
                                                    ),
                                                    color = TextPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Surface(
                                                    color = Gold.copy(alpha = 0.15f),
                                                    shape = RoundedCornerShape(4.dp)
                                                ) {
                                                    Text(
                                                        text = song.format.name,
                                                        fontSize = 8.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Gold,
                                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(2.dp))

                                            Text(
                                                text = "${song.artist} • ${song.album}",
                                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                                color = TextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                         var showSongOptions by remember { mutableStateOf(false) }

                                         Box {
                                             IconButton(onClick = { showSongOptions = true }) {
                                                 Icon(
                                                     imageVector = Icons.Default.MoreVert,
                                                     contentDescription = "Opções da Música",
                                                     tint = TextSecondary,
                                                     modifier = Modifier.size(20.dp)
                                                 )
                                             }

                                             DropdownMenu(
                                                 expanded = showSongOptions,
                                                 onDismissRequest = { showSongOptions = false },
                                                 modifier = Modifier.background(CardBackground)
                                             ) {
                                                 DropdownMenuItem(
                                                     text = { Text("Tocar a Seguir", color = TextPrimary, fontSize = 13.sp) },
                                                     leadingIcon = { Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Gold) },
                                                     onClick = {
                                                         playerViewModel.playNext(song)
                                                         showSongOptions = false
                                                     }
                                                 )
                                                 DropdownMenuItem(
                                                     text = { Text("Adicionar à Fila", color = TextPrimary, fontSize = 13.sp) },
                                                     leadingIcon = { Icon(Icons.Default.QueueMusic, contentDescription = null, tint = Gold) },
                                                     onClick = {
                                                         playerViewModel.addToQueue(song)
                                                         showSongOptions = false
                                                     }
                                                 )
                                                 DropdownMenuItem(
                                                     text = { Text("Adicionar à Playlist", color = TextPrimary, fontSize = 13.sp) },
                                                     leadingIcon = { Icon(Icons.Default.PlaylistAdd, contentDescription = null, tint = Gold) },
                                                     onClick = {
                                                         selectedSongForPlaylist = song
                                                         showSongOptions = false
                                                     }
                                                 )
                                                 DropdownMenuItem(
                                                     text = { Text(if (song.isFavorite) "Remover dos Favoritos" else "Adicionar aos Favoritos", color = TextPrimary, fontSize = 13.sp) },
                                                     leadingIcon = { Icon(if (song.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = null, tint = Gold) },
                                                     onClick = {
                                                         libraryViewModel.toggleFavorite(song)
                                                         showSongOptions = false
                                                     }
                                                 )
                                             }
                                         }
                                    }
                                }
                            }
                        }
                    }
                }

                // ABA 1: ÁLBUNS
                1 -> {
                    if (allAlbums.isEmpty()) {
                        EmptyMusicCard(onRescanClick = { homeViewModel.scanMusic() })
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 120.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(allAlbums) { album ->
                                MusicCard(
                                    title = album.title,
                                    subtitle = "${album.artist} • ${album.songCount} faixas",
                                    coverArtPath = album.coverArtPath,
                                    badgeText = "${album.year}",
                                    onClick = {
                                        selectedFilterAlbum = album
                                        selectedTabIndex = 0
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                // ABA 2: ARTISTAS
                2 -> {
                    if (allArtists.isEmpty()) {
                        EmptyMusicCard(onRescanClick = { homeViewModel.scanMusic() })
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 120.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(allArtists) { artist ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            selectedFilterArtist = artist
                                            selectedTabIndex = 0
                                        },
                                    color = CardBackground
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(54.dp)
                                                .clip(CircleShape)
                                                .border(1.dp, Gold, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            com.musicplayer.premium.core.ui.components.PulseCoverImage(
                                                coverArtPath = artist.coverArtPath,
                                                modifier = Modifier.fillMaxSize(),
                                                iconSize = 28.dp
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(16.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = artist.name,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = TextPrimary
                                            )
                                            Text(
                                                text = "${artist.songCount} faixas • ${artist.albumCount} álbuns",
                                                fontSize = 12.sp,
                                                color = TextSecondary
                                            )
                                        }

                                        Icon(
                                            imageVector = Icons.Default.ChevronRight,
                                            contentDescription = null,
                                            tint = Gold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ABA 3: PLAYLISTS (Com suporte a clique curto, clique longo e menu de opções)
                3 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 120.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .border(1.dp, Gold, RoundedCornerShape(18.dp))
                                    .clickable { showCreatePlaylistDialog = true },
                                color = CardBackground
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(CircleShape)
                                            .background(GoldGradient),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.Black, modifier = Modifier.size(24.dp))
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column {
                                        Text("Criar Nova Playlist", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                        Text("Organize suas músicas por estilo ou momento", fontSize = 12.sp, color = TextSecondary)
                                    }
                                }
                            }
                        }

                        items(allPlaylists) { playlist ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { selectedPlaylistForDetail = playlist }
                                    .border(0.5.dp, GoldMuted, RoundedCornerShape(18.dp)),
                                color = CardBackground
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Brush.linearGradient(listOf(Wine, SurfaceCharcoal)))
                                            .border(0.5.dp, Gold, RoundedCornerShape(12.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.QueueMusic, contentDescription = null, tint = Gold, modifier = Modifier.size(26.dp))
                                    }

                                    Spacer(modifier = Modifier.width(14.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(playlist.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                        Text(playlist.description ?: "${playlist.songCount} faixas", fontSize = 12.sp, color = TextSecondary)
                                    }

                                    Row {
                                        IconButton(onClick = { playlistForMultiAdd = playlist }) {
                                            Icon(Icons.Default.LibraryAdd, contentDescription = "Adicionar em Lote", tint = Gold, modifier = Modifier.size(22.dp))
                                        }

                                        IconButton(onClick = { playlistForOptions = playlist }) {
                                            Icon(Icons.Default.MoreVert, contentDescription = "Opções da Playlist", tint = TextSecondary, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // ABA 4: PASTAS
                4 -> {
                    if (allFolders.isEmpty()) {
                        EmptyMusicCard(onRescanClick = { homeViewModel.scanMusic() })
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 120.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(allFolders) { folder ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            playerViewModel.playQueue(folder.songs, 0)
                                            onNavigateToPlayer()
                                        },
                                    color = CardBackground
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(46.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(SurfaceCharcoal)
                                                .border(0.5.dp, GoldMuted, RoundedCornerShape(12.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.FolderSpecial, contentDescription = null, tint = Gold, modifier = Modifier.size(24.dp))
                                        }

                                        Spacer(modifier = Modifier.width(14.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(folder.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                            Text("${folder.songs.size} faixas • ${folder.path}", fontSize = 11.sp, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }

                                        IconButton(
                                            onClick = {
                                                // LOG: INICIO FLUXO
                                                android.util.Log.e("PLAYER_CRASH_DEBUG_A3", "LibraryScreen: Folder Song clicado -> folder.songs (0)")
                                                playerViewModel.playQueue(folder.songs, 0)
                                                onNavigateToPlayer()
                                            }
                                        ) {
                                            Icon(Icons.Default.PlayArrow, contentDescription = "Tocar Pasta", tint = Gold, modifier = Modifier.size(22.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
