package com.gametinder.app.data.repository

import com.gametinder.app.data.local.db.SwipedGameDao
import com.gametinder.app.data.mapper.GameMappers
import com.gametinder.app.domain.model.GameCard
import com.gametinder.app.domain.model.SwipeStatus
import com.gametinder.app.domain.model.TasteStats
import com.gametinder.app.domain.repository.LibraryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LibraryRepositoryImpl(
    private val dao: SwipedGameDao,
    private val mappers: GameMappers
) : LibraryRepository {

    override fun observeGames(status: SwipeStatus, query: String): Flow<List<GameCard>> {
        val trimmed = query.trim()
        val source = if (trimmed.isEmpty()) {
            dao.observeByStatus(status.name)
        } else {
            dao.searchByStatus(status.name, trimmed)
        }
        return source.map { list -> list.map(mappers::toDomain) }
    }

    override fun observeStats(): Flow<TasteStats> = dao.observeAll().map { all ->
        val domain = all.map(mappers::toDomain)
        val liked = domain.filter { it.status == SwipeStatus.LIKED }
        val skipped = domain.filter { it.status == SwipeStatus.SKIPPED }
        val topGenres = liked
            .flatMap { it.genres }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(5)
            .map { it.key to it.value }
        val ratings = liked.mapNotNull { it.metacriticScore?.toDouble() ?: it.rawgRating?.times(20.0) }
        val avgRating = if (ratings.isNotEmpty()) ratings.average() else null
        TasteStats(
            likedCount = liked.size,
            skippedCount = skipped.size,
            topGenres = topGenres,
            averageLikedRating = avgRating
        )
    }

    override suspend fun getGameById(id: String): GameCard? =
        dao.getById(id)?.let(mappers::toDomain)

    override suspend fun saveSwipe(game: GameCard, status: SwipeStatus) {
        dao.upsert(mappers.toEntity(game, status))
    }

    override suspend fun updateStatus(id: String, status: SwipeStatus) {
        dao.updateStatus(id, status.name, System.currentTimeMillis())
    }

    override suspend fun deleteGame(id: String) {
        dao.deleteById(id)
    }

    override suspend fun undoLastSwipe(): GameCard? {
        val last = dao.getLastSwiped() ?: return null
        dao.deleteById(last.id)
        return mappers.toDomain(last)
    }

    override suspend fun getRecentLikedTitles(limit: Int): List<String> =
        dao.getRecentTitlesByStatus(SwipeStatus.LIKED.name, limit)

    override suspend fun getRecentSkippedTitles(limit: Int): List<String> =
        dao.getRecentTitlesByStatus(SwipeStatus.SKIPPED.name, limit)

    override suspend fun getAllSwipedTitles(): Set<String> =
        dao.getAllTitles().toSet()

    override suspend fun clearHistory() {
        dao.clearAll()
    }
}
