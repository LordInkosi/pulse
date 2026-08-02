package com.musicplayer.premium.core.domain.repository

import kotlinx.coroutines.flow.Flow

interface GenreRepository {
    fun getAllGenres(): Flow<List<String>>
    fun getSongCountForGenre(genre: String): Flow<Int>
}
