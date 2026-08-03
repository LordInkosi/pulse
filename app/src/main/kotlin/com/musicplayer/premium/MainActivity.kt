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
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.musicplayer.premium.core.media.player.PlaybackState
import com.musicplayer.premium.core.media.service.MusicPlaybackService
import com.musicplayer.premium.navigation.*
import com.musicplayer.premium.ui.components.BottomNavigationBar
import com.musicplayer.premium.core.ui.components.player.PulseMiniPlayer
import com.musicplayer.premium.core.ui.theme.AppTheme
import com.musicplayer.premium.core.ui.theme.MusicPlayerColors.Background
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
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val isPlayerScreen = currentDestination?.hasRoute(Player::class) == true

    val playerState by playerViewModel.playerState.collectAsState()
    val isPlaying = playerState.playbackState == PlaybackState.PLAYING

    val currentSong = playerState.currentSong
    val duration = if ((currentSong?.durationMs ?: 0L) > 0L) currentSong!!.durationMs else playerState.duration
    val progress = if (duration > 0L) (playerState.currentPosition.toFloat() / duration.toFloat()).coerceIn(0f, 1f) else 0f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        // Navigational Screens Container
        AppNavigation(navController = navController)

        // Floating Mini Player & Bottom Navigation (Visible on non-Player screens)
        if (!isPlayerScreen) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = currentSong != null,
                    enter = androidx.compose.animation.slideInVertically(initialOffsetY = { it }),
                    exit = androidx.compose.animation.slideOutVertically(targetOffsetY = { it })
                ) {
                    if (currentSong != null) {
                        PulseMiniPlayer(
                            title = currentSong.title,
                            artist = currentSong.artist,
                            coverArtPath = currentSong.coverArtPath,
                            isPlaying = isPlaying,
                            progress = progress,
                            onPlayPause = { playerViewModel.togglePlayPause() },
                            onNext = { playerViewModel.skipToNext() },
                            onClick = { navController.navigate(Player) },
                            modifier = Modifier.padding(horizontal = com.musicplayer.premium.core.ui.theme.PulseSpacing.M, vertical = com.musicplayer.premium.core.ui.theme.PulseSpacing.S)
                        )
                    }
                }

                BottomNavigationBar(navController = navController)
            }
        }
    }
}
