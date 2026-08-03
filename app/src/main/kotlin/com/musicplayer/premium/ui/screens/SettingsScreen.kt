package com.musicplayer.premium.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.musicplayer.premium.core.domain.repository.ThemeMode
import com.musicplayer.premium.ui.components.SectionHeader
import com.musicplayer.premium.core.ui.theme.*
import com.musicplayer.premium.viewmodel.SettingsViewModel
import java.io.File

data class ColorOption(val name: String, val hex: String, val color: Color)

@Composable
fun SettingsScreen(
    onNavigateToBackup: () -> Unit = {},
    onNavigateToTools: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val context = LocalContext.current

    var autoScanEnabled by remember { mutableStateOf(true) }

    var showThemeDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showRestartDialog by remember { mutableStateOf(false) }
    var showFolderDialog by remember { mutableStateOf(false) }
    var showCrossfadeDurationDialog by remember { mutableStateOf(false) }
    var showReplayGainDialog by remember { mutableStateOf(false) }

    val currentThemeMode by viewModel.themeMode.collectAsState()
    val isDynamicColors by viewModel.dynamicColors.collectAsState()
    val currentAccentHex by viewModel.accentColorHex.collectAsState()
    val currentScanFolders by viewModel.customScanFolders.collectAsState()
    val isHighResEnabled by viewModel.highResEnabled.collectAsState()
    val isCrossfadeEnabled by viewModel.crossfadeEnabled.collectAsState()
    val crossfadeDurationMs by viewModel.crossfadeDuration.collectAsState()
    val isVolumeNormalization by viewModel.volumeNormalization.collectAsState()
    val replayGainMode by viewModel.replayGainMode.collectAsState()

    // Folder picker using Storage Access Framework
    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        if (uri != null) {
            // Take persistable permission so the folder remains accessible
            val takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            context.contentResolver.takePersistableUriPermission(uri, takeFlags)
            // Decode path from URI and add it
            val docId = DocumentsContract.getTreeDocumentId(uri)
            val path = if (docId.startsWith("primary:")) {
                "/storage/emulated/0/" + docId.removePrefix("primary:")
            } else {
                // External SD card – store the raw URI string for later scanning
                uri.toString()
            }
            viewModel.addCustomFolder(path)
        }
    }

    val currentPlayerStyle by viewModel.playerStyle.collectAsState()
    val currentCoverStyle by viewModel.coverStyle.collectAsState()
    val currentButtonStyle by viewModel.buttonStyle.collectAsState()

    val accentColors = listOf(
        ColorOption("Ouro Fosco", "#C5A059", Color(0xFFC5A059)),
        ColorOption("Bordô Imperial", "#7A2234", Color(0xFF7A2234)),
        ColorOption("Azul Cyber", "#1565C0", Color(0xFF1565C0)),
        ColorOption("Verde Esmeralda", "#2E7D32", Color(0xFF2E7D32)),
        ColorOption("Violeta Neon", "#8E24AA", Color(0xFF8E24AA)),
        ColorOption("Laranja Sunset", "#FF5722", Color(0xFFFF5722)),
        ColorOption("Vermelho Carmim", "#D32F2F", Color(0xFFD32F2F)),
        ColorOption("Ciano Teal", "#00BFA5", Color(0xFF00BFA5))
    )

    // Modal para Personalização de Tema & Cores
    if (showAboutDialog) {
        AboutInstitutionDialog(onDismiss = { showAboutDialog = false })
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = {
                Text("Personalizar Aparência do Pulse+", color = TextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Paleta de Cores de Destaque:", fontSize = 12.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.height(10.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(accentColors) { option ->
                            val isSelected = currentAccentHex == option.hex
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable {
                                    viewModel.setAccentColor(option.hex)
                                }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(option.color)
                                        .border(if (isSelected) 2.dp else 0.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(option.name, fontSize = 10.sp, color = if (isSelected) Gold else TextSecondary)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text("Estilo de Fundo:", fontSize = 12.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = currentThemeMode == ThemeMode.DARK,
                                onClick = { viewModel.setThemeMode(ThemeMode.DARK) },
                                label = { Text("Preto OLED", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black, containerColor = SurfaceCharcoal, labelColor = TextPrimary),
                                shape = RoundedCornerShape(14.dp)
                            )
                        }
                        item {
                            FilterChip(
                                selected = currentThemeMode == ThemeMode.AMOLED,
                                onClick = { viewModel.setThemeMode(ThemeMode.AMOLED) },
                                label = { Text("Puro OLED (True Black)", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black, containerColor = SurfaceCharcoal, labelColor = TextPrimary),
                                shape = RoundedCornerShape(14.dp)
                            )
                        }
                        item {
                            FilterChip(
                                selected = currentThemeMode == ThemeMode.MIDNIGHT,
                                onClick = { viewModel.setThemeMode(ThemeMode.MIDNIGHT) },
                                label = { Text("Midnight Blue", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black, containerColor = SurfaceCharcoal, labelColor = TextPrimary),
                                shape = RoundedCornerShape(14.dp)
                            )
                        }
                        item {
                            FilterChip(
                                selected = currentThemeMode == ThemeMode.LIGHT,
                                onClick = { viewModel.setThemeMode(ThemeMode.LIGHT) },
                                label = { Text("Modo Claro", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black, containerColor = SurfaceCharcoal, labelColor = TextPrimary),
                                shape = RoundedCornerShape(14.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Estilo do Player:", fontSize = 12.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = currentPlayerStyle == PlayerStyleOption.TRADITIONAL_BAR,
                                onClick = { viewModel.setPlayerStyle(PlayerStyleOption.TRADITIONAL_BAR) },
                                label = { Text("Barra Tradicional", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black, containerColor = SurfaceCharcoal, labelColor = TextPrimary),
                                shape = RoundedCornerShape(14.dp)
                            )
                        }
                        item {
                            FilterChip(
                                selected = currentPlayerStyle == PlayerStyleOption.CIRCULAR_BAR,
                                onClick = { viewModel.setPlayerStyle(PlayerStyleOption.CIRCULAR_BAR) },
                                label = { Text("Barra Circular", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black, containerColor = SurfaceCharcoal, labelColor = TextPrimary),
                                shape = RoundedCornerShape(14.dp)
                            )
                        }
                        item {
                            FilterChip(
                                selected = currentPlayerStyle == PlayerStyleOption.MINIMAL,
                                onClick = { viewModel.setPlayerStyle(PlayerStyleOption.MINIMAL) },
                                label = { Text("Minimalista", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black, containerColor = SurfaceCharcoal, labelColor = TextPrimary),
                                shape = RoundedCornerShape(14.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Estilo da Capa de Álbum:", fontSize = 12.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = currentCoverStyle == CoverStyleOption.ROUNDED,
                                onClick = { viewModel.setCoverStyle(CoverStyleOption.ROUNDED) },
                                label = { Text("Cantos Arredondados", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black, containerColor = SurfaceCharcoal, labelColor = TextPrimary),
                                shape = RoundedCornerShape(14.dp)
                            )
                        }
                        item {
                            FilterChip(
                                selected = currentCoverStyle == CoverStyleOption.SQUARE,
                                onClick = { viewModel.setCoverStyle(CoverStyleOption.SQUARE) },
                                label = { Text("Quadrada", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black, containerColor = SurfaceCharcoal, labelColor = TextPrimary),
                                shape = RoundedCornerShape(14.dp)
                            )
                        }
                        item {
                            FilterChip(
                                selected = currentCoverStyle == CoverStyleOption.SHADOWED,
                                onClick = { viewModel.setCoverStyle(CoverStyleOption.SHADOWED) },
                                label = { Text("Com Sombra", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black, containerColor = SurfaceCharcoal, labelColor = TextPrimary),
                                shape = RoundedCornerShape(14.dp)
                            )
                        }
                        item {
                            FilterChip(
                                selected = currentCoverStyle == CoverStyleOption.GLASS,
                                onClick = { viewModel.setCoverStyle(CoverStyleOption.GLASS) },
                                label = { Text("Efeito Vidro", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black, containerColor = SurfaceCharcoal, labelColor = TextPrimary),
                                shape = RoundedCornerShape(14.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Estilo dos Botões:", fontSize = 12.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = currentButtonStyle == ButtonStyleOption.MATERIAL,
                                onClick = { viewModel.setButtonStyle(ButtonStyleOption.MATERIAL) },
                                label = { Text("Material Premium", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black, containerColor = SurfaceCharcoal, labelColor = TextPrimary),
                                shape = RoundedCornerShape(14.dp)
                            )
                        }
                        item {
                            FilterChip(
                                selected = currentButtonStyle == ButtonStyleOption.NEON,
                                onClick = { viewModel.setButtonStyle(ButtonStyleOption.NEON) },
                                label = { Text("Neon Glow", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black, containerColor = SurfaceCharcoal, labelColor = TextPrimary),
                                shape = RoundedCornerShape(14.dp)
                            )
                        }
                        item {
                            FilterChip(
                                selected = currentButtonStyle == ButtonStyleOption.MINIMAL,
                                onClick = { viewModel.setButtonStyle(ButtonStyleOption.MINIMAL) },
                                label = { Text("Minimalista", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = Color.Black, containerColor = SurfaceCharcoal, labelColor = TextPrimary),
                                shape = RoundedCornerShape(14.dp)
                            )
                        }
                    }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Cores Dinâmicas (Material You)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                Text("Adaptar tema às cores do papel de parede Android 12+", fontSize = 11.sp, color = TextSecondary)
                            }
                            Switch(
                                checked = isDynamicColors,
                                onCheckedChange = { viewModel.setDynamicColors(it) },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showThemeDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black)
                ) {
                    Text("Concluído", fontWeight = FontWeight.Bold)
                }
            },
            containerColor = CardBackground,
            shape = RoundedCornerShape(22.dp)
        )
    }

    // Modal "Reiniciar Agora"
    if (showRestartDialog) {
        AlertDialog(
            onDismissRequest = { showRestartDialog = false },
            title = {
                Text("Reiniciar Agora", color = TextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    text = "As preferências de aparência e paleta de cores foram salvas com sucesso. Clique em OK para reiniciar o Pulse+ e aplicar a nova identidade visual.",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRestartDialog = false
                        try {
                            val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
                            val componentName = intent?.component
                            val mainIntent = Intent.makeRestartActivityTask(componentName)
                            context.startActivity(mainIntent)
                            Runtime.getRuntime().exit(0)
                        } catch (_: Exception) { }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black)
                ) {
                    Text("OK", fontWeight = FontWeight.Bold)
                }
            },
            containerColor = CardBackground,
            shape = RoundedCornerShape(22.dp)
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Background),
        contentPadding = PaddingValues(start = 0.dp, top = 0.dp, end = 0.dp, bottom = 120.dp)
    ) {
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
                        text = "Configurações Premium",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        ),
                        color = TextPrimary
                    )
                }
            }
        }

        // Categoria 1: Motor de Áudio Hi-Res
        item {
            SectionHeader(title = "Motor de Áudio & Qualidade", actionText = null)
            CardGroup {
                SettingsSwitchRow(
                    icon = Icons.Default.HighQuality,
                    title = "Áudio de Alta Fidelidade (Hi-Res)",
                    subtitle = if (isHighResEnabled) "Decodificação sem perdas em alta resolução" else "Conversão para qualidade padrão (16-bit 44.1kHz)",
                    checked = isHighResEnabled,
                    onCheckedChange = { viewModel.setHighResEnabled(it) }
                )

                HorizontalDivider(color = GoldMuted, thickness = 0.5.dp)

                SettingsSwitchRow(
                    icon = Icons.Default.GraphicEq,
                    title = "Crossfade Suave entre Faixas",
                    subtitle = if (isCrossfadeEnabled) "Transição gradual de ${crossfadeDurationMs / 1000}s entre músicas" else "Transição direta entre músicas",
                    checked = isCrossfadeEnabled,
                    onCheckedChange = { viewModel.setCrossfadeEnabled(it) }
                )

                if (isCrossfadeEnabled) {
                    HorizontalDivider(color = GoldMuted, thickness = 0.5.dp)
                    SettingsClickRow(
                        icon = Icons.Default.Timer,
                        title = "Duração do Crossfade",
                        subtitle = "${crossfadeDurationMs / 1000} segundos (2s, 4s, 6s, 8s, 10s)",
                        onClick = { showCrossfadeDurationDialog = true }
                    )
                    if (showCrossfadeDurationDialog) {
                        AlertDialog(
                            onDismissRequest = { showCrossfadeDurationDialog = false },
                            title = { Text("Duração do Crossfade", color = TextPrimary, fontWeight = FontWeight.Bold) },
                            text = {
                                Column {
                                    listOf(2000, 4000, 6000, 8000, 10000).forEach { duration ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (crossfadeDurationMs == duration) GoldMuted else Color.Transparent)
                                                .clickable {
                                                    viewModel.setCrossfadeDuration(duration)
                                                    showCrossfadeDurationDialog = false
                                                }
                                                .padding(14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("${duration / 1000} segundos", color = if (crossfadeDurationMs == duration) Gold else TextPrimary, fontWeight = FontWeight.Bold)
                                            if (crossfadeDurationMs == duration) {
                                                Icon(Icons.Default.Check, contentDescription = null, tint = Gold, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            },
                            confirmButton = {
                                TextButton(onClick = { showCrossfadeDurationDialog = false }) {
                                    Text("Fechar", color = TextSecondary)
                                }
                            },
                            containerColor = CardBackground,
                            shape = RoundedCornerShape(22.dp)
                        )
                    }
                }

                HorizontalDivider(color = GoldMuted, thickness = 0.5.dp)

                SettingsSwitchRow(
                    icon = Icons.Default.VolumeUp,
                    title = "Normalização de Volume (ReplayGain)",
                    subtitle = if (isVolumeNormalization) "Volume normalizado usando ReplayGain" else "Volume original dos arquivos (sem ajuste)",
                    checked = isVolumeNormalization,
                    onCheckedChange = { viewModel.setVolumeNormalization(it) }
                )

                if (isVolumeNormalization) {
                    HorizontalDivider(color = GoldMuted, thickness = 0.5.dp)
                    SettingsClickRow(
                        icon = Icons.Default.Equalizer,
                        title = "Modo de Normalização",
                        subtitle = when (replayGainMode) {
                            com.musicplayer.premium.core.domain.repository.ReplayGainMode.TRACK -> "Por faixa: volume igual em todas as músicas"
                            com.musicplayer.premium.core.domain.repository.ReplayGainMode.ALBUM -> "Por álbum: preserva diferenças entre faixas de um álbum"
                            else -> "Desativado"
                        },
                        onClick = { showReplayGainDialog = true }
                    )
                    if (showReplayGainDialog) {
                        AlertDialog(
                            onDismissRequest = { showReplayGainDialog = false },
                            title = { Text("Modo de Normalização", color = TextPrimary, fontWeight = FontWeight.Bold) },
                            text = {
                                Column {
                                    com.musicplayer.premium.core.domain.repository.ReplayGainMode.entries.forEach { mode ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (replayGainMode == mode) GoldMuted else Color.Transparent)
                                                .clickable {
                                                    viewModel.setReplayGainMode(mode)
                                                    showReplayGainDialog = false
                                                }
                                                .padding(14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                when (mode) {
                                                    com.musicplayer.premium.core.domain.repository.ReplayGainMode.TRACK -> "Por Faixa (ReplayGain Track)"
                                                    com.musicplayer.premium.core.domain.repository.ReplayGainMode.ALBUM -> "Por Álbum (ReplayGain Album)"
                                                    com.musicplayer.premium.core.domain.repository.ReplayGainMode.OFF -> "Desativado"
                                                },
                                                color = if (replayGainMode == mode) Gold else TextPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (replayGainMode == mode) {
                                                Icon(Icons.Default.Check, contentDescription = null, tint = Gold, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            },
                            confirmButton = {
                                TextButton(onClick = { showReplayGainDialog = false }) {
                                    Text("Fechar", color = TextSecondary)
                                }
                            },
                            containerColor = CardBackground,
                            shape = RoundedCornerShape(22.dp)
                        )
                    }
                }
            }
        }

        // Categoria 2: Biblioteca & Scanner
        item {
            Spacer(modifier = Modifier.height(12.dp))
            SectionHeader(title = "Biblioteca & Escaneamento", actionText = null)
            CardGroup {
                SettingsSwitchRow(
                    icon = Icons.Default.FolderZip,
                    title = "Escaneamento Automático de Mídia",
                    subtitle = "Detectar novos arquivos de áudio ao iniciar o app",
                    checked = autoScanEnabled,
                    onCheckedChange = { autoScanEnabled = it }
                )

                HorizontalDivider(color = GoldMuted, thickness = 0.5.dp)

                SettingsClickRow(
                    icon = Icons.Default.Refresh,
                    title = "Forçar Re-Indexação Completa",
                    subtitle = "Recarregar todos os metadados de tags ID3 e capas",
                    onClick = { }
                )

                HorizontalDivider(color = GoldMuted, thickness = 0.5.dp)

                SettingsClickRow(
                    icon = Icons.Default.FolderSpecial,
                    title = "Pastas Selecionadas para Busca",
                    subtitle = "Gerenciar diretórios incluídos ou ignorados",
                    onClick = { showFolderDialog = !showFolderDialog }
                )

                if (showFolderDialog) {
                    Spacer(modifier = Modifier.height(8.dp))
                    FolderManagementSection(
                        folders = currentScanFolders,
                        onAddFolder = { folderPickerLauncher.launch(null) },
                        onRemoveFolder = { path -> viewModel.removeCustomFolder(path) }
                    )
                }
            }
        }

        // Categoria 3: Backup & Sistema
        item {
            Spacer(modifier = Modifier.height(12.dp))
            SectionHeader(title = "Backup & Personalização", actionText = null)
            CardGroup {
                SettingsClickRow(
                    icon = Icons.Default.Backup,
                    title = "Backup da Biblioteca & Playlists",
                    subtitle = "Exportar ou restaurar arquivo criptografado de dados",
                    onClick = onNavigateToBackup
                )

                HorizontalDivider(color = GoldMuted, thickness = 0.5.dp)

                SettingsClickRow(
                    icon = Icons.Default.Palette,
                    title = "Aparência & Tema Dourado",
                    subtitle = "Ajustar paleta de cores preto profundo e ouro fosco",
                    onClick = { showThemeDialog = true }
                )
            }
        }

        // Categoria 5: Ferramentas
        item {
            Spacer(modifier = Modifier.height(12.dp))
            SectionHeader(title = "Ferramentas Avançadas", actionText = null)
            CardGroup {
                SettingsClickRow(
                    icon = Icons.Default.Tune,
                    title = "Ferramentas de Áudio",
                    subtitle = "Cortar, extrair e transcrever áudio",
                    onClick = onNavigateToTools
                )
            }
        }

        // Categoria Institucional 
        item {
            Spacer(modifier = Modifier.height(12.dp))
            SectionHeader(title = "Sobre o App", actionText = null)
            CardGroup {
                SettingsClickRow(
                    icon = Icons.Default.Info,
                    title = "Sobre o Pulse+",
                    subtitle = "Informações institucionais, arquitetura e estatísticas.",
                    onClick = { showAboutDialog = true }
                )
            }
        }
    }
}

@Composable
fun CardGroup(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(20.dp))
            .border(0.5.dp, GoldMuted, RoundedCornerShape(20.dp)),
        color = CardBackground
    ) {
        Column(content = content)
    }
}

@Composable
fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(SurfaceCharcoal)
                .border(0.5.dp, GoldMuted, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Gold, modifier = Modifier.size(20.dp))
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
            Text(subtitle, fontSize = 12.sp, color = TextSecondary)
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = Gold,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = SurfaceCharcoal
            )
        )
    }
}

@Composable
fun SettingsClickRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(SurfaceCharcoal)
                .border(0.5.dp, GoldMuted, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Gold, modifier = Modifier.size(20.dp))
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
            Text(subtitle, fontSize = 12.sp, color = TextSecondary)
        }

        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
    }
}

@Composable
fun FolderManagementSection(
    folders: List<String>,
    onAddFolder: () -> Unit,
    onRemoveFolder: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceCharcoal)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Pastas Adicionadas (${folders.size})",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            TextButton(onClick = onAddFolder) {
                Icon(Icons.Default.CreateNewFolder, contentDescription = null, tint = Gold, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Adicionar Pasta", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (folders.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.FolderOpen, contentDescription = null, tint = TextMuted, modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Nenhuma pasta personalizada adicionada.\nToque em \"Adicionar Pasta\" para escolher.",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            folders.forEach { folderPath ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CardBackground)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Folder,
                        contentDescription = null,
                        tint = Gold,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = folderPath,
                        fontSize = 11.sp,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { onRemoveFolder(folderPath) },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Remover pasta",
                            tint = Color(0xFFE53935),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            "As músicas nestas pastas serão incluídas na próxima verificação.",
            fontSize = 10.sp,
            color = TextMuted
        )
    }
}
