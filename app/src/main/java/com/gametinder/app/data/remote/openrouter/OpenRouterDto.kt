package com.gametinder.app.data.remote.openrouter

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OpenRouterChatRequest(
    val model: String,
    val messages: List<OpenRouterMessage>,
    val temperature: Double = 0.85,
    @SerialName("max_tokens") val maxTokens: Int = 2000
)

@Serializable
data class OpenRouterMessage(
    val role: String,
    val content: String
)

@Serializable
data class OpenRouterChatResponse(
    val choices: List<OpenRouterChoice> = emptyList(),
    val error: OpenRouterApiError? = null
)

@Serializable
data class OpenRouterChoice(
    val message: OpenRouterMessage? = null
)

@Serializable
data class OpenRouterApiError(
    val message: String? = null,
    val code: Int? = null
)

@Serializable
data class AiGameRecommendation(
    val title: String,
    val year: Int? = null,
    @SerialName("ai_reason") val aiReason: String = ""
)
