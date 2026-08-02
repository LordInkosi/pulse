package com.musicplayer.premium.core.data.repository

import com.musicplayer.premium.core.data.local.dao.SongDao
import com.musicplayer.premium.core.data.mapper.toDomainModel
import com.musicplayer.premium.core.data.mapper.toEntity
import com.musicplayer.premium.core.domain.model.AudioFormat
import com.musicplayer.premium.core.domain.model.Song
import com.musicplayer.premium.core.domain.repository.SongRepository
import com.musicplayer.premium.core.data.mapper.toDomainModels
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SongRepositoryImpl @Inject constructor(
    private val songDao: SongDao
) : SongRepository {

    override fun getAllSongs(): Flow<List<Song>> =
        songDao.getAllSongs().map { it.toDomainModels() }

    override fun getSongById(id: Long): Flow<Song?> =
        songDao.getSongById(id).map { it?.toDomainModel() }

    override suspend fun getSongByIdDirect(id: Long): Song? =
        songDao.getSongByIdDirect(id)?.toDomainModel()

    override fun getSongsByAlbum(albumId: Long): Flow<List<Song>> =
        songDao.getSongsByAlbum(albumId).map { it.toDomainModels() }

    override fun getSongsByArtist(artistName: String): Flow<List<Song>> =
        songDao.getSongsByArtist(artistName).map { it.toDomainModels() }

    override fun getSongsByGenre(genre: String): Flow<List<Song>> =
        songDao.getSongsByGenre(genre).map { it.toDomainModels() }

    override fun getSongsByYear(year: Int): Flow<List<Song>> =
        songDao.getSongsByYear(year).map { it.toDomainModels() }

    override fun getSongsByFormat(format: AudioFormat): Flow<List<Song>> =
        songDao.getSongsByFormat(format.extension).map { it.toDomainModels() }

    override fun getFavoriteSongs(): Flow<List<Song>> =
        songDao.getFavoriteSongs().map { it.toDomainModels() }

    override fun getRecentSongs(limit: Int): Flow<List<Song>> =
        songDao.getRecentSongs(limit).map { it.toDomainModels() }

    override fun getMostPlayedSongs(limit: Int): Flow<List<Song>> =
        songDao.getMostPlayedSongs(limit).map { it.toDomainModels() }

    override fun getRecentlyAddedSongs(limit: Int): Flow<List<Song>> =
        songDao.getRecentlyAddedSongs(limit).map { it.toDomainModels() }

    override fun searchSongs(query: String): Flow<List<Song>> =
        songDao.searchSongs(query).map { it.toDomainModels() }

    override suspend fun updateSong(song: Song) =
        songDao.update(song.toEntity())

    override suspend fun updateFavorite(songId: Long, isFavorite: Boolean) =
        songDao.updateFavorite(songId, isFavorite)

    override suspend fun incrementPlayCount(songId: Long) =
        songDao.incrementPlayCount(songId)

    override suspend fun deleteSong(songId: Long) =
        songDao.deleteById(songId)

    override suspend fun insertSong(song: Song): Long =
        songDao.insert(song.toEntity())

    override suspend fun insertSongs(songs: List<Song>) =
        songDao.insertAll(songs.map { it.toEntity() })
}
