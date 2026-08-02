package com.musicplayer.premium.core.data.repository

import com.musicplayer.premium.core.data.local.dao.SongDao
import com.musicplayer.premium.core.domain.repository.GenreRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GenreRepositoryImpl @Inject constructor(
    private val songDao: SongDao
) : GenreRepository {

    override fun getAllGenres(): Flow<List<String>> =
        songDao.getAllGenres()

    override fun getSongCountForGenre(genre: String): Flow<Int> =
        songDao.getSongCountForGenre(genre)
}
