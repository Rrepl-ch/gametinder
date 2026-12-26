package com.gametinder.app.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface SteamOwnedGameDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(games: List<SteamOwnedGameEntity>)

    @Query("DELETE FROM steam_owned_games")
    suspend fun clearAll()

    @Transaction
    suspend fun replaceAll(games: List<SteamOwnedGameEntity>) {
        clearAll()
        if (games.isNotEmpty()) {
            insertAll(games)
        }
    }

    @Query("SELECT * FROM steam_owned_games ORDER BY playtimeForeverMinutes DESC LIMIT :limit")
    suspend fun getTopByPlaytime(limit: Int): List<SteamOwnedGameEntity>

    @Query(
        """
        SELECT * FROM steam_owned_games
        WHERE playtime2WeeksMinutes > 0
        ORDER BY playtime2WeeksMinutes DESC
        LIMIT :limit
        """
    )
    suspend fun getRecentlyPlayed(limit: Int): List<SteamOwnedGameEntity>

    @Query("SELECT name FROM steam_owned_games")
    suspend fun getAllTitles(): List<String>

    @Query("SELECT COUNT(*) FROM steam_owned_games")
    suspend fun count(): Int
}
