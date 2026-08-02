package com.musicplayer.premium.core.data.repository

import com.musicplayer.premium.core.data.local.dao.SongDao
import com.musicplayer.premium.core.domain.model.Artist
import com.musicplayer.premium.core.domain.repository.ArtistRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ArtistRepositoryImpl @Inject constructor(
    private val songDao: SongDao
) : ArtistRepository {

    override fun getAllArtists(): Flow<List<Artist>> =
        songDao.getAllArtists().map { artistNames ->
            artistNames.map { name ->
                Artist(
                    id = name.hashCode().toString(),
                    name = name,
                    albumCount = 0,
                    songCount = 0
                )
            }
        }

    override fun getArtistByName(name: String): Flow<Artist?> {
        return songDao.getSongsByArtist(name).map { songs ->
            if (songs.isEmpty()) null
            else {
                val first = songs.first()
                Artist(
                    id = first.artist.hashCode().toString(),
                    name = first.artist,
                    albumCount = songs.distinctBy { it.album }.size,
                    songCount = songs.size,
                    coverArtPath = songs.firstOrNull { it.coverArtPath != null }?.coverArtPath
                )
            }
        }
    }

    override fun searchArtists(query: String): Flow<List<Artist>> =
        songDao.searchArtists(query).map { artistNames ->
            artistNames.map { name ->
                Artist(
                    id = name.hashCode().toString(),
                    name = name,
                    albumCount = 0,
                    songCount = 0
                )
            }
        }
}
