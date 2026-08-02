package com.musicplayer.premium.core.common.util

object Constants {
    const val DATABASE_NAME = "music_player_premium.db"
    const val SHARED_PREFERENCES_NAME = "music_player_prefs"
    const val COIL_CACHE_NAME = "coil_cache"
    const val COIL_CACHE_MAX_SIZE = 50 * 1024 * 1024L
    const val BACKUP_FILE_EXTENSION = ".mppbackup"
    const val THUMBNAIL_MAX_SIZE = 512
    const val SEARCH_DEBOUNCE_MS = 300L
    const val DEFAULT_CROSSFADE_DURATION_MS = 2000
    const val SLEEP_TIMER_STEP_MS = 60_000L
    const val MAX_PLAY_HISTORY = 1000
    const val BATCH_INSERT_SIZE = 100
}
