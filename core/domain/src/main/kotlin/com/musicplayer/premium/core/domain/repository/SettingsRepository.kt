package com.musicplayer.premium.core.domain.repository

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val themeMode: Flow<ThemeMode>
    val dynamicColors: Flow<Boolean>
    val crossfadeEnabled: Flow<Boolean>
    val crossfadeDuration: Flow<Int>
    val gaplessPlayback: Flow<Boolean>
    val replayGainMode: Flow<ReplayGainMode>
    val volumeNormalization: Flow<Boolean>
    val highResEnabled: Flow<Boolean>
    val equalizerPreset: Flow<String>
    val sleepTimerMinutes: Flow<Int>
    val playbackSpeed: Flow<Float>

    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setDynamicColors(enabled: Boolean)
    suspend fun setCrossfade(enabled: Boolean, durationMs: Int)
    suspend fun setGaplessPlayback(enabled: Boolean)
    suspend fun setReplayGainMode(mode: ReplayGainMode)
    suspend fun setVolumeNormalization(enabled: Boolean)
    suspend fun setHighResEnabled(enabled: Boolean)
    suspend fun setEqualizerPreset(preset: String)
    suspend fun setSleepTimer(minutes: Int)
    suspend fun setPlaybackSpeed(speed: Float)
}

enum class ThemeMode { SYSTEM, LIGHT, DARK, AMOLED, MIDNIGHT }
enum class ReplayGainMode { OFF, TRACK, ALBUM }
