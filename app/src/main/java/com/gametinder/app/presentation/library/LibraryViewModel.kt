package com.gametinder.app.presentation.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gametinder.app.core.common.ApiResult
import com.gametinder.app.domain.model.GameCard
import com.gametinder.app.domain.model.SteamProfile
import com.gametinder.app.domain.model.SwipeStatus
import com.gametinder.app.domain.model.TasteStats
import com.gametinder.app.domain.repository.LibraryRepository
import com.gametinder.app.domain.repository.SettingsRepository
import com.gametinder.app.domain.repository.SteamRepository
import com.gametinder.app.domain.usecase.SyncSteamLibraryUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LibraryUiState(
    val selectedTab: SwipeStatus = SwipeStatus.LIKED,
    val searchQuery: String = "",
    val games: List<GameCard> = emptyList(),
    val stats: TasteStats = TasteStats(),
    val steamProfile: SteamProfile? = null,
    val isRefreshingSteam: Boolean = false,
    val selectedGameForDetail: GameCard? = null,
    val message: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class LibraryViewModel(
    private val libraryRepository: LibraryRepository,
    private val steamRepository: SteamRepository,
    private val settingsRepository: SettingsRepository,
    private val syncSteamLibrary: SyncSteamLibraryUseCase
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(SwipeStatus.LIKED)
    private val _searchQuery = MutableStateFlow("")
    private val _uiState = MutableStateFlow(LibraryUiState())
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(_selectedTab, _searchQuery) { tab, query -> tab to query }
                .flatMapLatest { (tab, query) -> libraryRepository.observeGames(tab, query) }
                .collect { list ->
                    _uiState.update { it.copy(games = list) }
                }
        }
        viewModelScope.launch {
            libraryRepository.observeStats().collect { stats ->
                _uiState.update { it.copy(stats = stats) }
            }
        }
        viewModelScope.launch {
            steamRepository.observeSteamProfile().collect { profile ->
                _uiState.update { it.copy(steamProfile = profile) }
            }
        }
    }

    fun selectTab(status: SwipeStatus) {
        _selectedTab.value = status
        _uiState.update { it.copy(selectedTab = status) }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun moveGame(game: GameCard, targetStatus: SwipeStatus) {
        viewModelScope.launch {
            libraryRepository.updateStatus(game.id, targetStatus)
            val dest = if (targetStatus == SwipeStatus.LIKED) "«Понравились»" else "«Пропущенные»"
            _uiState.update { it.copy(message = "«${game.title}» → $dest") }
        }
    }

    fun deleteGame(game: GameCard) {
        viewModelScope.launch {
            libraryRepository.deleteGame(game.id)
            _uiState.update {
                it.copy(
                    selectedGameForDetail = if (it.selectedGameForDetail?.id == game.id) null else it.selectedGameForDetail,
                    message = "Удалено: ${game.title}"
                )
            }
        }
    }

    fun refreshSteamLibrary() {
        viewModelScope.launch {
            val settings = settingsRepository.getSettings()
            val url = settings.steamProfileUrl.ifBlank { _uiState.value.steamProfile?.profileUrl.orEmpty() }
            if (url.isBlank()) {
                _uiState.update { it.copy(message = "Укажи ссылку на Steam-профиль в Настройках.") }
                return@launch
            }
            _uiState.update { it.copy(isRefreshingSteam = true) }
            when (val res = syncSteamLibrary(url)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isRefreshingSteam = false,
                            message = "Steam обновлён: ${res.data.ownedGamesCount} игр"
                        )
                    }
                }
                is ApiResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isRefreshingSteam = false,
                            message = res.error.message
                        )
                    }
                }
            }
        }
    }

    fun openDetail(game: GameCard) {
        _uiState.update { it.copy(selectedGameForDetail = game) }
    }

    fun closeDetail() {
        _uiState.update { it.copy(selectedGameForDetail = null) }
    }

    fun consumeMessage() {
        _uiState.update { it.copy(message = null) }
    }
}
