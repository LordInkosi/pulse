package com.musicplayer.premium.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.musicplayer.premium.core.data.local.dao.*
import com.musicplayer.premium.core.data.local.entity.*

@Database(
    entities = [
        SongEntity::class,
        AlbumEntity::class,
        PlaylistEntity::class,
        PlaylistSongEntity::class,
        PlayHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MusicPlayerDatabase : RoomDatabase() {
    abstract fun songDao(): SongDao
    abstract fun albumDao(): AlbumDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun playHistoryDao(): PlayHistoryDao
}
