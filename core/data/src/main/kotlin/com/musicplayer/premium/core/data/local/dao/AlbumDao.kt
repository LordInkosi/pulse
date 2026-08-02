package com.musicplayer.premium.core.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.musicplayer.premium.core.data.local.entity.AlbumEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AlbumDao {

    @Query("SELECT * FROM albums ORDER BY artist ASC, year ASC")
    fun getAllAlbums(): Flow<List<AlbumEntity>>

    @Query("SELECT * FROM albums WHERE id = :id")
    fun getAlbumById(id: Long): Flow<AlbumEntity?>

    @Query("SELECT * FROM albums WHERE artist = :artist ORDER BY year ASC")
    fun getAlbumsByArtist(artist: String): Flow<List<AlbumEntity>>

    @Query("SELECT * FROM albums WHERE title LIKE '%' || :query || '%' " +
           "OR artist LIKE '%' || :query || '%' ORDER BY title ASC")
    fun searchAlbums(query: String): Flow<List<AlbumEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(albums: List<AlbumEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(album: AlbumEntity): Long

    @Query("SELECT id FROM albums WHERE title = :title AND artist = :artist LIMIT 1")
    suspend fun getIdByTitleAndArtist(title: String, artist: String): Long?

    @Query("DELETE FROM albums")
    suspend fun deleteAll()
}
