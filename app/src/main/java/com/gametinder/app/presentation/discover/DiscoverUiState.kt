package com.gametinder.app.presentation.discover

import com.gametinder.app.core.common.AppError
import com.gametinder.app.domain.model.FilterState
import com.gametinder.app.domain.model.GameCard
import com.gametinder.app.domain.model.SteamProfile

data class DiscoverUiState(
    val cardStack: List<GameCard> = emptyList(),
    val isLoadingInitial: Boolean = false,
    val isPrefetching: Boolean = false,
    val error: AppError? = null,
    val filters: FilterState = FilterState.EMPTY,
    val isFilterSheetVisible: Boolean = false,
    val canUndo: Boolean = false,
    val hasApiKeys: Boolean = false,
    val steamProfile: SteamProfile? = null,
    val selectedGameForDetail: GameCard? = null,
    val snackbarMessage: String? = null
)
