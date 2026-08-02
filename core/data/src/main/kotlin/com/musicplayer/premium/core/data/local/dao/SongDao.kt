package com.musicplayer.premium.core.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.musicplayer.premium.core.data.local.entity.SongEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SongDao {

    @Query("SELECT * FROM songs ORDER BY title ASC")
    fun getAllSongs(): Flow<List<SongEntity>>

    @Query("SELECT * FROM songs WHERE id = :id")
    fun getSongById(id: Long): Flow<SongEntity?>

    @Query("SELECT * FROM songs WHERE id = :id")
    suspend fun getSongByIdDirect(id: Long): SongEntity?

    @Query("SELECT * FROM songs WHERE album_id = :albumId ORDER BY disc_number, track_number")
    fun getSongsByAlbum(albumId: Long): Flow<List<SongEntity>>

    @Query("UPDATE songs SET album_id = :albumId WHERE album = :albumTitle AND artist = :artist")
    suspend fun updateAlbumId(albumTitle: String, artist: String, albumId: Long)

    @Query("SELECT * FROM songs WHERE artist = :artist ORDER BY album, track_number")
    fun getSongsByArtist(artist: String): Flow<List<SongEntity>>

    @Query("SELECT * FROM songs WHERE genre = :genre ORDER BY title ASC")
    fun getSongsByGenre(genre: String): Flow<List<SongEntity>>

    @Query("SELECT * FROM songs WHERE year = :year ORDER BY title ASC")
    fun getSongsByYear(year: Int): Flow<List<SongEntity>>

    @Query("SELECT * FROM songs WHERE format = :format ORDER BY title ASC")
    fun getSongsByFormat(format: String): Flow<List<SongEntity>>

    @Query("SELECT * FROM songs WHERE is_favorite = 1 ORDER BY title ASC")
    fun getFavoriteSongs(): Flow<List<SongEntity>>

    @Query("SELECT * FROM songs ORDER BY last_played DESC LIMIT :limit")
    fun getRecentSongs(limit: Int): Flow<List<SongEntity>>

    @Query("SELECT * FROM songs ORDER BY play_count DESC LIMIT :limit")
    fun getMostPlayedSongs(limit: Int): Flow<List<SongEntity>>

    @Query("SELECT * FROM songs ORDER BY date_added DESC LIMIT :limit")
    fun getRecentlyAddedSongs(limit: Int): Flow<List<SongEntity>>

    @Query("SELECT * FROM songs WHERE title LIKE '%' || :query || '%' " +
           "OR artist LIKE '%' || :query || '%' " +
           "OR album LIKE '%' || :query || '%' " +
           "OR genre LIKE '%' || :query || '%' " +
           "ORDER BY title ASC")
    fun searchSongs(query: String): Flow<List<SongEntity>>

    @Query("SELECT DISTINCT artist FROM songs WHERE artist IS NOT NULL AND artist != '' ORDER BY artist ASC")
    fun getAllArtists(): Flow<List<String>>

    @Query("SELECT DISTINCT artist FROM songs WHERE artist LIKE '%' || :query || '%' ORDER BY artist ASC")
    fun searchArtists(query: String): Flow<List<String>>

    @Query("SELECT COUNT(*) FROM songs WHERE artist = :artist")
    fun getSongCountByArtist(artist: String): Flow<Int>

    @Query("SELECT COUNT(DISTINCT album) FROM songs WHERE artist = :artist")
    fun getAlbumCountByArtist(artist: String): Flow<Int>

    @Query("SELECT DISTINCT cover_art_path FROM songs WHERE artist = :artist AND cover_art_path IS NOT NULL LIMIT 1")
    fun getArtistCoverArt(artist: String): Flow<String?>

    @Query("SELECT DISTINCT genre FROM songs WHERE genre IS NOT NULL AND genre != '' ORDER BY genre ASC")
    fun getAllGenres(): Flow<List<String>>

    @Query("SELECT COUNT(*) FROM songs WHERE genre = :genre")
    fun getSongCountForGenre(genre: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(songs: List<SongEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(song: SongEntity): Long

    @Update
    suspend fun update(song: SongEntity)

    @Query("UPDATE songs SET is_favorite = :isFavorite WHERE id = :songId")
    suspend fun updateFavorite(songId: Long, isFavorite: Boolean)

    @Query("UPDATE songs SET play_count = play_count + 1, last_played = :timestamp WHERE id = :songId")
    suspend fun incrementPlayCount(songId: Long, timestamp: Long = System.currentTimeMillis())

    @Query("DELETE FROM songs WHERE id = :songId")
    suspend fun deleteById(songId: Long)

    @Query("DELETE FROM songs")
    suspend fun deleteAll()
}
