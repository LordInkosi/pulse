package com.musicplayer.premium.core.backup.model

import kotlinx.serialization.Serializable

@Serializable
data class BackupData(
    val version: Int = 1,
    val timestamp: Long = System.currentTimeMillis(),
    val appVersion: String = "1.0.0",
    val playlists: List<BackupPlaylist> = emptyList(),
    val songs: List<BackupSong> = emptyList(),
    val favoriteSongPaths: List<String> = emptyList()
)

@Serializable
data class BackupPlaylist(
    val id: Long,
    val name: String,
    val description: String? = null,
    val isSmart: Boolean = false,
    val songPaths: List<String> = emptyList(),
    val dateCreated: Long = 0L,
    val dateModified: Long = 0L
)

@Serializable
data class BackupSong(
    val filePath: String,
    val title: String,
    val artist: String,
    val album: String,
    val genre: String? = null,
    val year: Int? = null,
    val isFavorite: Boolean = false,
    val playCount: Int = 0
)
