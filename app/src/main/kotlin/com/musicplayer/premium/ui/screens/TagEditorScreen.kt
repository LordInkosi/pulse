package com.musicplayer.premium.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.musicplayer.premium.core.domain.model.Song
import com.musicplayer.premium.ui.components.MusicCoverImage
import com.musicplayer.premium.core.ui.theme.*
import com.musicplayer.premium.viewmodel.LibraryViewModel
import com.musicplayer.premium.viewmodel.TagEditorState
import com.musicplayer.premium.viewmodel.TagEditorViewModel

@Composable
fun TagEditorScreen(
    onBackClick: () -> Unit = {},
    libraryViewModel: LibraryViewModel = hiltViewModel(),
    viewModel: TagEditorViewModel = hiltViewModel()
) {
    val allSongs by libraryViewModel.allSongs.collectAsState()
    val editorState by viewModel.state.collectAsState()

    var selectedSong by remember { mutableStateOf<Song?>(null) }

    // Campos de texto editáveis
    var title by remember { mutableStateOf("") }
    var artist by remember { mutableStateOf("") }
    var album by remember { mutableStateOf("") }
    var genre by remember { mutableStateOf("") }
    var yearStr by remember { mutableStateOf("") }
    var trackStr by remember { mutableStateOf("") }
    var composer by remember { mutableStateOf("") }

    LaunchedEffect(selectedSong) {
        selectedSong?.let { song ->
            title = song.title
            artist = song.artist
            album = song.album
            genre = song.genre ?: ""
            yearStr = song.year?.toString() ?: ""
            trackStr = song.trackNumber.takeIf { it > 0 }?.toString() ?: ""
            composer = song.composer ?: ""
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Cabeçalho
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(SurfaceCharcoal)
                        .border(0.5.dp, GoldMuted, CircleShape)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Gold)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Editor de Tags ID3 Físico",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        ),
                        color = TextPrimary
                    )
                    Text(
                        text = "Edite diretamente no arquivo MP3, FLAC ou M4A",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }
        }

        // Estado da Gravação (Banner)
        item {
            when (val state = editorState) {
                is TagEditorState.Loading -> {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, Gold, RoundedCornerShape(16.dp)),
                        color = SurfaceCharcoal
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(color = Gold, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Gravando tags físicas no arquivo...", color = TextPrimary, fontSize = 13.sp)
                        }
                    }
                }
                is TagEditorState.Success -> {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, Color(0xFF4CAF50), RoundedCornerShape(16.dp)),
                        color = Color(0xFF1B2E1C)
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF4CAF50))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Tags regravadas no arquivo físico com sucesso!", color = TextPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            IconButton(onClick = { viewModel.clearState() }) {
                                Icon(Icons.Default.Close, contentDescription = null, tint = TextPrimary)
                            }
                        }
                    }
                }
                is TagEditorState.Error -> {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, Color(0xFFE53935), RoundedCornerShape(16.dp)),
                        color = Color(0xFF2C1617)
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Color(0xFFE53935))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(state.message, color = TextPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            IconButton(onClick = { viewModel.clearState() }) {
                                Icon(Icons.Default.Close, contentDescription = null, tint = TextPrimary)
                            }
                        }
                    }
                }
                else -> {}
            }
        }

        // Seletor de Música para Editar
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .border(0.5.dp, GoldMuted, RoundedCornerShape(20.dp)),
                color = CardBackground
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("1. Selecione a música a ser editada", fontWeight = FontWeight.Bold, color = Gold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(10.dp))

                    if (allSongs.isEmpty()) {
                        Text("Nenhuma música encontrada no armazenamento.", color = TextSecondary, fontSize = 12.sp)
                    } else {
                        var expanded by remember { mutableStateOf(false) }

                        Box {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { expanded = true }
                                    .border(0.5.dp, Gold, RoundedCornerShape(12.dp)),
                                color = SurfaceCharcoal
                            ) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.AudioFile, contentDescription = null, tint = Gold)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = selectedSong?.title ?: "Escolha uma faixa da biblioteca...",
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Gold)
                                }
                            }

                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false },
                                modifier = Modifier
                                    .fillMaxWidth(0.9f)
                                    .heightIn(max = 260.dp)
                                    .background(CardBackground)
                            ) {
                                allSongs.forEach { song ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(song.title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                Text("${song.artist} • ${song.format.name}", color = TextSecondary, fontSize = 11.sp)
                                            }
                                        },
                                        onClick = {
                                            selectedSong = song
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Formulário de Edição de Tags ID3
        if (selectedSong != null) {
            val song = selectedSong!!

            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .border(0.5.dp, GoldMuted, RoundedCornerShape(22.dp)),
                    color = CardBackground
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(0.5.dp, Gold, RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                MusicCoverImage(coverArtPath = song.coverArtPath, modifier = Modifier.fillMaxSize(), iconSize = 28.dp)
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column {
                                Text("2. Edição de Metadados", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 16.sp)
                                Text("Arquivo: ${song.filePath.substringAfterLast('/')}", fontSize = 11.sp, color = Gold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("Título da Faixa", color = TextSecondary) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Gold, unfocusedBorderColor = GoldMuted, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = artist,
                            onValueChange = { artist = it },
                            label = { Text("Artista", color = TextSecondary) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Gold, unfocusedBorderColor = GoldMuted, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = album,
                            onValueChange = { album = it },
                            label = { Text("Álbum", color = TextSecondary) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Gold, unfocusedBorderColor = GoldMuted, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = genre,
                                onValueChange = { genre = it },
                                label = { Text("Gênero", color = TextSecondary) },
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Gold, unfocusedBorderColor = GoldMuted, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = yearStr,
                                onValueChange = { yearStr = it },
                                label = { Text("Ano", color = TextSecondary) },
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Gold, unfocusedBorderColor = GoldMuted, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = trackStr,
                                onValueChange = { trackStr = it },
                                label = { Text("Nº Faixa", color = TextSecondary) },
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Gold, unfocusedBorderColor = GoldMuted, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = composer,
                                onValueChange = { composer = it },
                                label = { Text("Compositor", color = TextSecondary) },
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Gold, unfocusedBorderColor = GoldMuted, focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = {
                                viewModel.saveTags(
                                    song = song,
                                    title = title,
                                    artist = artist,
                                    album = album,
                                    genre = genre.takeIf { it.isNotBlank() },
                                    year = yearStr.toIntOrNull(),
                                    trackNumber = trackStr.toIntOrNull(),
                                    composer = composer.takeIf { it.isNotBlank() }
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Salvar Tags no Arquivo Físico", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
