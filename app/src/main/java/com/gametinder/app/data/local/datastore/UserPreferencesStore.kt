package com.gametinder.app.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.gametinder.app.domain.model.FilterState
import com.gametinder.app.domain.model.SteamProfile
import com.gametinder.app.domain.repository.AppSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "gametinder_prefs")

class UserPreferencesStore(
    private val context: Context,
    private val json: Json
) {
    private object Keys {
        val OPENROUTER_API_KEY = stringPreferencesKey("openrouter_api_key")
        val OPENROUTER_MODEL = stringPreferencesKey("openrouter_model")
        val RAWG_API_KEY = stringPreferencesKey("rawg_api_key")
        val STEAM_API_KEY = stringPreferencesKey("steam_api_key")
        val STEAM_PROFILE_URL = stringPreferencesKey("steam_profile_url")
        val FILTER_STATE_JSON = stringPreferencesKey("filter_state_json")
        val IGNORED_UPDATE_VERSION = stringPreferencesKey("ignored_update_version")

        val STEAM_ID_64 = stringPreferencesKey("steam_id_64")
        val STEAM_PERSONA_NAME = stringPreferencesKey("steam_persona_name")
        val STEAM_AVATAR_URL = stringPreferencesKey("steam_avatar_url")
        val STEAM_PROFILE_RESOLVED_URL = stringPreferencesKey("steam_profile_resolved_url")
        val STEAM_OWNED_COUNT = intPreferencesKey("steam_owned_count")
        val STEAM_TOTAL_HOURS = intPreferencesKey("steam_total_hours")
        val STEAM_LAST_SYNCED_AT = longPreferencesKey("steam_last_synced_at")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            openRouterApiKey = prefs[Keys.OPENROUTER_API_KEY].orEmpty(),
            openRouterModel = prefs[Keys.OPENROUTER_MODEL].takeUnless { it.isNullOrBlank() }
                ?: AppSettings.DEFAULT_OPENROUTER_MODEL,
            rawgApiKey = prefs[Keys.RAWG_API_KEY].orEmpty(),
            steamApiKey = prefs[Keys.STEAM_API_KEY].orEmpty(),
            steamProfileUrl = prefs[Keys.STEAM_PROFILE_URL].orEmpty(),
            ignoredUpdateVersion = prefs[Keys.IGNORED_UPDATE_VERSION].orEmpty()
        )
    }

    val filtersFlow: Flow<FilterState> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.FILTER_STATE_JSON]
        if (raw.isNullOrBlank()) {
            FilterState.EMPTY
        } else {
            runCatching { json.decodeFromString<FilterState>(raw) }.getOrDefault(FilterState.EMPTY)
        }
    }

    val steamProfileFlow: Flow<SteamProfile?> = context.dataStore.data.map { prefs ->
        val id = prefs[Keys.STEAM_ID_64]
        if (id.isNullOrBlank()) {
            null
        } else {
            SteamProfile(
                steamId64 = id,
                personaName = prefs[Keys.STEAM_PERSONA_NAME].orEmpty(),
                avatarUrl = prefs[Keys.STEAM_AVATAR_URL].orEmpty(),
                profileUrl = prefs[Keys.STEAM_PROFILE_RESOLVED_URL].orEmpty(),
                ownedGamesCount = prefs[Keys.STEAM_OWNED_COUNT] ?: 0,
                totalPlaytimeHours = prefs[Keys.STEAM_TOTAL_HOURS] ?: 0,
                lastSyncedAt = prefs[Keys.STEAM_LAST_SYNCED_AT] ?: 0L
            )
        }
    }

    suspend fun getSettings(): AppSettings = settingsFlow.first()

    suspend fun getFilters(): FilterState = filtersFlow.first()

    suspend fun saveApiKeys(openRouterKey: String, rawgKey: String, steamKey: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.OPENROUTER_API_KEY] = openRouterKey.trim()
            prefs[Keys.RAWG_API_KEY] = rawgKey.trim()
            prefs[Keys.STEAM_API_KEY] = steamKey.trim()
        }
    }

    suspend fun saveOpenRouterModel(model: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.OPENROUTER_MODEL] = model.trim().ifBlank { AppSettings.DEFAULT_OPENROUTER_MODEL }
        }
    }

    suspend fun saveSteamProfileUrl(url: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.STEAM_PROFILE_URL] = url.trim()
        }
    }

    suspend fun saveFilters(filters: FilterState) {
        context.dataStore.edit { prefs ->
            prefs[Keys.FILTER_STATE_JSON] = json.encodeToString(filters)
        }
    }

    suspend fun ignoreUpdateVersion(version: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IGNORED_UPDATE_VERSION] = version
        }
    }

    suspend fun saveSteamProfile(profile: SteamProfile) {
        context.dataStore.edit { prefs ->
            prefs[Keys.STEAM_ID_64] = profile.steamId64
            prefs[Keys.STEAM_PERSONA_NAME] = profile.personaName
            prefs[Keys.STEAM_AVATAR_URL] = profile.avatarUrl
            prefs[Keys.STEAM_PROFILE_RESOLVED_URL] = profile.profileUrl
            prefs[Keys.STEAM_OWNED_COUNT] = profile.ownedGamesCount
            prefs[Keys.STEAM_TOTAL_HOURS] = profile.totalPlaytimeHours
            prefs[Keys.STEAM_LAST_SYNCED_AT] = profile.lastSyncedAt
        }
    }

    suspend fun clearSteamProfile() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.STEAM_ID_64)
            prefs.remove(Keys.STEAM_PERSONA_NAME)
            prefs.remove(Keys.STEAM_AVATAR_URL)
            prefs.remove(Keys.STEAM_PROFILE_RESOLVED_URL)
            prefs.remove(Keys.STEAM_OWNED_COUNT)
            prefs.remove(Keys.STEAM_TOTAL_HOURS)
            prefs.remove(Keys.STEAM_LAST_SYNCED_AT)
        }
    }
}
