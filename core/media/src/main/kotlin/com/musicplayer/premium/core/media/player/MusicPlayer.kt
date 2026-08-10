package com.musicplayer.premium.core.media.player

import com.musicplayer.premium.core.domain.model.Song
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

enum class PlaybackState {
    IDLE, BUFFERING, PLAYING, PAUSED, ERROR
}

data class PlayerState(
    val currentSong: Song? = null,
    val playbackState: PlaybackState = PlaybackState.IDLE,
    val duration: Long = 0L,
    val queue: List<Song> = emptyList(),
    val currentQueueIndex: Int = -1,
    val shuffleMode: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.NONE,
    val playbackSpeed: Float = 1.0f,
    val volume: Float = 1.0f,
    val isSleepTimerActive: Boolean = false,
    val sleepTimerEndTime: Long? = null
)

enum class RepeatMode { NONE, ONE, ALL }

interface MusicPlayer {
    val playerState: StateFlow<PlayerState>
    val currentPosition: StateFlow<Long>

    fun prepare(song: Song)
    fun play()
    fun pause()
    fun stop()
    fun seekTo(positionMs: Long)
    fun skipToNext()
    fun skipToPrevious()
    fun setQueue(songs: List<Song>, startIndex: Int = 0)
    fun addToQueue(song: Song)
    fun addSongsToQueue(songs: List<Song>)
    fun playNext(song: Song)
    fun playQueueIndex(index: Int)
    fun removeFromQueue(index: Int)
    fun moveInQueue(fromIndex: Int, toIndex: Int)
    fun clearQueue()
    fun toggleShuffle()
    fun setRepeatMode(mode: RepeatMode)
    fun setPlaybackSpeed(speed: Float)
    fun setVolume(volume: Float)
    fun startSleepTimer(durationMs: Long)
    fun cancelSleepTimer()
}
