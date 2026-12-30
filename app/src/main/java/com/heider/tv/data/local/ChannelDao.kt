package com.heider.tv.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ChannelDao {

    @Query(
        "SELECT * FROM channels ORDER BY " +
            "CASE " +
            "WHEN name LIKE '%360p%' OR name LIKE '%480p%' OR name LIKE '%540p%' OR name LIKE '%576p%' THEN 0 " +
            "WHEN name LIKE '%720p%' THEN 1 " +
            "WHEN name LIKE '%1080p%' THEN 3 " +
            "ELSE 2 " +
            "END ASC, " +
            "name ASC"
    )
    fun observeAllChannels(): Flow<List<ChannelEntity>>

    @Query("SELECT DISTINCT category FROM channels ORDER BY category ASC")
    fun observeCategories(): Flow<List<String>>

    @Query(
        "SELECT * FROM channels WHERE category = :category ORDER BY " +
            "CASE " +
            "WHEN name LIKE '%360p%' OR name LIKE '%480p%' OR name LIKE '%540p%' OR name LIKE '%576p%' THEN 0 " +
            "WHEN name LIKE '%720p%' THEN 1 " +
            "WHEN name LIKE '%1080p%' THEN 3 " +
            "ELSE 2 " +
            "END ASC, " +
            "name ASC"
    )
    fun observeChannelsByCategory(category: String): Flow<List<ChannelEntity>>

    @Query("SELECT * FROM channels WHERE isFavorite = 1 ORDER BY name ASC")
    fun observeFavorites(): Flow<List<ChannelEntity>>

    @Query("SELECT * FROM channels WHERE lastWatched > 0 ORDER BY lastWatched DESC LIMIT :limit")
    fun observeRecents(limit: Int = 30): Flow<List<ChannelEntity>>

    @Query("SELECT * FROM channels")
    suspend fun getAllChannels(): List<ChannelEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(channels: List<ChannelEntity>)

    @Query(
        "UPDATE channels SET isFavorite = :isFavorite " +
            "WHERE streamUrl = :streamUrl AND category = :category"
    )
    suspend fun updateFavorite(
        streamUrl: String,
        category: String,
        isFavorite: Boolean
    )

    @Query(
        "UPDATE channels SET lastWatched = :timestamp " +
            "WHERE streamUrl = :streamUrl AND category = :category"
    )
    suspend fun updateLastWatched(
        streamUrl: String,
        category: String,
        timestamp: Long
    )

    @Query("DELETE FROM channels")
    suspend fun deleteAll()
}
