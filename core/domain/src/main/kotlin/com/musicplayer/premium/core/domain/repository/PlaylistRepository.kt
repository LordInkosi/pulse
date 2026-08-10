package com.musicplayer.premium.core.domain.repository

import com.musicplayer.premium.core.domain.model.Playlist
import com.musicplayer.premium.core.domain.model.FavoriteType
import kotlinx.coroutines.flow.Flow

interface PlaylistRepository {
    fun getAllPlaylists(): Flow<List<Playlist>>
    fun getPlaylistById(id: Long): Flow<Playlist?>
    fun getSongsForPlaylist(playlistId: Long): Flow<List<com.musicplayer.premium.core.domain.model.Song>>
    suspend fun createPlaylist(name: String, description: String? = null): Long
    suspend fun updatePlaylist(playlist: Playlist)
    suspend fun deletePlaylist(playlistId: Long)
    suspend fun addSongToPlaylist(playlistId: Long, songId: Long, position: Int? = null)
    suspend fun addSongsToPlaylist(playlistId: Long, songIds: List<Long>)
    suspend fun removeSongFromPlaylist(playlistId: Long, songId: Long)
    suspend fun reorderPlaylist(playlistId: Long, songIds: List<Long>)
    suspend fun duplicatePlaylist(playlistId: Long, newName: String): Long
    suspend fun mergePlaylists(targetId: Long, sourceId: Long)
    suspend fun setPlaylistFavorite(playlistId: Long, isFavorite: Boolean, type: FavoriteType? = null)
}
