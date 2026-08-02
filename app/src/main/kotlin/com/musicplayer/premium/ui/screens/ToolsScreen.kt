package com.musicplayer.premium.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import com.musicplayer.premium.core.domain.model.Song
import com.musicplayer.premium.core.ui.theme.*
import com.musicplayer.premium.viewmodel.AudioToolsUiState
import com.musicplayer.premium.viewmodel.LibraryViewModel
import com.musicplayer.premium.viewmodel.ToolsViewModel
import com.musicplayer.premium.viewmodel.TranscriptionUiState

data class ToolItem(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val color: Color
)

@Composable
fun ToolsScreen(
    onNavigateToPlayer: () -> Unit = {},
    onNavigateToEqualizer: () -> Unit = {},
    onNavigateToTagEditor: () -> Unit = {},
    libraryViewModel: LibraryViewModel = hiltViewModel(),
    toolsViewModel: ToolsViewModel = hiltViewModel()
) {
    val allSongs by libraryViewModel.allSongs.collectAsState()
    val uiState by toolsViewModel.uiState.collectAsState()
    val progress by toolsViewModel.progress.collectAsState()
    val context = LocalContext.current

    var showTrimDialog by remember { mutableStateOf(false) }
    var selectedSongForTrim by remember { mutableStateOf<Song?>(null) }
    var showExtractDialog by remember { mutableStateOf(false) }
    var selectedVideoUri by remember { mutableStateOf<Uri?>(null) }
    var selectedVideoName by remember { mutableStateOf<String?>(null) }
    var showTranscriptionDialog by remember { mutableStateOf(false) }
    var selectedAudioForTranscriptionUri by remember { mutableStateOf<Uri?>(null) }
    var selectedAudioForTranscriptionName by remember { mutableStateOf<String?>(null) }
    var showFullTranscription by remember { mutableStateOf(false) }
    val transcriptionState by toolsViewModel.transcriptionState.collectAsState()

    val audioPickerForTranscriptionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedAudioForTranscriptionUri = uri
            selectedAudioForTranscriptionName = try {
                context.contentResolver.query(uri, null, null, null, null)?.use { c ->
                    if (c.moveToFirst()) {
                        val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) c.getString(idx) else uri.lastPathSegment
                    } else uri.lastPathSegment
                } ?: uri.lastPathSegment
            } catch (_: Exception) {
                uri.lastPathSegment
            }
        }
    }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedVideoUri = uri
            selectedVideoName = try {
                context.contentResolver.query(uri, null, null, null, null)?.use { c ->
                    if (c.moveToFirst()) {
                        val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) c.getString(idx) else uri.lastPathSegment
                    } else uri.lastPathSegment
                } ?: uri.lastPathSegment
            } catch (_: Exception) {
                uri.lastPathSegment
            }
        }
    }

    val toolsList = listOf(
        ToolItem("Equalizador Pro 10-Band", "Ajuste frequências, graves e ganho", Icons.Default.Equalizer, Gold),
        ToolItem("Editor de Tags ID3", "Modifique metadados e capa no arquivo físico", Icons.Default.Edit, GoldLight),
        ToolItem("Corta / Trim de Áudio", "Crie toques e vinhetas personalizadas", Icons.Default.ContentCut, Gold),
        ToolItem("Conversor FLAC/MP3", "Converta formatos mantendo a qualidade", Icons.Default.Transform, GoldLight),
        ToolItem("Extrator de Áudio", "Extraia faixa sonora de vídeos MP4", Icons.Default.Movie, Gold),
        ToolItem("Normalizador de ReplayGain", "Equilibre o volume de toda a biblioteca", Icons.Default.VolumeUp, GoldLight)
    )

    if (showTrimDialog) {
        var startSecStr by remember { mutableStateOf("0") }
        var endSecStr by remember { mutableStateOf("30") }

        AlertDialog(
            onDismissRequest = { showTrimDialog = false },
            title = { Text("Corta / Trim de Áudio", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Escolha a música a ser cortada:", color = TextSecondary, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    var songDropdownExpanded by remember { mutableStateOf(false) }
                    Box {
                        Surface(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { songDropdownExpanded = true }.border(0.5.dp, Gold, RoundedCornerShape(12.dp)), color = SurfaceCharcoal) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(text = selectedSongForTrim?.title ?: "Escolha uma faixa...", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Gold)
                            }
                        }
                        DropdownMenu(expanded = songDropdownExpanded, onDismissRequest = { songDropdownExpanded = false }, modifier = Modifier.fillMaxWidth(0.8f).background(CardBackground)) {
                            allSongs.forEach { song ->
                                DropdownMenuItem(text = { Text(song.title, color = TextPrimary, fontSize = 13.sp) }, onClick = { selectedSongForTrim = song; songDropdownExpanded = false })
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(value = startSecStr, onValueChange = { startSecStr = it }, label = { Text("Início (seg)", color = TextSecondary) }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = endSecStr, onValueChange = { endSecStr = it }, label = { Text("Fim (seg)", color = TextSecondary) }, modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val song = selectedSongForTrim
                        val startMs = (startSecStr.toLongOrNull() ?: 0L) * 1000L
                        val endMs = (endSecStr.toLongOrNull() ?: 30L) * 1000L
                        if (song != null && endMs > startMs) {
                            toolsViewModel.trimAudio(song, startMs, endMs)
                            showTrimDialog = false
                        }
                    },
                    enabled = selectedSongForTrim != null,
                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black)
                ) { Text("Cortar Áudio", fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showTrimDialog = false }) { Text("Cancelar", color = TextSecondary) } },
            containerColor = CardBackground,
            shape = RoundedCornerShape(20.dp)
        )
    }

    if (showExtractDialog) {
        AlertDialog(
            onDismissRequest = {
                if (uiState !is AudioToolsUiState.Loading) {
                    showExtractDialog = false
                    selectedVideoUri = null
                    selectedVideoName = null
                    toolsViewModel.clearState()
                }
            },
            title = { Text("Extrator de Áudio", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Selecione um vídeo (MP4, MKV..) para extrair a trilha sonora:", color = TextSecondary, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { videoPickerLauncher.launch(arrayOf("video/*")) }.border(0.5.dp, Gold, RoundedCornerShape(12.dp)), color = SurfaceCharcoal) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Movie, contentDescription = null, tint = Gold)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(text = selectedVideoName ?: "Escolher vídeo...", color = if (selectedVideoUri != null) TextPrimary else TextSecondary, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Icon(Icons.Default.FolderOpen, contentDescription = null, tint = if (selectedVideoUri != null) Gold else TextSecondary)
                        }
                    }
                    if (uiState is AudioToolsUiState.Loading) {
                        Spacer(modifier = Modifier.height(14.dp))
                        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp)), color = Gold)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { selectedVideoUri?.let { toolsViewModel.extractAudio(it) } },
                    enabled = selectedVideoUri != null && uiState !is AudioToolsUiState.Loading,
                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black)
                ) { Text("Extrair Áudio", fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showExtractDialog = false }) { Text("Cancelar", color = TextSecondary) } },
            containerColor = CardBackground,
            shape = RoundedCornerShape(20.dp)
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(Background).padding(bottom = 120.dp)) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(4.dp, 22.dp).clip(RoundedCornerShape(2.dp)).background(GoldGradient))
                Spacer(modifier = Modifier.width(10.dp))
                Text(text = "Ferramentas de Áudio", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 22.sp), color = TextPrimary)
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(toolsList) { tool ->
                Surface(
                    modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(20.dp)).border(0.5.dp, GoldMuted, RoundedCornerShape(20.dp)).clickable {
                        when {
                            tool.title.startsWith("Equalizador") -> onNavigateToEqualizer()
                            tool.title.startsWith("Editor de Tags") -> onNavigateToTagEditor()
                            tool.title.startsWith("Corta") -> showTrimDialog = true
                            tool.title.startsWith("Extrator") -> { showExtractDialog = true; toolsViewModel.clearState() }
                        }
                    },
                    color = CardBackground
                ) {
                    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(SurfaceCharcoal, Color(0xFF151515)))).padding(14.dp)) {
                        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                            Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(tool.color.copy(alpha = 0.2f)).border(0.5.dp, tool.color, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                                Icon(imageVector = tool.icon, contentDescription = null, tint = tool.color, modifier = Modifier.size(24.dp))
                            }
                            Column {
                                Text(text = tool.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp), color = TextPrimary)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(text = tool.description, fontSize = 11.sp, color = TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }
}
