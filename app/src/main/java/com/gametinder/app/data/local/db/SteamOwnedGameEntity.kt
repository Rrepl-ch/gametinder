package com.gametinder.app.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "steam_owned_games")
data class SteamOwnedGameEntity(
    @PrimaryKey val appId: Int,
    val name: String,
    val normalizedName: String,
    val playtimeForeverMinutes: Int,
    val playtime2WeeksMinutes: Int,
    val imgIconUrl: String?,
    val lastSyncedAt: Long
)
