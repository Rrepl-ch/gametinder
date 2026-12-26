package com.gametinder.app.domain.repository

import com.gametinder.app.domain.model.FilterState
import kotlinx.coroutines.flow.Flow

data class AppSettings(
    val openRouterApiKey: String = "",
    val openRouterModel: String = DEFAULT_OPENROUTER_MODEL,
    val rawgApiKey: String = "",
    val steamApiKey: String = "",
    val steamProfileUrl: String = "",
    val ignoredUpdateVersion: String = ""
) {
    companion object {
        const val DEFAULT_OPENROUTER_MODEL = "google/gemini-2.5-flash"
        val PRESET_MODELS = listOf(
            "google/gemini-2.5-flash" to "Gemini 2.5 Flash (Рекомендуемая)",
            "google/gemini-2.5-pro" to "Gemini 2.5 Pro",
            "openai/gpt-4o-mini" to "GPT-4o Mini",
            "openai/gpt-4o" to "GPT-4o",
            "anthropic/claude-3.5-haiku" to "Claude 3.5 Haiku",
            "deepseek/deepseek-chat-v3-0324" to "DeepSeek V3"
        )
    }
}

interface SettingsRepository {
    fun observeSettings(): Flow<AppSettings>
    fun observeFilters(): Flow<FilterState>
    suspend fun getSettings(): AppSettings
    suspend fun getFilters(): FilterState
    suspend fun saveApiKeys(openRouterKey: String, rawgKey: String, steamKey: String)
    suspend fun saveOpenRouterModel(model: String)
    suspend fun saveSteamProfileUrl(url: String)
    suspend fun saveFilters(filters: FilterState)
    suspend fun resetFilters()
    suspend fun ignoreUpdateVersion(version: String)
}
