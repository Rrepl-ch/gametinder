package com.gametinder.app.domain.usecase

import com.gametinder.app.core.common.ApiResult
import com.gametinder.app.domain.model.FilterState
import com.gametinder.app.domain.model.GameCard
import com.gametinder.app.domain.model.SteamProfile
import com.gametinder.app.domain.model.SwipeStatus
import com.gametinder.app.domain.repository.DiscoveryRepository
import com.gametinder.app.domain.repository.LibraryRepository
import com.gametinder.app.domain.repository.SteamRepository

class FetchRecommendationsUseCase(
    private val discoveryRepository: DiscoveryRepository
) {
    suspend operator fun invoke(
        filters: FilterState,
        excludeTitles: Set<String>
    ): ApiResult<List<GameCard>> = discoveryRepository.fetchNextBatch(filters, excludeTitles)
}

class SyncSteamLibraryUseCase(
    private val steamRepository: SteamRepository
) {
    suspend operator fun invoke(profileInput: String): ApiResult<SteamProfile> =
        steamRepository.syncSteamLibrary(profileInput)
}

class RecordSwipeUseCase(
    private val libraryRepository: LibraryRepository
) {
    suspend operator fun invoke(game: GameCard, status: SwipeStatus) {
        libraryRepository.saveSwipe(game, status)
    }
}

class UndoLastSwipeUseCase(
    private val libraryRepository: LibraryRepository
) {
    suspend operator fun invoke(): GameCard? = libraryRepository.undoLastSwipe()
}
