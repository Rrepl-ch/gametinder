package com.gametinder.app.domain.repository

import com.gametinder.app.domain.model.GameCard
import com.gametinder.app.domain.model.SwipeStatus
import com.gametinder.app.domain.model.TasteStats
import kotlinx.coroutines.flow.Flow

interface LibraryRepository {
    fun observeGames(status: SwipeStatus, query: String = ""): Flow<List<GameCard>>
    fun observeStats(): Flow<TasteStats>
    suspend fun getGameById(id: String): GameCard?
    suspend fun saveSwipe(game: GameCard, status: SwipeStatus)
    suspend fun updateStatus(id: String, status: SwipeStatus)
    suspend fun deleteGame(id: String)
    suspend fun undoLastSwipe(): GameCard?
    suspend fun getRecentLikedTitles(limit: Int = 20): List<String>
    suspend fun getRecentSkippedTitles(limit: Int = 20): List<String>
    suspend fun getAllSwipedTitles(): Set<String>
    suspend fun clearHistory()
}
