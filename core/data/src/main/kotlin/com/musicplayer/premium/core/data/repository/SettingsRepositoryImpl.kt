package com.musicplayer.premium.core.data.repository

import androidx.datastore.preferences.core.edit
import com.musicplayer.premium.core.data.local.datastore.UserPreferences
import com.musicplayer.premium.core.domain.repository.ReplayGainMode
import com.musicplayer.premium.core.domain.repository.SettingsRepository
import com.musicplayer.premium.core.domain.repository.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val userPreferences: UserPreferences
) : SettingsRepository {

    override val themeMode: Flow<ThemeMode> =
        userPreferences.dataStore.data.map { prefs ->
            val modeStr = prefs[UserPreferences.THEME_MODE] ?: ThemeMode.DARK.name
            try { ThemeMode.valueOf(modeStr) } catch (_: Exception) { ThemeMode.DARK }
        }

    override val dynamicColors: Flow<Boolean> =
        userPreferences.dataStore.data.map { prefs ->
            prefs[UserPreferences.DYNAMIC_COLORS] ?: false
        }

    override val crossfadeEnabled: Flow<Boolean> =
        userPreferences.dataStore.data.map { prefs ->
            prefs[UserPreferences.CROSSFADE_ENABLED] ?: false
        }

    override val crossfadeDuration: Flow<Int> =
        userPreferences.dataStore.data.map { prefs ->
            prefs[UserPreferences.CROSSFADE_DURATION] ?: 3000
        }

    override val gaplessPlayback: Flow<Boolean> =
        userPreferences.dataStore.data.map { prefs ->
            prefs[UserPreferences.GAPLESS_PLAYBACK] ?: false
        }

    override val replayGainMode: Flow<ReplayGainMode> =
        userPreferences.dataStore.data.map { prefs ->
            val modeStr = prefs[UserPreferences.REPLAY_GAIN_MODE] ?: ReplayGainMode.OFF.name
            try { ReplayGainMode.valueOf(modeStr) } catch (_: Exception) { ReplayGainMode.OFF }
        }

    override val volumeNormalization: Flow<Boolean> =
        userPreferences.dataStore.data.map { prefs ->
            prefs[UserPreferences.VOLUME_NORMALIZATION] ?: false
        }

    override val highResEnabled: Flow<Boolean> =
        userPreferences.dataStore.data.map { prefs ->
            prefs[UserPreferences.HIGH_RES_ENABLED] ?: true
        }

    override val equalizerPreset: Flow<String> =
        userPreferences.dataStore.data.map { prefs ->
            prefs[UserPreferences.EQUALIZER_PRESET] ?: ""
        }

    override val sleepTimerMinutes: Flow<Int> =
        userPreferences.dataStore.data.map { prefs ->
            prefs[UserPreferences.SLEEP_TIMER_MINUTES] ?: 0
        }

    override val playbackSpeed: Flow<Float> =
        userPreferences.dataStore.data.map { prefs ->
            prefs[UserPreferences.PLAYBACK_SPEED] ?: 1.0f
        }

    override suspend fun setThemeMode(mode: ThemeMode) {
        userPreferences.dataStore.edit { prefs ->
            prefs[UserPreferences.THEME_MODE] = mode.name
        }
    }

    override suspend fun setDynamicColors(enabled: Boolean) {
        userPreferences.dataStore.edit { prefs ->
            prefs[UserPreferences.DYNAMIC_COLORS] = enabled
        }
    }

    override suspend fun setCrossfade(enabled: Boolean, durationMs: Int) {
        userPreferences.dataStore.edit { prefs ->
            prefs[UserPreferences.CROSSFADE_ENABLED] = enabled
            prefs[UserPreferences.CROSSFADE_DURATION] = durationMs
        }
    }

    override suspend fun setGaplessPlayback(enabled: Boolean) {
        userPreferences.dataStore.edit { prefs ->
            prefs[UserPreferences.GAPLESS_PLAYBACK] = enabled
        }
    }

    override suspend fun setReplayGainMode(mode: ReplayGainMode) {
        userPreferences.dataStore.edit { prefs ->
            prefs[UserPreferences.REPLAY_GAIN_MODE] = mode.name
        }
    }

    override suspend fun setVolumeNormalization(enabled: Boolean) {
        userPreferences.dataStore.edit { prefs ->
            prefs[UserPreferences.VOLUME_NORMALIZATION] = enabled
        }
    }

    override suspend fun setHighResEnabled(enabled: Boolean) {
        userPreferences.dataStore.edit { prefs ->
            prefs[UserPreferences.HIGH_RES_ENABLED] = enabled
        }
    }

    override suspend fun setEqualizerPreset(preset: String) {
        userPreferences.dataStore.edit { prefs ->
            prefs[UserPreferences.EQUALIZER_PRESET] = preset
        }
    }

    override suspend fun setSleepTimer(minutes: Int) {
        userPreferences.dataStore.edit { prefs ->
            prefs[UserPreferences.SLEEP_TIMER_MINUTES] = minutes
        }
    }

    override suspend fun setPlaybackSpeed(speed: Float) {
        userPreferences.dataStore.edit { prefs ->
            prefs[UserPreferences.PLAYBACK_SPEED] = speed
        }
    }
}
