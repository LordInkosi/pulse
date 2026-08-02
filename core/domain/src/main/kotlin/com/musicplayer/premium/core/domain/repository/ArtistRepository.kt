package com.musicplayer.premium.core.domain.repository

import com.musicplayer.premium.core.domain.model.Artist
import kotlinx.coroutines.flow.Flow

interface ArtistRepository {
    fun getAllArtists(): Flow<List<Artist>>
    fun getArtistByName(name: String): Flow<Artist?>
    fun searchArtists(query: String): Flow<List<Artist>>
}
