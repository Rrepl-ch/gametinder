package com.gametinder.app.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SwipedGameDao {
    @Query("SELECT * FROM swiped_games WHERE status = :status ORDER BY swipedAt DESC")
    fun observeByStatus(status: String): Flow<List<SwipedGameEntity>>

    @Query("SELECT * FROM swiped_games ORDER BY swipedAt DESC")
    fun observeAll(): Flow<List<SwipedGameEntity>>

    @Query(
        """
        SELECT * FROM swiped_games
        WHERE status = :status AND (title LIKE '%' || :query || '%' OR genresJson LIKE '%' || :query || '%')
        ORDER BY swipedAt DESC
        """
    )
    fun searchByStatus(status: String, query: String): Flow<List<SwipedGameEntity>>

    @Query("SELECT * FROM swiped_games WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): SwipedGameEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: SwipedGameEntity)

    @Query("UPDATE swiped_games SET status = :status, swipedAt = :timestamp WHERE id = :id")
    suspend fun updateStatus(id: String, status: String, timestamp: Long)

    @Query("DELETE FROM swiped_games WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM swiped_games ORDER BY swipedAt DESC LIMIT 1")
    suspend fun getLastSwiped(): SwipedGameEntity?

    @Query("SELECT title FROM swiped_games WHERE status = :status ORDER BY swipedAt DESC LIMIT :limit")
    suspend fun getRecentTitlesByStatus(status: String, limit: Int): List<String>

    @Query("SELECT title FROM swiped_games")
    suspend fun getAllTitles(): List<String>

    @Query("DELETE FROM swiped_games")
    suspend fun clearAll()
}
