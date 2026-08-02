package com.musicplayer.premium.viewmodel

import androidx.datastore.preferences.core.edit
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musicplayer.premium.core.data.local.datastore.UserPreferences
import com.musicplayer.premium.core.domain.repository.SettingsRepository
import com.musicplayer.premium.core.domain.repository.ThemeMode
import com.musicplayer.premium.core.ui.theme.ButtonStyleOption
import com.musicplayer.premium.core.ui.theme.CoverStyleOption
import com.musicplayer.premium.core.ui.theme.PlayerStyleOption
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    val themeMode: StateFlow<ThemeMode> = settingsRepository.themeMode
        .stateIn(viewModelScope, SharingStarted.Lazily, ThemeMode.DARK)

    val dynamicColors: StateFlow<Boolean> = settingsRepository.dynamicColors
        .stateIn(viewModelScope, SharingStarted.Lazily, false)

    val accentColorHex: StateFlow<String> = userPreferences.dataStore.data.map { prefs ->
        prefs[UserPreferences.ACCENT_COLOR] ?: "#C5A059"
    }.stateIn(viewModelScope, SharingStarted.Lazily, "#C5A059")

    val playerStyle: StateFlow<PlayerStyleOption> = userPreferences.dataStore.data.map { prefs ->
        val str = prefs[UserPreferences.PLAYER_STYLE] ?: PlayerStyleOption.TRADITIONAL_BAR.name
        try { PlayerStyleOption.valueOf(str) } catch (_: Exception) { PlayerStyleOption.TRADITIONAL_BAR }
    }.stateIn(viewModelScope, SharingStarted.Lazily, PlayerStyleOption.TRADITIONAL_BAR)

    val coverStyle: StateFlow<CoverStyleOption> = userPreferences.dataStore.data.map { prefs ->
        val str = prefs[UserPreferences.COVER_STYLE] ?: CoverStyleOption.ROUNDED.name
        try { CoverStyleOption.valueOf(str) } catch (_: Exception) { CoverStyleOption.ROUNDED }
    }.stateIn(viewModelScope, SharingStarted.Lazily, CoverStyleOption.ROUNDED)

    val buttonStyle: StateFlow<ButtonStyleOption> = userPreferences.dataStore.data.map { prefs ->
        val str = prefs[UserPreferences.BUTTON_STYLE] ?: ButtonStyleOption.MATERIAL.name
        try { ButtonStyleOption.valueOf(str) } catch (_: Exception) { ButtonStyleOption.MATERIAL }
    }.stateIn(viewModelScope, SharingStarted.Lazily, ButtonStyleOption.MATERIAL)

    val customScanFolders: StateFlow<List<String>> = userPreferences.dataStore.data.map { prefs ->
        val raw = prefs[UserPreferences.CUSTOM_SCAN_FOLDERS] ?: ""
        if (raw.isBlank()) emptyList() else raw.split("|").filter { it.isNotBlank() }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val highResEnabled: StateFlow<Boolean> = settingsRepository.highResEnabled
        .stateIn(viewModelScope, SharingStarted.Lazily, true)

    val crossfadeEnabled: StateFlow<Boolean> = settingsRepository.crossfadeEnabled
        .stateIn(viewModelScope, SharingStarted.Lazily, false)

    val crossfadeDuration: StateFlow<Int> = settingsRepository.crossfadeDuration
        .stateIn(viewModelScope, SharingStarted.Lazily, 3000)

    val volumeNormalization: StateFlow<Boolean> = settingsRepository.volumeNormalization
        .stateIn(viewModelScope, SharingStarted.Lazily, false)

    val replayGainMode: StateFlow<com.musicplayer.premium.core.domain.repository.ReplayGainMode> =
        settingsRepository.replayGainMode
            .stateIn(viewModelScope, SharingStarted.Lazily, com.musicplayer.premium.core.domain.repository.ReplayGainMode.OFF)

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
        }
    }

    fun setDynamicColors(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setDynamicColors(enabled)
        }
    }

    fun setAccentColor(colorHex: String) {
        viewModelScope.launch {
            userPreferences.dataStore.edit { prefs ->
                prefs[UserPreferences.ACCENT_COLOR] = colorHex
            }
        }
    }

    fun setPlayerStyle(style: PlayerStyleOption) {
        viewModelScope.launch {
            userPreferences.dataStore.edit { prefs ->
                prefs[UserPreferences.PLAYER_STYLE] = style.name
            }
        }
    }

    fun setCoverStyle(style: CoverStyleOption) {
        viewModelScope.launch {
            userPreferences.dataStore.edit { prefs ->
                prefs[UserPreferences.COVER_STYLE] = style.name
            }
        }
    }

    fun setButtonStyle(style: ButtonStyleOption) {
        viewModelScope.launch {
            userPreferences.dataStore.edit { prefs ->
                prefs[UserPreferences.BUTTON_STYLE] = style.name
            }
        }
    }

    fun addCustomFolder(path: String) {
        viewModelScope.launch {
            val current = customFoldersList()
            if (path !in current) {
                val updated = current + path
                userPreferences.dataStore.edit { prefs ->
                    prefs[UserPreferences.CUSTOM_SCAN_FOLDERS] = updated.joinToString("|")
                }
            }
        }
    }

    fun removeCustomFolder(path: String) {
        viewModelScope.launch {
            val current = customFoldersList().toMutableList()
            current.remove(path)
            userPreferences.dataStore.edit { prefs ->
                prefs[UserPreferences.CUSTOM_SCAN_FOLDERS] = current.joinToString("|")
            }
        }
    }

    fun setHighResEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setHighResEnabled(enabled)
        }
    }

    fun setCrossfadeEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setCrossfade(enabled, crossfadeDuration.value)
        }
    }

    fun setCrossfadeDuration(durationMs: Int) {
        viewModelScope.launch {
            settingsRepository.setCrossfade(crossfadeEnabled.value, durationMs)
        }
    }

    fun setVolumeNormalization(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setVolumeNormalization(enabled)
        }
    }

    fun setReplayGainMode(mode: com.musicplayer.premium.core.domain.repository.ReplayGainMode) {
        viewModelScope.launch {
            settingsRepository.setReplayGainMode(mode)
        }
    }

    private suspend fun customFoldersList(): List<String> {
        return try {
            val prefs = userPreferences.dataStore.data.first()
            val current = prefs[UserPreferences.CUSTOM_SCAN_FOLDERS] ?: ""
            if (current.isBlank()) emptyList() else current.split("|").filter { it.isNotBlank() }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
