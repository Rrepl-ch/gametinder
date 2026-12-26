package com.gametinder.app.data.repository

import com.gametinder.app.data.local.datastore.UserPreferencesStore
import com.gametinder.app.domain.model.FilterState
import com.gametinder.app.domain.repository.AppSettings
import com.gametinder.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

class SettingsRepositoryImpl(
    private val prefsStore: UserPreferencesStore
) : SettingsRepository {
    override fun observeSettings(): Flow<AppSettings> = prefsStore.settingsFlow
    override fun observeFilters(): Flow<FilterState> = prefsStore.filtersFlow
    override suspend fun getSettings(): AppSettings = prefsStore.getSettings()
    override suspend fun getFilters(): FilterState = prefsStore.getFilters()
    override suspend fun saveApiKeys(openRouterKey: String, rawgKey: String, steamKey: String) =
        prefsStore.saveApiKeys(openRouterKey, rawgKey, steamKey)
    override suspend fun saveOpenRouterModel(model: String) = prefsStore.saveOpenRouterModel(model)
    override suspend fun saveSteamProfileUrl(url: String) = prefsStore.saveSteamProfileUrl(url)
    override suspend fun saveFilters(filters: FilterState) = prefsStore.saveFilters(filters)
    override suspend fun resetFilters() = prefsStore.saveFilters(FilterState.EMPTY)
    override suspend fun ignoreUpdateVersion(version: String) = prefsStore.ignoreUpdateVersion(version)
}
