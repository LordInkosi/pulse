package com.musicplayer.premium.core.domain.repository

import com.musicplayer.premium.core.domain.model.AudioFormat
import com.musicplayer.premium.core.domain.model.Song
import kotlinx.coroutines.flow.Flow

interface SongRepository {
    fun getAllSongs(): Flow<List<Song>>
    fun getSongById(id: Long): Flow<Song?>
    suspend fun getSongByIdDirect(id: Long): Song?
    fun getSongsByAlbum(albumId: Long): Flow<List<Song>>
    fun getSongsByArtist(artistName: String): Flow<List<Song>>
    fun getSongsByGenre(genre: String): Flow<List<Song>>
    fun getSongsByYear(year: Int): Flow<List<Song>>
    fun getSongsByFormat(format: AudioFormat): Flow<List<Song>>
    fun getFavoriteSongs(): Flow<List<Song>>
    fun getRecentSongs(limit: Int = 50): Flow<List<Song>>
    fun getMostPlayedSongs(limit: Int = 50): Flow<List<Song>>
    fun getRecentlyAddedSongs(limit: Int = 50): Flow<List<Song>>
    fun searchSongs(query: String): Flow<List<Song>>
    suspend fun updateSong(song: Song)
    suspend fun updateFavorite(songId: Long, isFavorite: Boolean)
    suspend fun incrementPlayCount(songId: Long)
    suspend fun deleteSong(songId: Long)
    suspend fun insertSong(song: Song): Long
    suspend fun insertSongs(songs: List<Song>)
}
