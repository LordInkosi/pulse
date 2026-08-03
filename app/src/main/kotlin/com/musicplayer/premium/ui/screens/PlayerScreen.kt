package com.musicplayer.premium.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.musicplayer.premium.core.domain.model.Song
import com.musicplayer.premium.core.media.player.PlaybackState
import com.musicplayer.premium.core.media.player.RepeatMode

import com.musicplayer.premium.core.ui.theme.*
import com.musicplayer.premium.viewmodel.PlayerViewModel

fun formatMs(ms: Long): String {
    if (ms <= 0L) return "0:00"
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%d:%02d", minutes, seconds)
}

@Composable
fun PlayerScreen(
    onBackClick: () -> Unit = {},
    onNavigateToEqualizer: () -> Unit = {},
    viewModel: PlayerViewModel = hiltViewModel()
) {
    val playerState by viewModel.playerState.collectAsState()
    val isPlaying = playerState.playbackState == PlaybackState.PLAYING

    val song = playerState.currentSong
    val title = song?.title ?: "Nenhuma música selecionada"
    val artist = song?.artist ?: "Selecione uma faixa na biblioteca"
    val album = song?.album ?: "Sua Biblioteca"
    val formatName = song?.format?.name ?: "AUDIO"

    val durationMs = if ((song?.durationMs ?: 0L) > 0L) song!!.durationMs else playerState.duration
    val currentPositionMs = playerState.currentPosition

    var isFavorite by remember { mutableStateOf(song?.isFavorite ?: false) }
    var isSeeking by remember { mutableStateOf(false) }
    var seekPosition by remember { mutableFloatStateOf(0f) }

    var showQueueModal by remember { mutableStateOf(false) }
    var showTimerModal by remember { mutableStateOf(false) }

    val sliderPosition = if (isSeeking) seekPosition else {
        if (durationMs > 0L) (currentPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Wine.copy(alpha = 0.5f), SurfaceCharcoal, Background)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Barra Superior (Voltar, Título da Tela, Mais opções)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(SurfaceCharcoal)
                        .border(0.5.dp, GoldMuted, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Recolher Player",
                        tint = TextPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "REPRODUZINDO AGORA",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Gold,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        text = album,
                        fontSize = 12.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = { },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(SurfaceCharcoal)
                        .border(0.5.dp, GoldMuted, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Opções",
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 2. Capa Grande com Efeito de Brilho, Sombra ou Vidro dependendo da preferência
            val coverStyle = PulseTheme.componentStyles.coverStyle
            val coverShape = when (coverStyle) {
                CoverStyleOption.SQUARE -> RoundedCornerShape(4.dp)
                CoverStyleOption.ROUNDED -> RoundedCornerShape(28.dp)
                CoverStyleOption.SHADOWED -> RoundedCornerShape(20.dp)
                CoverStyleOption.GLASS -> RoundedCornerShape(24.dp)
            }

            val coverBoxModifier = when (coverStyle) {
                CoverStyleOption.SHADOWED -> Modifier
                    .size(290.dp)
                    .shadow(32.dp, coverShape, spotColor = Gold.copy(alpha = 0.5f))
                    .clip(coverShape)
                    .border(1.dp, Gold, coverShape)
                CoverStyleOption.GLASS -> Modifier
                    .size(290.dp)
                    .background(Color.White.copy(alpha = 0.08f), coverShape)
                    .clip(coverShape)
                    .border(1.5.dp, Gold.copy(alpha = 0.5f), coverShape)
                CoverStyleOption.SQUARE -> Modifier
                    .size(290.dp)
                    .clip(coverShape)
                    .border(1.5.dp, Gold, coverShape)
                else -> Modifier
                    .size(290.dp)
                    .shadow(24.dp, coverShape, spotColor = Gold.copy(alpha = 0.3f))
                    .clip(coverShape)
                    .border(1.dp, Gold.copy(alpha = 0.4f), coverShape)
            }

            Box(
                modifier = coverBoxModifier,
                contentAlignment = Alignment.Center
            ) {
                com.musicplayer.premium.core.ui.components.PulseCoverImage(
                    coverArtPath = song?.coverArtPath,
                    modifier = Modifier.fillMaxSize(),
                    iconSize = 80.dp
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                ) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.75f),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(0.5.dp, Gold)
                    ) {
                        Text(
                            text = "$formatName • HI-RES AUDIO",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Gold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 3. Informações da Faixa & Botão Favoritar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        ),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = artist,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Gold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = { isFavorite = !isFavorite }
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favoritar",
                        tint = if (isFavorite) Gold else TextSecondary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 4. Barra de Progresso Personalizada (Tradicional, Circular ou Minimalista)
            val playerStyle = PulseTheme.componentStyles.playerStyle
            if (playerStyle == PlayerStyleOption.MINIMAL) {
                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    LinearProgressIndicator(
                        progress = { sliderPosition.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                        color = Gold,
                        trackColor = Color.White.copy(alpha = 0.1f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = formatMs(currentPositionMs), fontSize = 11.sp, color = TextSecondary)
                        Text(text = formatMs(durationMs), fontSize = 11.sp, color = TextSecondary)
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Slider(
                        value = sliderPosition,
                        onValueChange = {
                            isSeeking = true
                            seekPosition = it
                        },
                        onValueChangeFinished = {
                            isSeeking = false
                            if (durationMs > 0L) {
                                viewModel.seekTo((seekPosition * durationMs).toLong())
                            }
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = Gold,
                            activeTrackColor = Gold,
                            inactiveTrackColor = Color.White.copy(alpha = 0.15f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = formatMs(currentPositionMs), fontSize = 12.sp, color = if (playerStyle == PlayerStyleOption.CIRCULAR_BAR) Gold else TextSecondary, fontWeight = if (playerStyle == PlayerStyleOption.CIRCULAR_BAR) FontWeight.Bold else FontWeight.Normal)
                        Text(text = formatMs(durationMs), fontSize = 12.sp, color = TextSecondary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 5. Controles de Reprodução Principais com Estilo de Botão Personalizado
            val buttonStyle = PulseTheme.componentStyles.buttonStyle
            val playButtonModifier = when (buttonStyle) {
                ButtonStyleOption.NEON -> Modifier
                    .size(72.dp)
                    .border(2.5.dp, Gold, CircleShape)
                    .background(Color.Black.copy(alpha = 0.8f), CircleShape)
                ButtonStyleOption.MINIMAL -> Modifier
                    .size(72.dp)
                    .background(GoldMuted, CircleShape)
                else -> Modifier
                    .size(72.dp)
                    .shadow(16.dp, CircleShape, spotColor = Gold)
                    .background(GoldGradient, CircleShape)
            }
            val playIconTint = if (buttonStyle == ButtonStyleOption.NEON || buttonStyle == ButtonStyleOption.MINIMAL) Gold else Color.Black

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.toggleShuffle() }) {
                    Icon(
                        imageVector = Icons.Default.Shuffle,
                        contentDescription = "Aleatório",
                        tint = if (playerState.shuffleMode) Gold else TextSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                }

                IconButton(
                    onClick = { viewModel.skipToPrevious() },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "Anterior",
                        tint = TextPrimary,
                        modifier = Modifier.size(36.dp)
                    )
                }

                // Botão Play/Pause Principal
                IconButton(
                    onClick = { viewModel.togglePlayPause() },
                    modifier = playButtonModifier
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = playIconTint,
                        modifier = Modifier.size(40.dp)
                    )
                }

                IconButton(
                    onClick = { viewModel.skipToNext() },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Próxima",
                        tint = TextPrimary,
                        modifier = Modifier.size(36.dp)
                    )
                }

                IconButton(onClick = { viewModel.toggleRepeat() }) {
                    Icon(
                        imageVector = if (playerState.repeatMode == RepeatMode.ONE) Icons.Default.RepeatOne else Icons.Default.Repeat,
                        contentDescription = "Repetir",
                        tint = if (playerState.repeatMode != RepeatMode.NONE) Gold else TextSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 6. Barra Inferior de Ferramentas (Equalizador, Fila, Sleep Timer)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(SurfaceCharcoal)
                    .border(0.5.dp, GoldMuted, RoundedCornerShape(20.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.clickable(onClick = onNavigateToEqualizer),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Tune, contentDescription = null, tint = Gold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Equalizador", fontSize = 12.sp, color = TextPrimary, fontWeight = FontWeight.Bold)
                }

                Box(modifier = Modifier.size(1.dp, 16.dp).background(Color.White.copy(alpha = 0.2f)))

                Row(
                    modifier = Modifier.clickable { showQueueModal = true },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.QueueMusic, contentDescription = null, tint = Gold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Fila (${playerState.queue.size})", fontSize = 12.sp, color = TextPrimary, fontWeight = FontWeight.Bold)
                }

                Box(modifier = Modifier.size(1.dp, 16.dp).background(Color.White.copy(alpha = 0.2f)))

                Row(
                    modifier = Modifier.clickable { showTimerModal = true },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Timer, contentDescription = null, tint = Gold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = if (playerState.isSleepTimerActive) "Timer ON" else "Timer", fontSize = 12.sp, color = if (playerState.isSleepTimerActive) Gold else TextPrimary, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Modal da Fila de Reprodução
        if (showQueueModal) {
            AlertDialog(
                onDismissRequest = { showQueueModal = false },
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.QueueMusic, contentDescription = null, tint = Gold, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Fila de Reprodução", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("${playerState.queue.size} faixas na fila", color = TextSecondary, fontSize = 11.sp)
                            }
                        }
                        if (playerState.queue.isNotEmpty()) {
                            TextButton(onClick = { viewModel.clearQueue() }) {
                                Text("Limpar", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                },
                text = {
                    if (playerState.queue.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(140.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("A fila de reprodução está vazia.", color = TextSecondary, fontSize = 13.sp)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            itemsIndexed(playerState.queue) { index: Int, queueSong: Song ->
                                val isCurrentSong = index == playerState.currentQueueIndex || queueSong.id == song?.id
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isCurrentSong) GoldMuted else SurfaceCharcoal)
                                        .border(0.5.dp, if (isCurrentSong) Gold else GoldMuted, RoundedCornerShape(12.dp))
                                        .clickable { viewModel.playQueueIndex(index) }
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        com.musicplayer.premium.core.ui.components.PulseCoverImage(coverArtPath = queueSong.coverArtPath, modifier = Modifier.fillMaxSize(), iconSize = 18.dp)
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = queueSong.title,
                                            color = if (isCurrentSong) Gold else TextPrimary,
                                            fontWeight = if (isCurrentSong) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 13.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = queueSong.artist,
                                            color = TextSecondary,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (index > 0) {
                                        IconButton(
                                            onClick = { viewModel.moveInQueue(index, index - 1) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Subir", tint = TextSecondary, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    if (index < playerState.queue.size - 1) {
                                        IconButton(
                                            onClick = { viewModel.moveInQueue(index, index + 1) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Descer", tint = TextSecondary, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    IconButton(
                                        onClick = { viewModel.removeFromQueue(index) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Remover", tint = Color(0xFFE53935), modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showQueueModal = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black)
                    ) {
                        Text("Fechar", fontWeight = FontWeight.Bold)
                    }
                },
                containerColor = CardBackground,
                shape = RoundedCornerShape(22.dp)
            )
        }

        // Modal do Sleep Timer
        if (showTimerModal) {
            val timerOptions = listOf(15, 30, 45, 60, 90)
            AlertDialog(
                onDismissRequest = { showTimerModal = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = Gold, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Timer de Desligamento", color = TextPrimary, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text("Desligar reprodução automaticamente após:", fontSize = 12.sp, color = TextSecondary)
                        Spacer(modifier = Modifier.height(12.dp))
                        timerOptions.forEach { minutes ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SurfaceCharcoal)
                                    .clickable {
                                        viewModel.startSleepTimer(minutes)
                                        showTimerModal = false
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("$minutes minutos", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                        if (playerState.isSleepTimerActive) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    viewModel.cancelSleepTimer()
                                    showTimerModal = false
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935), contentColor = Color.White)
                            ) {
                                Text("Cancelar Timer Ativo", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showTimerModal = false }) {
                        Text("Fechar", color = TextSecondary)
                    }
                },
                containerColor = CardBackground,
                shape = RoundedCornerShape(22.dp)
            )
        }
    }
}
