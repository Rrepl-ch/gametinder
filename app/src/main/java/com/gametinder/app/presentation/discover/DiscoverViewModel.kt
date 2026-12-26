package com.gametinder.app.presentation.discover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gametinder.app.core.common.ApiResult
import com.gametinder.app.domain.model.FilterState
import com.gametinder.app.domain.model.GameCard
import com.gametinder.app.domain.model.SwipeStatus
import com.gametinder.app.domain.repository.SettingsRepository
import com.gametinder.app.domain.repository.SteamRepository
import com.gametinder.app.domain.usecase.FetchRecommendationsUseCase
import com.gametinder.app.domain.usecase.RecordSwipeUseCase
import com.gametinder.app.domain.usecase.UndoLastSwipeUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DiscoverViewModel(
    private val fetchRecommendations: FetchRecommendationsUseCase,
    private val recordSwipe: RecordSwipeUseCase,
    private val undoLastSwipe: UndoLastSwipeUseCase,
    private val settingsRepository: SettingsRepository,
    private val steamRepository: SteamRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DiscoverUiState())
    val uiState: StateFlow<DiscoverUiState> = _uiState.asStateFlow()

    private val sessionShownTitles = mutableSetOf<String>()
    private var fetchJob: Job? = null
    private var hasTriggeredInitialLoad = false

    init {
        viewModelScope.launch {
            settingsRepository.observeFilters().collect { savedFilters ->
                _uiState.update { it.copy(filters = savedFilters) }
            }
        }
        viewModelScope.launch {
            steamRepository.observeSteamProfile().collect { profile ->
                _uiState.update { it.copy(steamProfile = profile) }
            }
        }
        viewModelScope.launch {
            settingsRepository.observeSettings().collect { settings ->
                val ready = settings.openRouterApiKey.isNotBlank() && settings.rawgApiKey.isNotBlank()
                val previouslyReady = _uiState.value.hasApiKeys
                _uiState.update { it.copy(hasApiKeys = ready) }
                if (ready && (!hasTriggeredInitialLoad || (!previouslyReady && _uiState.value.cardStack.isEmpty()))) {
                    hasTriggeredInitialLoad = true
                    loadBatch(isReset = false)
                }
            }
        }
    }

    fun openFilterSheet() {
        _uiState.update { it.copy(isFilterSheetVisible = true) }
    }

    fun closeFilterSheet() {
        _uiState.update { it.copy(isFilterSheetVisible = false) }
    }

    fun applyFilters(newFilters: FilterState) {
        viewModelScope.launch {
            settingsRepository.saveFilters(newFilters)
            _uiState.update {
                it.copy(
                    filters = newFilters,
                    isFilterSheetVisible = false,
                    cardStack = emptyList(),
                    error = null
                )
            }
            loadBatch(isReset = true)
        }
    }

    fun resetFiltersToRandom() {
        applyFilters(FilterState(useSteamLibrary = _uiState.value.filters.useSteamLibrary))
    }

    fun swipeTopCard(status: SwipeStatus) {
        val currentStack = _uiState.value.cardStack
        val topCard = currentStack.firstOrNull() ?: return
        val remaining = currentStack.drop(1)

        _uiState.update {
            it.copy(
                cardStack = remaining,
                canUndo = true
            )
        }

        viewModelScope.launch {
            recordSwipe(topCard, status)
        }

        if (remaining.size < PREFETCH_THRESHOLD) {
            loadBatch(isReset = false)
        }
    }

    fun undo() {
        viewModelScope.launch {
            val restored = undoLastSwipe()
            if (restored != null) {
                _uiState.update { state ->
                    val updatedStack = listOf(restored) + state.cardStack.filterNot { it.id == restored.id }
                    state.copy(
                        cardStack = updatedStack,
                        canUndo = false,
                        snackbarMessage = "Возвращено: ${restored.title}"
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        canUndo = false,
                        snackbarMessage = "Нет действий для отмены"
                    )
                }
            }
        }
    }

    fun retry() {
        loadBatch(isReset = _uiState.value.cardStack.isEmpty())
    }

    fun openGameDetail(game: GameCard) {
        _uiState.update { it.copy(selectedGameForDetail = game) }
    }

    fun closeGameDetail() {
        _uiState.update { it.copy(selectedGameForDetail = null) }
    }

    fun swipeFromDetail(game: GameCard, status: SwipeStatus) {
        _uiState.update { it.copy(selectedGameForDetail = null) }
        val top = _uiState.value.cardStack.firstOrNull()
        if (top?.id == game.id) {
            swipeTopCard(status)
        } else {
            viewModelScope.launch {
                recordSwipe(game, status)
                _uiState.update {
                    it.copy(
                        snackbarMessage = if (status == SwipeStatus.LIKED) {
                            "Добавлено в «Понравились»: ${game.title}"
                        } else {
                            "Пропущено: ${game.title}"
                        }
                    )
                }
            }
        }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    private fun loadBatch(isReset: Boolean) {
        if (fetchJob?.isActive == true && !isReset) return
        fetchJob?.cancel()
        fetchJob = viewModelScope.launch {
            val showInitial = isReset || _uiState.value.cardStack.isEmpty()
            _uiState.update {
                it.copy(
                    isLoadingInitial = showInitial,
                    isPrefetching = !showInitial,
                    error = if (showInitial) null else it.error
                )
            }

            val currentStackTitles = _uiState.value.cardStack.map { it.title }
            val exclude = (sessionShownTitles + currentStackTitles).toSet()

            when (val result = fetchRecommendations(_uiState.value.filters, exclude)) {
                is ApiResult.Success -> {
                    val newGames = result.data.filter { game ->
                        _uiState.value.cardStack.none { it.id == game.id }
                    }
                    newGames.forEach { sessionShownTitles.add(it.title) }
                    _uiState.update { state ->
                        state.copy(
                            cardStack = state.cardStack + newGames,
                            isLoadingInitial = false,
                            isPrefetching = false,
                            error = null
                        )
                    }
                }
                is ApiResult.Failure -> {
                    _uiState.update { state ->
                        state.copy(
                            isLoadingInitial = false,
                            isPrefetching = false,
                            error = if (state.cardStack.isEmpty()) result.error else null,
                            snackbarMessage = if (state.cardStack.isNotEmpty()) result.error.message else null
                        )
                    }
                }
            }
        }
    }

    companion object {
        private const val PREFETCH_THRESHOLD = 3
    }
}
