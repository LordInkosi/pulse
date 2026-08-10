package com.musicplayer.premium.core.media.player

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.datastore.preferences.core.edit
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.musicplayer.premium.core.data.local.datastore.UserPreferences
import com.musicplayer.premium.core.domain.model.Song
import com.musicplayer.premium.core.domain.repository.SongRepository
import com.musicplayer.premium.core.media.service.MusicPlaybackService
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExoPlayerMusicPlayer @Inject constructor(
    @ApplicationContext private val context: Context,
    private val exoPlayer: ExoPlayer,
    private val songRepository: SongRepository,
    private val userPreferences: UserPreferences,
    private val audioEngineManager: AudioEngineManager
) : MusicPlayer {

    private val _playerState = MutableStateFlow(PlayerState())
    override val playerState: StateFlow<PlayerState> = _playerState.asStateFlow()

    private val _currentPosition = MutableStateFlow(0L)
    override val currentPosition: StateFlow<Long> = _currentPosition.asStateFlow()

    private var currentQueue: List<Song> = emptyList()
    private var playbackStateJob: Job? = null
    private var sleepTimerJob: Job? = null

    private fun startPlaybackStateSaver() {
        playbackStateJob?.cancel()
        playbackStateJob = scope.launch(Dispatchers.IO) {
            while (_playerState.value.playbackState == PlaybackState.PLAYING) {
                delay(10000L) // Persist every 10 seconds to avoid flash wear
                val currentSongId = _playerState.value.currentSong?.id
                val currentPos = _currentPosition.value
                if (currentSongId != null && currentSongId > 0L) {
                    try {
                        userPreferences.dataStore.edit { prefs ->
                            prefs[UserPreferences.LAST_PLAYED_SONG_ID] = currentSongId
                            prefs[UserPreferences.LAST_PLAYBACK_POSITION] = currentPos
                        }
                    } catch (e: Throwable) { }
                }
            }
        }
    }
    private var positionUpdateJob: Job? = null
    private var crossfadeJob: Job? = null
    private val scope = CoroutineScope(kotlinx.coroutines.SupervisorJob() + Dispatchers.Main.immediate)

    @Volatile private var cachedReplayGainGainTrack: Float? = null
    @Volatile private var cachedReplayGainGainAlbum: Float? = null

    private fun startPlaybackService() {
        android.util.Log.e("PLAYER_CRASH_DEBUG_E1", "ExoPlayerMusicPlayer: Instanciando Intent do Serviço.")
        try {
            val intent = Intent(context, MusicPlaybackService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                android.util.Log.e("PLAYER_CRASH_DEBUG_E2", "ExoPlayerMusicPlayer: startForegroundService convocado.")
                context.startForegroundService(intent)
            } else {
                android.util.Log.e("PLAYER_CRASH_DEBUG_E3", "ExoPlayerMusicPlayer: startService convocado.")
                context.startService(intent)
            }
        } catch (e: Throwable) {
            android.util.Log.e("PLAYER_CRASH_DEBUG_E_ERROR", "ExoPlayerMusicPlayer: Exception barrada no startPlaybackService", e)
        }
    }

    private fun savePlaybackState(songId: Long, positionMs: Long) {
        if (songId <= 0L) return
        scope.launch(Dispatchers.IO) {
            try {
                userPreferences.dataStore.edit { prefs ->
                    prefs[UserPreferences.LAST_PLAYED_SONG_ID] = songId
                    prefs[UserPreferences.LAST_PLAYBACK_POSITION] = positionMs
                }
            } catch (e: Throwable) { }
        }
    }

    private fun restoreLastPlaybackState() {
        scope.launch(Dispatchers.IO) {
            try {
                val prefs = userPreferences.dataStore.data.first()
                val lastSongId = prefs[UserPreferences.LAST_PLAYED_SONG_ID]
                val lastPosition = prefs[UserPreferences.LAST_PLAYBACK_POSITION] ?: 0L

                if (lastSongId != null && lastSongId > 0L) {
                    val song = songRepository.getSongByIdDirect(lastSongId)
                    if (song != null && File(song.filePath).exists()) {
                        withContext(Dispatchers.Main) {
                            currentQueue = listOf(song)
                            val mediaItem = buildMediaItem(song)
                            exoPlayer.setMediaItem(mediaItem)
                            exoPlayer.prepare()
                            exoPlayer.seekTo(lastPosition)
                            exoPlayer.playWhenReady = false

                            _currentPosition.value = lastPosition
                            
                            _playerState.value = _playerState.value.copy(
                                currentSong = song,
                                currentQueueIndex = 0,
                                queue = listOf(song),
                                duration = if (song.durationMs > 0L) song.durationMs else exoPlayer.duration.coerceAtLeast(0L),
                                playbackState = PlaybackState.PAUSED
                            )
                        }
                    }
                }
            } catch (e: Throwable) { }
        }
    }

    private fun startPositionUpdater() {
        positionUpdateJob?.cancel()
        positionUpdateJob = scope.launch {
            while (exoPlayer.isPlaying) {
                val currentPos = exoPlayer.currentPosition.coerceAtLeast(0L)
                _currentPosition.value = currentPos
                _playerState.value = _playerState.value.copy(
                    duration = exoPlayer.duration.coerceAtLeast(0L)
                )
                delay(150L) // Reduces latency but saves state independently
            }
        }
    }

    private fun stopPositionUpdater() {
        positionUpdateJob?.cancel()
        positionUpdateJob = null
    }

    private fun buildMediaItem(song: Song): MediaItem {
        android.util.Log.e("PLAYER_CRASH_DEBUG_D1", "ExoPlayerMusicPlayer.buildMediaItem: processando songId ${song.id}, caminho: ${song.filePath}")
        val songUri = if (song.filePath.startsWith("content://") || song.filePath.startsWith("file://")) {
            Uri.parse(song.filePath)
        } else {
            Uri.fromFile(File(song.filePath))
        }

        val artworkUri = song.coverArtPath?.takeIf { it.isNotBlank() }?.let { path ->
            if (path.startsWith("content://") || path.startsWith("file://")) Uri.parse(path)
            else Uri.fromFile(File(path))
        }

        val metadataBuilder = MediaMetadata.Builder()
            .setTitle(song.title)
            .setArtist(song.artist)
            .setAlbumTitle(song.album)
            .setIsPlayable(true)

        if (artworkUri != null) {
            metadataBuilder.setArtworkUri(artworkUri)
        }

        return MediaItem.Builder()
            .setMediaId(song.id.toString())
            .setUri(songUri)
            .setMediaMetadata(metadataBuilder.build())
            .build()
    }

    private val listener = object : Player.Listener {
        override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
            android.util.Log.e("PLAYER_CRASH_DEBUG_G1", "ExoPlayerMusicPlayer: onPlayerError recebido internamente", error)
        }
        
        override fun onPlaybackStateChanged(playbackState: Int) {
            val state = when (playbackState) {
                Player.STATE_IDLE -> PlaybackState.IDLE
                Player.STATE_BUFFERING -> PlaybackState.BUFFERING
                Player.STATE_READY -> {
                    if (exoPlayer.playWhenReady) PlaybackState.PLAYING else PlaybackState.PAUSED
                }
                Player.STATE_ENDED -> PlaybackState.IDLE
                else -> PlaybackState.IDLE
            }
            _playerState.value = _playerState.value.copy(
                playbackState = state,
                duration = exoPlayer.duration.coerceAtLeast(0L)
            )
            if (playbackState == Player.STATE_READY && exoPlayer.playWhenReady) {
                if (audioEngineManager.engineState.value.crossfadeEnabled) {
                    startCrossfadeMonitor()
                }
            }
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            val currentState = _playerState.value
            _playerState.value = currentState.copy(
                playbackState = if (isPlaying) PlaybackState.PLAYING else PlaybackState.PAUSED
            )
            if (isPlaying) {
                startPositionUpdater()
                startPlaybackStateSaver()
                applyReplayGainForCurrentTrack()
                if (currentState.currentSong != null) {
                    scope.launch(Dispatchers.IO) {
                        try {
                            songRepository.incrementPlayCount(currentState.currentSong.id)
                        } catch (e: Throwable) { }
                    }
                }
            } else {
                stopPositionUpdater()
                playbackStateJob?.cancel()
                cancelCrossfadeMonitor()
                currentState.currentSong?.id?.let { id ->
                    savePlaybackState(id, exoPlayer.currentPosition.coerceAtLeast(0L))
                }
            }
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            val index = exoPlayer.currentMediaItemIndex
            val song = currentQueue.getOrNull(index)
            _currentPosition.value = 0L
            _playerState.value = _playerState.value.copy(
                currentSong = song,
                currentQueueIndex = index,
                duration = exoPlayer.duration.coerceAtLeast(0L)
            )
            song?.id?.let { savePlaybackState(it, 0L) }
            applyReplayGainForCurrentTrack()
            if (audioEngineManager.engineState.value.crossfadeEnabled) {
                resetVolumeAfterCrossfade()
            }
        }

        override fun onPositionDiscontinuity(
            oldPosition: Player.PositionInfo,
            newPosition: Player.PositionInfo,
            reason: Int
        ) {
            val index = newPosition.mediaItemIndex
            val song = currentQueue.getOrNull(index)
            _currentPosition.value = exoPlayer.currentPosition.coerceAtLeast(0L)
            _playerState.value = _playerState.value.copy(
                currentSong = song,
                currentQueueIndex = index
            )
        }

        override fun onPlaybackParametersChanged(parameters: PlaybackParameters) {
            _playerState.value = _playerState.value.copy(playbackSpeed = parameters.speed)
        }
    }

    init {
        exoPlayer.addListener(listener)
        restoreLastPlaybackState()
    }

    override fun prepare(song: Song) {
        setQueue(listOf(song), 0)
    }

    override fun play() {
        startPlaybackService()
        exoPlayer.playWhenReady = true
    }

    override fun pause() {
        exoPlayer.playWhenReady = false
        _playerState.value = _playerState.value.copy(
            playbackState = PlaybackState.PAUSED
        )
        _playerState.value.currentSong?.id?.let { id ->
            savePlaybackState(id, exoPlayer.currentPosition.coerceAtLeast(0L))
        }
    }

    override fun stop() {
        stopPositionUpdater()
        exoPlayer.stop()
        exoPlayer.playWhenReady = false
        _currentPosition.value = 0L
        _playerState.value = _playerState.value.copy(
            playbackState = PlaybackState.IDLE,
            currentSong = null,
            currentQueueIndex = -1
        )
    }

    override fun seekTo(positionMs: Long) {
        exoPlayer.seekTo(positionMs)
        _currentPosition.value = positionMs
        _playerState.value.currentSong?.id?.let { id ->
            savePlaybackState(id, positionMs)
        }
    }

    override fun skipToNext() {
        if (exoPlayer.hasNextMediaItem()) {
            if (audioEngineManager.engineState.value.crossfadeEnabled) {
                startManualCrossfadeToNext()
            } else {
                exoPlayer.seekToNextMediaItem()
            }
        }
    }

    private fun startCrossfadeMonitor() {
        if (crossfadeJob?.isActive == true) return
        crossfadeJob = scope.launch {
            while (exoPlayer.isPlaying && audioEngineManager.engineState.value.crossfadeEnabled) {
                val duration = exoPlayer.duration
                val position = exoPlayer.currentPosition
                val fadeDuration = audioEngineManager.engineState.value.crossfadeDurationMs.coerceAtLeast(500)
                if (duration > 0L && duration - position <= fadeDuration && exoPlayer.hasNextMediaItem()) {
                    fadeOutAndAdvance(fadeDuration)
                    break
                }
                delay(100L)
            }
        }
    }

    private fun startManualCrossfadeToNext() {
        if (crossfadeJob?.isActive == true) return
        val fadeDuration = audioEngineManager.engineState.value.crossfadeDurationMs.coerceAtLeast(500)
        crossfadeJob = scope.launch {
            fadeOutAndAdvance(fadeDuration)
        }
    }

    private suspend fun fadeOutAndAdvance(durationMs: Int) {
        val startVolume = exoPlayer.volume.coerceIn(0f, 1f)
        val steps = (durationMs / 50L).coerceAtLeast(1L)
        repeat(steps.toInt()) { step ->
            if (!exoPlayer.isPlaying) return
            val remaining = 1f - ((step + 1).toFloat() / steps.toFloat())
            exoPlayer.volume = (startVolume * remaining).coerceIn(0f, 1f)
            delay(50L)
        }
        if (exoPlayer.hasNextMediaItem()) {
            exoPlayer.seekToNextMediaItem()
            exoPlayer.playWhenReady = true
        }
    }

    private fun resetVolumeAfterCrossfade() {
        val gain = audioEngineManager.getEffectiveVolumeForTrack(
            cachedReplayGainGainTrack,
            cachedReplayGainGainAlbum
        )
        exoPlayer.volume = gain.coerceIn(0f, 1f)
    }

    private fun cancelCrossfadeMonitor() {
        crossfadeJob?.cancel()
        crossfadeJob = null
    }

    private fun applyReplayGainForCurrentTrack() {
        val song = _playerState.value.currentSong ?: return
        
        // Atualmente ReplayGain é lido fisicamente aqui, causando I/O blocking.
        // O ideal é ler de song.replayGainTrack e song.replayGainAlbum, mas os campos não existem no esquema atual.
        // Para remover o I/O da Main Thread (no caso de transições automáticas do ExoPlayer):
        scope.launch(Dispatchers.IO) {
            // Em fases futuras, o ReplayGain será salvo no SongEntity
            val metadata = null to null // placeholder (I/O bypass até migração do banco)
            cachedReplayGainGainTrack = metadata.first
            cachedReplayGainGainAlbum = metadata.second
            val gain = audioEngineManager.getEffectiveVolumeForTrack(metadata.first, metadata.second)
            withContext(Dispatchers.Main) {
                if (_playerState.value.currentSong?.id == song.id) {
                    exoPlayer.volume = gain.coerceIn(0f, 1f)
                    _playerState.value = _playerState.value.copy(
                        volume = gain.coerceIn(0f, 1f)
                    )
                }
            }
        }
    }

    override fun skipToPrevious() {
        if (exoPlayer.hasPreviousMediaItem()) {
            exoPlayer.seekToPreviousMediaItem()
        }
    }

    override fun setQueue(songs: List<Song>, startIndex: Int) {
        android.util.Log.e("PLAYER_CRASH_DEBUG_C1", "ExoPlayerMusicPlayer: setQueue chamado. on Thread: ${Thread.currentThread().name}")
        if (songs.isEmpty()) return
        val validIndex = startIndex.coerceIn(0, songs.size - 1)
        android.util.Log.e("PLAYER_CRASH_DEBUG_C2", "ExoPlayerMusicPlayer: chamando startPlaybackService()...")
        startPlaybackService()
        android.util.Log.e("PLAYER_CRASH_DEBUG_C3", "ExoPlayerMusicPlayer: mapping buildMediaItem...")
        currentQueue = songs.toList()
        val mediaItems = songs.map { 
            android.util.Log.e("PLAYER_CRASH_DEBUG_C4", "ExoPlayerMusicPlayer: building MediaItem for ${it.id}")
            buildMediaItem(it) 
        }
        android.util.Log.e("PLAYER_CRASH_DEBUG_C5", "ExoPlayerMusicPlayer: exoPlayer.setMediaItems executando...")
        exoPlayer.setMediaItems(mediaItems, validIndex, C.TIME_UNSET)
        android.util.Log.e("PLAYER_CRASH_DEBUG_C6", "ExoPlayerMusicPlayer: exoPlayer.prepare() executando...")
        exoPlayer.prepare()
        android.util.Log.e("PLAYER_CRASH_DEBUG_C7", "ExoPlayerMusicPlayer: exoPlayer.playWhenReady = true...")
        exoPlayer.playWhenReady = true
        android.util.Log.e("PLAYER_CRASH_DEBUG_C8", "ExoPlayerMusicPlayer: Player configurado com sucesso e estado atualizado.")
        val targetSong = currentQueue.getOrNull(validIndex)
        _playerState.value = _playerState.value.copy(
            queue = currentQueue,
            currentQueueIndex = validIndex,
            currentSong = targetSong,
            playbackState = PlaybackState.PLAYING
        )
        targetSong?.id?.let { savePlaybackState(it, 0L) }
        applyReplayGainForCurrentTrack()
    }

    override fun addToQueue(song: Song) {
        val newQueue = currentQueue + song
        currentQueue = newQueue
        exoPlayer.addMediaItem(buildMediaItem(song))
        _playerState.value = _playerState.value.copy(queue = newQueue)
    }

    override fun addSongsToQueue(songs: List<Song>) {
        if (songs.isEmpty()) return
        val newQueue = currentQueue + songs
        currentQueue = newQueue
        val mediaItems = songs.map { buildMediaItem(it) }
        exoPlayer.addMediaItems(mediaItems)
        _playerState.value = _playerState.value.copy(queue = newQueue)
    }

    override fun playNext(song: Song) {
        val currentIndex = exoPlayer.currentMediaItemIndex
        val insertIndex = if (currentIndex >= 0 && currentIndex < currentQueue.size) currentIndex + 1 else currentQueue.size
        val newQueue = currentQueue.toMutableList()
        newQueue.add(insertIndex, song)
        currentQueue = newQueue
        exoPlayer.addMediaItem(insertIndex, buildMediaItem(song))
        _playerState.value = _playerState.value.copy(queue = newQueue)
    }

    override fun playQueueIndex(index: Int) {
        if (index in currentQueue.indices) {
            exoPlayer.seekToDefaultPosition(index)
            exoPlayer.playWhenReady = true
            val targetSong = currentQueue.getOrNull(index)
            _playerState.value = _playerState.value.copy(
                currentQueueIndex = index,
                currentSong = targetSong,
                playbackState = PlaybackState.PLAYING
            )
        }
    }

    override fun removeFromQueue(index: Int) {
        if (index < 0 || index >= currentQueue.size) return
        val newQueue = currentQueue.toMutableList()
        newQueue.removeAt(index)
        currentQueue = newQueue
        exoPlayer.removeMediaItem(index)
        _playerState.value = _playerState.value.copy(
            queue = newQueue,
            currentQueueIndex = exoPlayer.currentMediaItemIndex
        )
    }

    override fun moveInQueue(fromIndex: Int, toIndex: Int) {
        if (fromIndex == toIndex) return
        val newQueue = currentQueue.toMutableList()
        val item = newQueue.removeAt(fromIndex)
        newQueue.add(toIndex, item)
        currentQueue = newQueue
        exoPlayer.moveMediaItem(fromIndex, toIndex)
        _playerState.value = _playerState.value.copy(queue = newQueue)
    }

    override fun clearQueue() {
        stopPositionUpdater()
        currentQueue = emptyList()
        exoPlayer.clearMediaItems()
        _playerState.value = PlayerState()
    }

    override fun toggleShuffle() {
        val enabled = !exoPlayer.shuffleModeEnabled
        exoPlayer.shuffleModeEnabled = enabled
        _playerState.value = _playerState.value.copy(shuffleMode = enabled)
    }

    override fun setRepeatMode(mode: RepeatMode) {
        val exoMode = when (mode) {
            RepeatMode.NONE -> Player.REPEAT_MODE_OFF
            RepeatMode.ONE -> Player.REPEAT_MODE_ONE
            RepeatMode.ALL -> Player.REPEAT_MODE_ALL
        }
        exoPlayer.repeatMode = exoMode
        _playerState.value = _playerState.value.copy(repeatMode = mode)
    }

    override fun setPlaybackSpeed(speed: Float) {
        val params = PlaybackParameters(speed)
        exoPlayer.playbackParameters = params
    }

    override fun setVolume(volume: Float) {
        exoPlayer.volume = volume
        _playerState.value = _playerState.value.copy(volume = volume)
    }

    override fun startSleepTimer(durationMs: Long) {
        cancelSleepTimer()
        sleepTimerJob = scope.launch {
            val endTime = System.currentTimeMillis() + durationMs
            _playerState.value = _playerState.value.copy(
                isSleepTimerActive = true,
                sleepTimerEndTime = endTime
            )
            delay(durationMs)
            pause()
            _playerState.value = _playerState.value.copy(
                isSleepTimerActive = false,
                sleepTimerEndTime = null
            )
        }
    }

    override fun cancelSleepTimer() {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        _playerState.value = _playerState.value.copy(
            isSleepTimerActive = false,
            sleepTimerEndTime = null
        )
    }

    fun destroy() {
        stopPositionUpdater()
        cancelSleepTimer()
        cancelCrossfadeMonitor()
        exoPlayer.removeListener(listener)
        exoPlayer.release()
    }

    fun getHiResInfo(): HiResInfo = audioEngineManager.hiResInfo.value

    fun getAudioEngineState(): AudioEngineState = audioEngineManager.engineState.value
}
