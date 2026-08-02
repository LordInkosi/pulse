package com.musicplayer.premium.core.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "songs",
    indices = [
        Index(value = ["title"]),
        Index(value = ["artist"]),
        Index(value = ["album_id"]),
        Index(value = ["genre"]),
        Index(value = ["is_favorite"]),
        Index(value = ["date_added"]),
        Index(value = ["play_count"]),
        Index(value = ["year"]),
        Index(value = ["format"]),
        Index(value = ["file_path"], unique = true)
    ]
)
data class SongEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val artist: String,
    val album: String,
    @ColumnInfo(name = "album_id") val albumId: Long = 0,
    @ColumnInfo(name = "album_artist") val albumArtist: String? = null,
    @ColumnInfo(name = "track_number") val trackNumber: Int = 0,
    @ColumnInfo(name = "disc_number") val discNumber: Int = 1,
    @ColumnInfo(name = "duration_ms") val durationMs: Long = 0,
    val genre: String? = null,
    val year: Int? = null,
    val composer: String? = null,
    val comment: String? = null,
    val lyrics: String? = null,
    val bpm: Int? = null,
    val copyright: String? = null,
    val format: String = "unknown",
    val bitrate: Int? = null,
    @ColumnInfo(name = "sample_rate") val sampleRate: Int? = null,
    @ColumnInfo(name = "file_path") val filePath: String,
    @ColumnInfo(name = "file_size") val fileSize: Long = 0,
    @ColumnInfo(name = "date_added") val dateAdded: Long = 0,
    @ColumnInfo(name = "date_modified") val dateModified: Long = 0,
    @ColumnInfo(name = "play_count") val playCount: Int = 0,
    @ColumnInfo(name = "last_played") val lastPlayed: Long? = null,
    @ColumnInfo(name = "is_favorite") val isFavorite: Boolean = false,
    @ColumnInfo(name = "cover_art_path") val coverArtPath: String? = null
)
