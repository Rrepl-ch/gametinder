package com.gametinder.app.data.remote.openrouter

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

@Serializable
data class OpenRouterChatRequest(
    val model: String,
    val messages: List<OpenRouterMessage>,
    val temperature: Double = 0.85,
    @SerialName("max_tokens") val maxTokens: Int = 4096,
    val reasoning: OpenRouterReasoning? = null
)

@Serializable
data class OpenRouterReasoning(
    val effort: String? = null,
    @SerialName("max_tokens") val maxTokens: Int? = null,
    val exclude: Boolean? = null
)

@Serializable
data class OpenRouterMessage(
    val role: String,
    val content: String
)

@Serializable
data class OpenRouterResponseMessage(
    val role: String? = null,
    val content: JsonElement? = null,
    val reasoning: String? = null
) {
    fun extractText(): String {
        val el = content ?: return ""
        return when (el) {
            is JsonNull -> ""
            is JsonPrimitive -> el.contentOrNull.orEmpty()
            is JsonArray -> el.mapNotNull { part ->
                when (part) {
                    is JsonPrimitive -> part.contentOrNull
                    is JsonObject -> part["text"]?.let { (it as? JsonPrimitive)?.contentOrNull }
                    else -> null
                }
            }.joinToString("\n")
            is JsonObject -> el["text"]?.let { (it as? JsonPrimitive)?.contentOrNull }.orEmpty()
        }
    }
}

@Serializable
data class OpenRouterChatResponse(
    val choices: List<OpenRouterChoice> = emptyList(),
    val error: OpenRouterApiError? = null
)

@Serializable
data class OpenRouterChoice(
    val message: OpenRouterResponseMessage? = null,
    @SerialName("finish_reason") val finishReason: String? = null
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
