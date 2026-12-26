package com.gametinder.app.domain.repository

import com.gametinder.app.core.common.ApiResult
import com.gametinder.app.domain.model.SteamOwnedGame
import com.gametinder.app.domain.model.SteamProfile
import kotlinx.coroutines.flow.Flow

interface SteamRepository {
    fun observeSteamProfile(): Flow<SteamProfile?>
    suspend fun syncSteamLibrary(profileInput: String): ApiResult<SteamProfile>
    suspend fun getTopOwnedGames(limit: Int = 25): List<SteamOwnedGame>
    suspend fun getRecentlyPlayedGames(limit: Int = 10): List<SteamOwnedGame>
    suspend fun getAllOwnedTitles(): Set<String>
    suspend fun clearSteamData()
}
