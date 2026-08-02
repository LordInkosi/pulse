package com.musicplayer.premium.core.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.musicplayer.premium.core.data.local.entity.PlayHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayHistoryDao {

    @Query("SELECT * FROM play_history ORDER BY played_at DESC LIMIT :limit")
    fun getRecentHistory(limit: Int = 100): Flow<List<PlayHistoryEntity>>

    @Query("SELECT * FROM play_history WHERE song_id = :songId ORDER BY played_at DESC")
    fun getHistoryForSong(songId: Long): Flow<List<PlayHistoryEntity>>

    @Insert
    suspend fun recordPlay(entry: PlayHistoryEntity)

    @Query("DELETE FROM play_history WHERE played_at < :before")
    suspend fun cleanOldHistory(before: Long)

    @Query("DELETE FROM play_history")
    suspend fun deleteAll()
}
