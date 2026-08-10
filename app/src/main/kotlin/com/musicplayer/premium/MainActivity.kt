package com.musicplayer.premium

import android.content.ComponentName
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.musicplayer.premium.ui.screens.PlayerScreen
import com.musicplayer.premium.core.media.player.PlaybackState
import com.musicplayer.premium.core.media.service.MusicPlaybackService
import com.musicplayer.premium.navigation.*
import com.musicplayer.premium.ui.components.BottomNavigationBar
import com.musicplayer.premium.core.ui.components.player.PulseMiniPlayer
import com.musicplayer.premium.core.ui.theme.AppTheme
import com.musicplayer.premium.core.ui.theme.MusicPlayerColors.Background
import com.musicplayer.premium.viewmodel.PlayerUiState
import com.musicplayer.premium.viewmodel.PlayerViewModel
import com.musicplayer.premium.viewmodel.SettingsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Conectar o MediaController ao MusicPlaybackService para vincular a Sessão ao Sistema Android / One UI
        try {
            val sessionToken = SessionToken(this, ComponentName(this, MusicPlaybackService::class.java))
            MediaController.Builder(this, sessionToken).buildAsync()
        } catch (e: Exception) {
            // Ignorar se a sessão ainda estiver inicializando
        }

        setContent {
            val settingsViewModel: SettingsViewModel = hiltViewModel()
            val themeMode by settingsViewModel.themeMode.collectAsState()
            val accentColorHex by settingsViewModel.accentColorHex.collectAsState()
            val playerStyle by settingsViewModel.playerStyle.collectAsState()
            val coverStyle by settingsViewModel.coverStyle.collectAsState()
            val buttonStyle by settingsViewModel.buttonStyle.collectAsState()

            AppTheme(
                accentColorHex = accentColorHex,
                themeModeStr = themeMode.name,
                playerStyleOption = playerStyle,
                coverStyleOption = coverStyle,
                buttonStyleOption = buttonStyle
            ) {
                MainScreen()
            }
        }
    }
}

@Composable
fun MainScreen(playerViewModel: PlayerViewModel = hiltViewModel()) {
    val navController = rememberNavController()

    val playerState by playerViewModel.playerState.collectAsState()
    val isPlaying = playerState.playbackState == PlaybackState.PLAYING

    val currentSong = playerState.currentSong
    val duration = if ((currentSong?.durationMs ?: 0L) > 0L) currentSong!!.durationMs else playerState.duration

    val uiState by playerViewModel.playerUiState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        // Navigational Screens Container
        AppNavigation(
            navController = navController,
            onOpenPlayer = { playerViewModel.expandPlayer() }
        )

        // Bottom Navigation and Mini Player Stack
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            androidx.compose.animation.AnimatedVisibility(
                visible = currentSong != null && uiState == PlayerUiState.MINIMIZED,
                enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(400)) + fadeIn(animationSpec = tween(400)),
                exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(400)) + fadeOut(animationSpec = tween(400))
            ) {
                if (currentSong != null && uiState == PlayerUiState.MINIMIZED) {
                    val currentPosition by playerViewModel.currentPosition.collectAsState()
                    val progress = if (duration > 0L) (currentPosition.toFloat() / duration.toFloat()).coerceIn(0f, 1f) else 0f
                    
                    PulseMiniPlayer(
                        title = currentSong.title,
                        artist = currentSong.artist,
                        coverArtPath = currentSong.coverArtPath,
                        isPlaying = isPlaying,
                        progress = progress,
                        onPlayPause = { playerViewModel.togglePlayPause() },
                        onNext = { playerViewModel.skipToNext() },
                        onClick = { playerViewModel.expandPlayer() },
                        onClose = { playerViewModel.resetPlayerSession() },
                        modifier = Modifier.padding(horizontal = com.musicplayer.premium.core.ui.theme.PulseSpacing.M, vertical = com.musicplayer.premium.core.ui.theme.PulseSpacing.S)
                    )
                }
            }

            BottomNavigationBar(navController = navController)
        }

        // The Overlay Premium Player
        androidx.compose.animation.AnimatedVisibility(
            visible = uiState == PlayerUiState.EXPANDED,
            enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(500, easing = androidx.compose.animation.core.CubicBezierEasing(0.32f, 0.72f, 0f, 1f))),
            exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(400, easing = androidx.compose.animation.core.CubicBezierEasing(0.32f, 0.72f, 0f, 1f)))
        ) {
            PlayerScreen(
                onBackClick = { playerViewModel.minimizePlayer() },
                onNavigateToEqualizer = { 
                    playerViewModel.minimizePlayer()
                    navController.navigate(Equalizer) 
                },
                viewModel = playerViewModel
            )
        }
    }
}
