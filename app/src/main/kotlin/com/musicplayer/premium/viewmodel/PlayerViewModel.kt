package com.musicplayer.premium.viewmodel

import androidx.lifecycle.ViewModel
import com.musicplayer.premium.core.domain.model.Song
import com.musicplayer.premium.core.media.player.MusicPlayer
import com.musicplayer.premium.core.media.player.PlaybackState
import com.musicplayer.premium.core.media.player.RepeatMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

enum class PlayerUiState {
    EXPANDED,
    MINIMIZED,
    CLOSED
}

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val musicPlayer: MusicPlayer
) : ViewModel() {

    val playerState = musicPlayer.playerState
    val currentPosition = musicPlayer.currentPosition

    private val _playerUiState = MutableStateFlow(PlayerUiState.CLOSED)
    val playerUiState: StateFlow<PlayerUiState> = _playerUiState.asStateFlow()

    fun expandPlayer() {
        _playerUiState.value = PlayerUiState.EXPANDED
    }

    fun minimizePlayer() {
        _playerUiState.value = PlayerUiState.MINIMIZED
    }

    fun closePlayerUi() {
        _playerUiState.value = PlayerUiState.CLOSED
    }

    private fun restoreUiOnPlayback() {
        if (_playerUiState.value == PlayerUiState.CLOSED) {
            _playerUiState.value = PlayerUiState.MINIMIZED
        }
    }

    fun resetPlayerSession() {
        musicPlayer.stop()
        musicPlayer.clearQueue()
        closePlayerUi()
    }

    fun playSong(song: Song) {
        restoreUiOnPlayback()
        musicPlayer.prepare(song)
        musicPlayer.play()
    }

    fun playQueue(songs: List<Song>, startIndex: Int = 0) {
        android.util.Log.e("PLAYER_CRASH_DEBUG_B1", "PlayerViewModel: playQueue chamado com ${songs.size} musicas, startIndex=$startIndex. on Thread: ${Thread.currentThread().name}")
        if (songs.isEmpty()) return
        restoreUiOnPlayback()
        musicPlayer.setQueue(songs, startIndex)
        musicPlayer.play()
    }

    fun playQueueShuffled(songs: List<Song>) {
        if (songs.isEmpty()) return
        restoreUiOnPlayback()
        val shuffled = songs.shuffled()
        musicPlayer.setQueue(shuffled, 0)
        musicPlayer.play()
    }

    fun addToQueue(song: Song) {
        musicPlayer.addToQueue(song)
    }

    fun addQueueToQueue(songs: List<Song>) {
        if (songs.isNotEmpty()) {
            musicPlayer.addSongsToQueue(songs)
        }
    }

    fun playNext(song: Song) {
        musicPlayer.playNext(song)
    }

    fun playQueueIndex(index: Int) {
        restoreUiOnPlayback()
        musicPlayer.playQueueIndex(index)
    }

    fun removeFromQueue(index: Int) {
        musicPlayer.removeFromQueue(index)
    }

    fun moveInQueue(fromIndex: Int, toIndex: Int) {
        musicPlayer.moveInQueue(fromIndex, toIndex)
    }

    fun clearQueue() {
        musicPlayer.clearQueue()
    }

    fun togglePlayPause() {
        if (playerState.value.playbackState == PlaybackState.PLAYING) {
            musicPlayer.pause()
        } else {
            musicPlayer.play()
        }
    }

    fun skipToNext() {
        musicPlayer.skipToNext()
    }

    fun skipToPrevious() {
        musicPlayer.skipToPrevious()
    }

    fun seekTo(positionMs: Long) {
        musicPlayer.seekTo(positionMs)
    }

    fun toggleShuffle() {
        musicPlayer.toggleShuffle()
    }

    fun toggleRepeat() {
        val currentMode = playerState.value.repeatMode
        val nextMode = when (currentMode) {
            RepeatMode.NONE -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.NONE
        }
        musicPlayer.setRepeatMode(nextMode)
    }

    fun startSleepTimer(minutes: Int) {
        if (minutes > 0) {
            musicPlayer.startSleepTimer(minutes * 60 * 1000L)
        }
    }

    fun cancelSleepTimer() {
        musicPlayer.cancelSleepTimer()
    }
}
