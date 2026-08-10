package com.musicplayer.premium.core.data.repository

import com.musicplayer.premium.core.data.local.dao.PlaylistDao
import com.musicplayer.premium.core.data.local.entity.PlaylistEntity
import com.musicplayer.premium.core.data.local.entity.PlaylistSongEntity
import com.musicplayer.premium.core.domain.model.Playlist
import com.musicplayer.premium.core.domain.model.FavoriteType
import com.musicplayer.premium.core.domain.repository.PlaylistRepository
import com.musicplayer.premium.core.data.mapper.toDomainModels
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlaylistRepositoryImpl @Inject constructor(
    private val playlistDao: PlaylistDao
) : PlaylistRepository {

    override fun getAllPlaylists(): Flow<List<Playlist>> =
        playlistDao.getAllPlaylists().map { entities ->
            entities.map { it.toDomainModel() }
        }

    override fun getPlaylistById(id: Long): Flow<Playlist?> =
        playlistDao.getPlaylistById(id).map { it?.toDomainModel() }

    override fun getSongsForPlaylist(playlistId: Long): Flow<List<com.musicplayer.premium.core.domain.model.Song>> =
        playlistDao.getSongsForPlaylist(playlistId).map { entities ->
            entities.toDomainModels()
        }

    override suspend fun createPlaylist(name: String, description: String?): Long {
        val entity = PlaylistEntity(
            name = name,
            description = description,
            dateCreated = System.currentTimeMillis(),
            dateModified = System.currentTimeMillis()
        )
        return playlistDao.createPlaylist(entity)
    }

    override suspend fun updatePlaylist(playlist: Playlist) {
        playlistDao.updatePlaylist(playlist.toEntity())
    }

    override suspend fun deletePlaylist(playlistId: Long) {
        playlistDao.deletePlaylist(playlistId)
    }

    override suspend fun addSongToPlaylist(playlistId: Long, songId: Long, position: Int?) {
        val existingIds = playlistDao.getSongIdsForPlaylist(playlistId).first()
        if (existingIds.contains(songId)) return

        val pos = position ?: playlistDao.getSongCount(playlistId)
        val entry = PlaylistSongEntity(
            playlistId = playlistId,
            songId = songId,
            position = pos,
            dateAdded = System.currentTimeMillis()
        )
        playlistDao.addSongToPlaylist(entry)
    }

    override suspend fun addSongsToPlaylist(playlistId: Long, songIds: List<Long>) {
        val existingIds = playlistDao.getSongIdsForPlaylist(playlistId).first().toSet()
        val filteredSongIds = songIds.filter { !existingIds.contains(it) }.distinct()
        if (filteredSongIds.isEmpty()) return

        val startPos = playlistDao.getSongCount(playlistId)
        val timestamp = System.currentTimeMillis()
        val entries = filteredSongIds.mapIndexed { index, songId ->
            PlaylistSongEntity(
                playlistId = playlistId,
                songId = songId,
                position = startPos + index,
                dateAdded = timestamp
            )
        }
        playlistDao.addSongsToPlaylist(entries)
    }

    override suspend fun removeSongFromPlaylist(playlistId: Long, songId: Long) {
        playlistDao.removeSongFromPlaylist(playlistId, songId)
    }

    override suspend fun reorderPlaylist(playlistId: Long, songIds: List<Long>) {
        // Clear all entries and re-insert to preserve exact specified order and duplicates
        playlistDao.clearPlaylist(playlistId)
        if (songIds.isNotEmpty()) {
            val timestamp = System.currentTimeMillis()
            val entries = songIds.mapIndexed { index, songId ->
                PlaylistSongEntity(
                    playlistId = playlistId,
                    songId = songId,
                    position = index,
                    dateAdded = timestamp
                )
            }
            playlistDao.addSongsToPlaylist(entries)
        }
    }

    override suspend fun duplicatePlaylist(playlistId: Long, newName: String): Long {
        val original = playlistDao.getPlaylistById(playlistId).first()
        val entity = PlaylistEntity(
            name = newName,
            description = original?.description,
            isSmart = original?.isSmart ?: false,
            smartRulesJson = original?.smartRulesJson,
            dateCreated = System.currentTimeMillis(),
            dateModified = System.currentTimeMillis()
        )
        val newId = playlistDao.createPlaylist(entity)

        val currentIds = playlistDao.getSongIdsForPlaylist(playlistId).first()
        currentIds.forEachIndexed { index, songId ->
            val entry = PlaylistSongEntity(
                playlistId = newId,
                songId = songId,
                position = index,
                dateAdded = System.currentTimeMillis()
            )
            playlistDao.addSongToPlaylist(entry)
        }

        return newId
    }

    override suspend fun mergePlaylists(targetId: Long, sourceId: Long) {
        val sourceSongs = playlistDao.getSongIdsForPlaylist(sourceId).first()
        val existingCount = playlistDao.getSongCount(targetId)
        sourceSongs.forEachIndexed { index, songId ->
            val entry = PlaylistSongEntity(
                playlistId = targetId,
                songId = songId,
                position = existingCount + index,
                dateAdded = System.currentTimeMillis()
            )
            playlistDao.addSongToPlaylist(entry)
        }
    }

    override suspend fun setPlaylistFavorite(playlistId: Long, isFavorite: Boolean, type: FavoriteType?) {
        playlistDao.setFavorite(playlistId, isFavorite, type?.name)
    }
}

private fun PlaylistEntity.toDomainModel() = Playlist(
    id = id,
    name = name,
    description = description,
    coverArtPath = coverArtPath,
    isSmart = isSmart,
    songCount = songCount,
    durationMs = durationMs,
    dateCreated = dateCreated,
    dateModified = dateModified,
    isFavorite = isFavorite,
    favoriteType = favoriteType?.let { FavoriteType.valueOf(it) }
)

private fun Playlist.toEntity() = PlaylistEntity(
    id = id,
    name = name,
    description = description,
    coverArtPath = coverArtPath,
    isSmart = isSmart,
    songCount = songCount,
    durationMs = durationMs,
    dateCreated = dateCreated,
    dateModified = dateModified,
    isFavorite = isFavorite,
    favoriteType = favoriteType?.name
)
