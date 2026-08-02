package com.musicplayer.premium.core.data.repository

import com.musicplayer.premium.core.data.local.dao.AlbumDao
import com.musicplayer.premium.core.data.local.dao.SongDao
import com.musicplayer.premium.core.data.local.entity.AlbumEntity
import com.musicplayer.premium.core.data.mapper.toDomainModel
import com.musicplayer.premium.core.data.mapper.toDomainModels
import com.musicplayer.premium.core.domain.model.Album
import com.musicplayer.premium.core.domain.repository.AlbumRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AlbumRepositoryImpl @Inject constructor(
    private val albumDao: AlbumDao,
    private val songDao: SongDao
) : AlbumRepository {

    override fun getAllAlbums(): Flow<List<Album>> =
        albumDao.getAllAlbums().map { it.toDomainModels() }

    override fun getAlbumById(id: Long): Flow<Album?> =
        albumDao.getAlbumById(id).map { it?.toDomainModel() }

    override fun getAlbumsByArtist(artist: String): Flow<List<Album>> =
        albumDao.getAlbumsByArtist(artist).map { it.toDomainModels() }

    override fun searchAlbums(query: String): Flow<List<Album>> =
        albumDao.searchAlbums(query).map { it.toDomainModels() }

    override suspend fun refreshAlbums() {
        val songs = songDao.getAllSongs().first()
        val albumMap = songs.groupBy { it.album to it.artist }
        val albumEntities = albumMap.map { (key, albumSongs) ->
            val (albumTitle, albumArtist) = key
            AlbumEntity(
                title = albumTitle,
                artist = albumArtist,
                year = albumSongs.firstOrNull { it.year != null }?.year,
                songCount = albumSongs.size,
                durationMs = albumSongs.sumOf { it.durationMs },
                coverArtPath = albumSongs.firstOrNull { it.coverArtPath != null }?.coverArtPath
            )
        }

        albumDao.deleteAll()
        albumDao.insertAll(albumEntities)

        albumEntities.forEach { album ->
            val albumId = albumDao.getIdByTitleAndArtist(album.title, album.artist) ?: return@forEach
            songDao.updateAlbumId(album.title, album.artist, albumId)
        }
    }
}
