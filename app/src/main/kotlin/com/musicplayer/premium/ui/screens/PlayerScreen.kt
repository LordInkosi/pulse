package com.musicplayer.premium.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import com.musicplayer.premium.core.domain.model.Song
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(
    onBackClick: () -> Unit = {},
    onNavigateToEqualizer: () -> Unit = {},
    viewModel: PlayerViewModel = hiltViewModel()
) {
    // 1. Single Source of Truth decoupled (State & Progression logic isolated)
    val playerState by viewModel.playerState.collectAsState()
    val currentPositionMs by viewModel.currentPosition.collectAsState()
    val isPlaying = playerState.playbackState == PlaybackState.PLAYING

    val song = playerState.currentSong
    val title = song?.title ?: "Nenhuma música selecionada"
    val artist = song?.artist ?: "Selecione uma faixa na biblioteca"
    val formatName = song?.format?.name ?: "AUDIO"

    val durationMs = if ((song?.durationMs ?: 0L) > 0L) song!!.durationMs else playerState.duration

    var isFavorite by remember(song?.id) { mutableStateOf(song?.isFavorite ?: false) }
    var isSeeking by remember { mutableStateOf(false) }
    var seekPosition by remember { mutableFloatStateOf(0f) }

    var showQueueModal by remember { mutableStateOf(false) }
    var showTimerModal by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()
    val horizontalOffset = remember { Animatable(0f) }
    val verticalOffset = remember { Animatable(0f) }

    val sliderPosition = if (isSeeking) seekPosition else {
        if (durationMs > 0L) (currentPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .offset { IntOffset(0, verticalOffset.value.roundToInt()) }
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragEnd = {
                        if (verticalOffset.value > 300f) {
                            onBackClick() // Minimize player
                        }
                        coroutineScope.launch {
                            verticalOffset.animateTo(0f, tween(300))
                        }
                    }
                ) { change, dragAmount ->
                    if (dragAmount > 0) { // Only allow dragging downwards
                        change.consume()
                        coroutineScope.launch {
                            verticalOffset.snapTo(verticalOffset.value + dragAmount)
                        }
                    }
                }
            }
            .background(PulseTheme.colors.background)
            .background(
                Brush.verticalGradient(
                    listOf(
                        PulseTheme.colors.secondaryAccent.copy(alpha = 0.5f),
                        PulseTheme.colors.surfaceCharcoal,
                        Color.Transparent
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = PulseSpacing.L, vertical = PulseSpacing.M),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Navigation Control
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(PulseShapes.Circle)
                        .background(PulseTheme.colors.surfaceCharcoal)
                        .border(0.5.dp, PulseTheme.colors.primaryAccent.copy(alpha = 0.3f), PulseShapes.Circle)
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Recolher Player",
                        tint = PulseTheme.colors.textPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "REPRODUZINDO AGORA",
                        style = PulseTypography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp),
                        color = PulseTheme.colors.primaryAccent
                    )
                    Text(
                        text = song?.album ?: "Sua Biblioteca",
                        style = PulseTypography.labelMedium,
                        color = PulseTheme.colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = { 
                        viewModel.resetPlayerSession() 
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(PulseShapes.Circle)
                        .background(PulseTheme.colors.surfaceCharcoal)
                        .border(0.5.dp, PulseTheme.colors.primaryAccent.copy(alpha = 0.3f), PulseShapes.Circle)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Fechar Player",
                        tint = PulseTheme.colors.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(PulseSpacing.M))

            // Adaptative Cover Art (Respects pure AspectRatio)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f) // Takes adaptable middle space gracefully
                    .padding(vertical = PulseSpacing.M)
                    .offset { IntOffset(horizontalOffset.value.roundToInt(), 0) }
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                val threshold = 150f
                                if (horizontalOffset.value < -threshold) {
                                    viewModel.skipToNext()
                                } else if (horizontalOffset.value > threshold) {
                                    viewModel.skipToPrevious()
                                }
                                coroutineScope.launch {
                                    horizontalOffset.animateTo(0f, tween(300))
                                }
                            }
                        ) { change, dragAmount ->
                            change.consume()
                            coroutineScope.launch {
                                horizontalOffset.snapTo(horizontalOffset.value + dragAmount)
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = song?.id,
                    transitionSpec = {
                        val isNext = horizontalOffset.value < 0
                        val direction = if (isNext) 1 else -1
                        (slideInHorizontally(
                            animationSpec = tween(400, easing = androidx.compose.animation.core.CubicBezierEasing(0.32f, 0.72f, 0f, 1f)),
                            initialOffsetX = { fullWidth -> direction * fullWidth }
                        ) + fadeIn(tween(400))).togetherWith(
                            slideOutHorizontally(
                                animationSpec = tween(400, easing = androidx.compose.animation.core.CubicBezierEasing(0.32f, 0.72f, 0f, 1f)),
                                targetOffsetX = { fullWidth -> -direction * fullWidth }
                            ) + fadeOut(tween(400))
                        )
                    },
                    modifier = Modifier.fillMaxWidth(0.9f).aspectRatio(1f)
                ) { targetSongId ->
                    val displaySong = if (targetSongId == song?.id) song else playerState.queue.find { it.id == targetSongId }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .shadow(32.dp, PulseShapes.LargeRounded, spotColor = PulseTheme.colors.primaryAccent.copy(alpha = 0.3f))
                            .clip(PulseShapes.LargeRounded)
                            .background(PulseTheme.colors.surfaceCharcoal)
                            .border(1.dp, PulseTheme.colors.primaryAccent.copy(alpha = 0.1f), PulseShapes.LargeRounded),
                        contentAlignment = Alignment.Center
                    ) {
                        com.musicplayer.premium.core.ui.components.PulseCoverImage(
                            coverArtPath = displaySong?.coverArtPath,
                            modifier = Modifier.fillMaxSize(), // It scales internally respecting geometry
                            iconSize = 80.dp
                        )

                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(PulseSpacing.S)
                        ) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.75f),
                                shape = PulseShapes.Rounded,
                                border = androidx.compose.foundation.BorderStroke(0.5.dp, PulseTheme.colors.primaryAccent)
                            ) {
                                Text(
                                    text = "${displaySong?.format?.name ?: "AUDIO"} • HI-RES AUDIO",
                                    style = PulseTypography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = PulseTheme.colors.primaryAccent,
                                    modifier = Modifier.padding(horizontal = PulseSpacing.S, vertical = PulseSpacing.XS)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(PulseSpacing.L))

            // Metadata & Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedContent(
                    targetState = song,
                    transitionSpec = {
                        val isNext = horizontalOffset.value < 0
                        val direction = if (isNext) 1 else -1
                        (slideInHorizontally(
                            animationSpec = tween(400, delayMillis = 50, easing = androidx.compose.animation.core.CubicBezierEasing(0.32f, 0.72f, 0f, 1f)),
                            initialOffsetX = { fullWidth -> direction * fullWidth }
                        ) + fadeIn(tween(400, delayMillis = 50))).togetherWith(
                            slideOutHorizontally(
                                animationSpec = tween(400, easing = androidx.compose.animation.core.CubicBezierEasing(0.32f, 0.72f, 0f, 1f)),
                                targetOffsetX = { fullWidth -> -direction * fullWidth }
                            ) + fadeOut(tween(400))
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) { displaySong ->
                    Column {
                        Text(
                            text = displaySong?.title ?: "Nenhuma música selecionada",
                            style = PulseTypography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = PulseTheme.colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(PulseSpacing.XS))
                        Text(
                            text = displaySong?.artist ?: "Selecione uma faixa na biblioteca",
                            style = PulseTypography.titleMedium,
                            color = PulseTheme.colors.primaryAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = { isFavorite = !isFavorite }
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favoritar",
                        tint = if (isFavorite) PulseTheme.colors.primaryAccent else PulseTheme.colors.textSecondary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(PulseSpacing.M))

            // Progression Control isolated decoupled from State refresh drops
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
                        thumbColor = PulseTheme.colors.primaryAccent,
                        activeTrackColor = PulseTheme.colors.primaryAccent,
                        inactiveTrackColor = PulseTheme.colors.textMuted.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = formatMs(currentPositionMs), style = PulseTypography.labelMedium, color = PulseTheme.colors.textSecondary)
                    Text(text = formatMs(durationMs), style = PulseTypography.labelMedium, color = PulseTheme.colors.textSecondary)
                }
            }

            Spacer(modifier = Modifier.height(PulseSpacing.M))

            // Standard Pulse Navigation Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.toggleShuffle() }) {
                    Icon(
                        imageVector = Icons.Default.Shuffle,
                        contentDescription = "Aleatório",
                        tint = if (playerState.shuffleMode) PulseTheme.colors.primaryAccent else PulseTheme.colors.textSecondary,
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
                        tint = PulseTheme.colors.textPrimary,
                        modifier = Modifier.size(36.dp)
                    )
                }

                // The Premium Pulse Action Play
                IconButton(
                    onClick = { viewModel.togglePlayPause() },
                    modifier = Modifier
                        .size(72.dp)
                        .shadow(16.dp, PulseShapes.Circle, spotColor = PulseTheme.colors.primaryAccent)
                        .background(PulseTheme.colors.primaryGradient, PulseShapes.Circle)
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = PulseTheme.colors.background, // Constrasta inversamente sobre o gradient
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
                        tint = PulseTheme.colors.textPrimary,
                        modifier = Modifier.size(36.dp)
                    )
                }

                IconButton(onClick = { viewModel.toggleRepeat() }) {
                    Icon(
                        imageVector = if (playerState.repeatMode == RepeatMode.ONE) Icons.Default.RepeatOne else Icons.Default.Repeat,
                        contentDescription = "Repetir",
                        tint = if (playerState.repeatMode != RepeatMode.NONE) PulseTheme.colors.primaryAccent else PulseTheme.colors.textSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(PulseSpacing.M))

            // Extra Utility Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(PulseShapes.ExtraLargeRounded)
                    .background(PulseTheme.colors.surfaceCharcoal)
                    .border(0.5.dp, PulseTheme.colors.primaryAccent.copy(alpha = 0.2f), PulseShapes.ExtraLargeRounded)
                    .padding(horizontal = PulseSpacing.M, vertical = PulseSpacing.S),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.clickable(onClick = onNavigateToEqualizer),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Tune, contentDescription = null, tint = PulseTheme.colors.primaryAccent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(PulseSpacing.XS))
                    Text(text = "Equalizador", style = PulseTypography.labelMedium, color = PulseTheme.colors.textPrimary, fontWeight = FontWeight.Bold)
                }

                Box(modifier = Modifier.size(1.dp, 16.dp).background(PulseTheme.colors.textMuted.copy(alpha = 0.2f)))

                Row(
                    modifier = Modifier.clickable { showQueueModal = true },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.QueueMusic, contentDescription = null, tint = PulseTheme.colors.primaryAccent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(PulseSpacing.XS))
                    Text(text = "Fila (${playerState.queue.size})", style = PulseTypography.labelMedium, color = PulseTheme.colors.textPrimary, fontWeight = FontWeight.Bold)
                }

                Box(modifier = Modifier.size(1.dp, 16.dp).background(PulseTheme.colors.textMuted.copy(alpha = 0.2f)))

                Row(
                    modifier = Modifier.clickable { showTimerModal = true },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Timer, contentDescription = null, tint = PulseTheme.colors.primaryAccent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(PulseSpacing.XS))
                    Text(text = if (playerState.isSleepTimerActive) "Timer ON" else "Timer", style = PulseTypography.labelMedium, color = if (playerState.isSleepTimerActive) PulseTheme.colors.primaryAccent else PulseTheme.colors.textPrimary, fontWeight = FontWeight.Bold)
                }
            }
        }

        // QUEUE MODAL VIEW 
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
                            Icon(Icons.Default.QueueMusic, contentDescription = null, tint = PulseTheme.colors.primaryAccent, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(PulseSpacing.S))
                            Column {
                                Text("Fila de Reprodução", color = PulseTheme.colors.textPrimary, fontWeight = FontWeight.Bold, style = PulseTypography.titleMedium)
                                Text("${playerState.queue.size} faixas na fila", color = PulseTheme.colors.textSecondary, style = PulseTypography.labelMedium)
                            }
                        }
                        if (playerState.queue.isNotEmpty()) {
                            TextButton(onClick = { viewModel.clearQueue() }) {
                                Text("Limpar", color = PulseTheme.colors.primaryAccent, style = PulseTypography.labelMedium, fontWeight = FontWeight.Bold)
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
                            Text("A fila de reprodução está vazia.", color = PulseTheme.colors.textSecondary, style = PulseTypography.bodySmall)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
                            verticalArrangement = Arrangement.spacedBy(PulseSpacing.S)
                        ) {
                            itemsIndexed(playerState.queue) { index: Int, queueSong: Song ->
                                val isCurrentSong = index == playerState.currentQueueIndex || queueSong.id == song?.id
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(PulseShapes.Rounded)
                                        .background(if (isCurrentSong) PulseTheme.colors.primaryAccent.copy(alpha = 0.1f) else PulseTheme.colors.surfaceCharcoal)
                                        .border(0.5.dp, if (isCurrentSong) PulseTheme.colors.primaryAccent else Color.Transparent, PulseShapes.Rounded)
                                        .clickable { viewModel.playQueueIndex(index) }
                                        .padding(PulseSpacing.S),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier.size(40.dp).clip(PulseShapes.Rounded),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        com.musicplayer.premium.core.ui.components.PulseCoverImage(coverArtPath = queueSong.coverArtPath, modifier = Modifier.fillMaxSize(), iconSize = 18.dp)
                                    }
                                    Spacer(modifier = Modifier.width(PulseSpacing.S))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = queueSong.title,
                                            color = if (isCurrentSong) PulseTheme.colors.primaryAccent else PulseTheme.colors.textPrimary,
                                            style = PulseTypography.labelMedium.copy(fontWeight = if (isCurrentSong) FontWeight.Bold else FontWeight.Medium),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = queueSong.artist,
                                            color = PulseTheme.colors.textSecondary,
                                            style = PulseTypography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (index > 0) {
                                        IconButton(
                                            onClick = { viewModel.moveInQueue(index, index - 1) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Subir", tint = PulseTheme.colors.textSecondary, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    if (index < playerState.queue.size - 1) {
                                        IconButton(
                                            onClick = { viewModel.moveInQueue(index, index + 1) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Descer", tint = PulseTheme.colors.textSecondary, modifier = Modifier.size(18.dp))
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
                        colors = ButtonDefaults.buttonColors(containerColor = PulseTheme.colors.primaryAccent, contentColor = PulseTheme.colors.background)
                    ) {
                        Text("Fechar", fontWeight = FontWeight.Bold)
                    }
                },
                containerColor = PulseTheme.colors.cardBackground,
                shape = PulseShapes.ExtraLargeRounded
            )
        }

        if (showTimerModal) {
            val timerOptions = listOf(15, 30, 45, 60, 90)
            AlertDialog(
                onDismissRequest = { showTimerModal = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = PulseTheme.colors.primaryAccent, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(PulseSpacing.S))
                        Text("Timer de Desligamento", color = PulseTheme.colors.textPrimary, fontWeight = FontWeight.Bold, style = PulseTypography.titleMedium)
                    }
                },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text("Desligar reprodução automaticamente após:", style = PulseTypography.labelMedium, color = PulseTheme.colors.textSecondary)
                        Spacer(modifier = Modifier.height(PulseSpacing.M))
                        timerOptions.forEach { minutes ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(PulseShapes.Rounded)
                                    .background(PulseTheme.colors.surfaceCharcoal)
                                    .clickable {
                                        viewModel.startSleepTimer(minutes)
                                        showTimerModal = false
                                    }
                                    .padding(horizontal = PulseSpacing.M, vertical = PulseSpacing.S),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("$minutes minutos", color = PulseTheme.colors.textPrimary, style = PulseTypography.labelMedium, fontWeight = FontWeight.Medium)
                                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = PulseTheme.colors.primaryAccent, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.height(PulseSpacing.XS))
                        }
                        if (playerState.isSleepTimerActive) {
                            Spacer(modifier = Modifier.height(PulseSpacing.S))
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
                        Text("Fechar", color = PulseTheme.colors.textSecondary)
                    }
                },
                containerColor = PulseTheme.colors.cardBackground,
                shape = PulseShapes.ExtraLargeRounded
            )
        }
    }
}
