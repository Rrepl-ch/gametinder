package com.gametinder.app.domain.model

data class SteamProfile(
    val steamId64: String,
    val personaName: String,
    val avatarUrl: String,
    val profileUrl: String,
    val ownedGamesCount: Int,
    val totalPlaytimeHours: Int,
    val lastSyncedAt: Long
)

data class SteamOwnedGame(
    val appId: Int,
    val name: String,
    val playtimeForeverMinutes: Int,
    val playtime2WeeksMinutes: Int
) {
    val playtimeHours: Double
        get() = playtimeForeverMinutes / 60.0
}

data class TasteStats(
    val likedCount: Int = 0,
    val skippedCount: Int = 0,
    val topGenres: List<Pair<String, Int>> = emptyList(),
    val averageLikedRating: Double? = null
)
