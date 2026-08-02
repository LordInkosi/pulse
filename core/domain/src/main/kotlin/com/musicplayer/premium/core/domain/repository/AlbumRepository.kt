package com.musicplayer.premium.core.domain.repository

import com.musicplayer.premium.core.domain.model.Album
import kotlinx.coroutines.flow.Flow

interface AlbumRepository {
    fun getAllAlbums(): Flow<List<Album>>
    fun getAlbumById(id: Long): Flow<Album?>
    fun getAlbumsByArtist(artist: String): Flow<List<Album>>
    fun searchAlbums(query: String): Flow<List<Album>>
    suspend fun refreshAlbums()
}
