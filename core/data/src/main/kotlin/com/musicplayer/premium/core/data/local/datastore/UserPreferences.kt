package com.musicplayer.premium.core.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    val dataStore: DataStore<Preferences> = context.dataStore

    companion object {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLORS = booleanPreferencesKey("dynamic_colors")
        val CROSSFADE_ENABLED = booleanPreferencesKey("crossfade_enabled")
        val CROSSFADE_DURATION = intPreferencesKey("crossfade_duration")
        val GAPLESS_PLAYBACK = booleanPreferencesKey("gapless_playback")
        val REPLAY_GAIN_MODE = stringPreferencesKey("replay_gain_mode")
        val VOLUME_NORMALIZATION = booleanPreferencesKey("volume_normalization")
        val EQUALIZER_PRESET = stringPreferencesKey("equalizer_preset")
        val SLEEP_TIMER_MINUTES = intPreferencesKey("sleep_timer_minutes")
        val PLAYBACK_SPEED = floatPreferencesKey("playback_speed")
        val LAST_PLAYED_SONG_ID = longPreferencesKey("last_played_song_id")
        val LAST_PLAYBACK_POSITION = longPreferencesKey("last_playback_position")
        val ACCENT_COLOR = stringPreferencesKey("accent_color")
        val PLAYER_STYLE = stringPreferencesKey("player_style")
        val COVER_STYLE = stringPreferencesKey("cover_style")
        val BUTTON_STYLE = stringPreferencesKey("button_style")
        val CUSTOM_SCAN_FOLDERS = stringPreferencesKey("custom_scan_folders")
        val HIGH_RES_ENABLED = booleanPreferencesKey("high_res_enabled")
    }
}
