package com.musicplayer.premium.core.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.musicplayer.premium.core.data.local.entity.PlaylistEntity
import com.musicplayer.premium.core.data.local.entity.PlaylistSongEntity
import com.musicplayer.premium.core.data.local.entity.SongEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistDao {

    @Query("""
        SELECT p.id, p.name, p.description, p.is_smart, p.smart_rules_json, p.duration_ms, p.date_created, p.date_modified, p.is_favorite, p.favorite_type,
               COALESCE(p.cover_art_path, (
                   SELECT s.cover_art_path FROM songs s 
                   INNER JOIN playlist_songs ps2 ON s.id = ps2.song_id 
                   WHERE ps2.playlist_id = p.id 
                   ORDER BY ps2.position ASC LIMIT 1
               )) AS cover_art_path,
               COUNT(ps.id) AS song_count 
        FROM playlists p 
        LEFT JOIN playlist_songs ps ON p.id = ps.playlist_id 
        GROUP BY p.id 
        ORDER BY p.date_modified DESC
    """)
    fun getAllPlaylists(): Flow<List<PlaylistEntity>>

    @Query("""
        SELECT p.id, p.name, p.description, p.is_smart, p.smart_rules_json, p.duration_ms, p.date_created, p.date_modified, p.is_favorite, p.favorite_type,
               COALESCE(p.cover_art_path, (
                   SELECT s.cover_art_path FROM songs s 
                   INNER JOIN playlist_songs ps2 ON s.id = ps2.song_id 
                   WHERE ps2.playlist_id = p.id 
                   ORDER BY ps2.position ASC LIMIT 1
               )) AS cover_art_path,
               COUNT(ps.id) AS song_count 
        FROM playlists p 
        LEFT JOIN playlist_songs ps ON p.id = ps.playlist_id 
        WHERE p.id = :id
        GROUP BY p.id
    """)
    fun getPlaylistById(id: Long): Flow<PlaylistEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun createPlaylist(playlist: PlaylistEntity): Long

    @Update
    suspend fun updatePlaylist(playlist: PlaylistEntity)

    @Query("DELETE FROM playlists WHERE id = :playlistId")
    suspend fun deletePlaylist(playlistId: Long)

    // Playlist-Song relations
    @Query("""
        SELECT s.* FROM songs s
        INNER JOIN playlist_songs ps ON s.id = ps.song_id
        WHERE ps.playlist_id = :playlistId
        ORDER BY ps.position ASC
    """)
    fun getSongsForPlaylist(playlistId: Long): Flow<List<SongEntity>>

    @Query("SELECT song_id FROM playlist_songs WHERE playlist_id = :playlistId ORDER BY position ASC")
    fun getSongIdsForPlaylist(playlistId: Long): Flow<List<Long>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addSongToPlaylist(entry: PlaylistSongEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addSongsToPlaylist(entries: List<PlaylistSongEntity>)

    @Query("DELETE FROM playlist_songs WHERE id IN (SELECT id FROM playlist_songs WHERE playlist_id = :playlistId AND song_id = :songId LIMIT 1)")
    suspend fun removeSongFromPlaylist(playlistId: Long, songId: Long)

    @Query("DELETE FROM playlist_songs WHERE playlist_id = :playlistId")
    suspend fun clearPlaylist(playlistId: Long)

    @Query("""
        UPDATE playlist_songs SET position = :position 
        WHERE id = :playlistSongId
    """)
    suspend fun updateSongPosition(playlistSongId: Long, position: Int)
    
    @Query("SELECT id FROM playlist_songs WHERE playlist_id = :playlistId ORDER BY position ASC")
    suspend fun getPlaylistSongIdsOrdered(playlistId: Long): List<Long>

    @Query("SELECT COUNT(*) FROM playlist_songs WHERE playlist_id = :playlistId")
    suspend fun getSongCount(playlistId: Long): Int

    @Query("UPDATE playlists SET is_favorite = :isFavorite, favorite_type = :type WHERE id = :playlistId")
    suspend fun setFavorite(playlistId: Long, isFavorite: Boolean, type: String?)
}
