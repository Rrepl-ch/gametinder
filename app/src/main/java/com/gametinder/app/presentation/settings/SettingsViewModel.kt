package com.gametinder.app.presentation.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import coil.Coil
import com.gametinder.app.BuildConfig
import com.gametinder.app.core.common.ApiResult
import com.gametinder.app.core.updater.AppUpdateManager
import com.gametinder.app.core.updater.UpdateState
import com.gametinder.app.domain.model.SteamProfile
import com.gametinder.app.domain.repository.AppSettings
import com.gametinder.app.domain.repository.LibraryRepository
import com.gametinder.app.domain.repository.SettingsRepository
import com.gametinder.app.domain.repository.SteamRepository
import com.gametinder.app.domain.usecase.SyncSteamLibraryUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class SettingsUiState(
    val openRouterApiKey: String = "",
    val openRouterModel: String = AppSettings.DEFAULT_OPENROUTER_MODEL,
    val rawgApiKey: String = "",
    val steamApiKey: String = "",
    val steamProfileUrl: String = "",
    val steamProfile: SteamProfile? = null,
    val isSyncingSteam: Boolean = false,
    val currentVersion: String = BuildConfig.VERSION_NAME,
    val updateState: UpdateState = UpdateState.Idle,
    val message: String? = null
)

class SettingsViewModel(
    private val context: Context,
    private val settingsRepository: SettingsRepository,
    private val libraryRepository: LibraryRepository,
    private val steamRepository: SteamRepository,
    private val syncSteamLibrary: SyncSteamLibraryUseCase,
    private val updateManager: AppUpdateManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val initial = settingsRepository.getSettings()
            _uiState.update {
                it.copy(
                    openRouterApiKey = initial.openRouterApiKey,
                    openRouterModel = initial.openRouterModel,
                    rawgApiKey = initial.rawgApiKey,
                    steamApiKey = initial.steamApiKey,
                    steamProfileUrl = initial.steamProfileUrl
                )
            }
        }
        viewModelScope.launch {
            steamRepository.observeSteamProfile().collect { profile ->
                _uiState.update { it.copy(steamProfile = profile) }
            }
        }
        viewModelScope.launch {
            updateManager.state.collect { state ->
                _uiState.update { it.copy(updateState = state) }
            }
        }
    }

    fun onOpenRouterKeyChange(v: String) = _uiState.update { it.copy(openRouterApiKey = v) }
    fun onRawgKeyChange(v: String) = _uiState.update { it.copy(rawgApiKey = v) }
    fun onSteamKeyChange(v: String) = _uiState.update { it.copy(steamApiKey = v) }
    fun onModelChange(v: String) = _uiState.update { it.copy(openRouterModel = v) }
    fun onSteamUrlChange(v: String) = _uiState.update { it.copy(steamProfileUrl = v) }

    fun saveAllSettings() {
        viewModelScope.launch {
            val s = _uiState.value
            settingsRepository.saveApiKeys(s.openRouterApiKey, s.rawgApiKey, s.steamApiKey)
            settingsRepository.saveOpenRouterModel(s.openRouterModel)
            settingsRepository.saveSteamProfileUrl(s.steamProfileUrl)
            _uiState.update { it.copy(message = "Настройки сохранены ✓") }
        }
    }

    fun syncSteam() {
        viewModelScope.launch {
            val s = _uiState.value
            settingsRepository.saveApiKeys(s.openRouterApiKey, s.rawgApiKey, s.steamApiKey)
            settingsRepository.saveSteamProfileUrl(s.steamProfileUrl)
            _uiState.update { it.copy(isSyncingSteam = true) }
            when (val res = syncSteamLibrary(s.steamProfileUrl)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSyncingSteam = false,
                            message = "Профиль ${res.data.personaName} подключён (${res.data.ownedGamesCount} игр)"
                        )
                    }
                }
                is ApiResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isSyncingSteam = false,
                            message = res.error.message
                        )
                    }
                }
            }
        }
    }

    fun unlinkSteam() {
        viewModelScope.launch {
            steamRepository.clearSteamData()
            _uiState.update { it.copy(message = "Steam-профиль отвязан") }
        }
    }

    fun checkUpdates() {
        viewModelScope.launch {
            val result = updateManager.checkForUpdates(silent = false)
            if (result is UpdateState.UpToDate) {
                _uiState.update { it.copy(message = "У тебя последняя версия (${result.currentVersion})") }
            } else if (result is UpdateState.Error) {
                _uiState.update { it.copy(message = result.message) }
            }
        }
    }

    @OptIn(coil.annotation.ExperimentalCoilApi::class)
    fun clearImageCache() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                runCatching {
                    Coil.imageLoader(context).memoryCache?.clear()
                    Coil.imageLoader(context).diskCache?.clear()
                    File(context.cacheDir, "updates").deleteRecursively()
                }
            }
            _uiState.update { it.copy(message = "Кэш изображений и временных файлов очищен") }
        }
    }

    fun resetSwipeHistory() {
        viewModelScope.launch {
            libraryRepository.clearHistory()
            _uiState.update { it.copy(message = "История свайпов полностью сброшена") }
        }
    }

    fun consumeMessage() = _uiState.update { it.copy(message = null) }
}
