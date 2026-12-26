package com.gametinder.app.data.remote.openrouter

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject

object OpenRouterJsonExtractor {
    private val FENCE_REGEX = Regex("```(?:json)?\\s*([\\s\\S]*?)```", RegexOption.IGNORE_CASE)

    fun extractRecommendations(rawContent: String, json: Json): List<AiGameRecommendation> {
        val candidates = buildList {
            val trimmed = rawContent.trim()
            add(trimmed)
            FENCE_REGEX.findAll(trimmed).forEach { match ->
                add(match.groupValues[1].trim())
            }
            val firstBracket = trimmed.indexOf('[')
            val lastBracket = trimmed.lastIndexOf(']')
            if (firstBracket != -1 && lastBracket > firstBracket) {
                add(trimmed.substring(firstBracket, lastBracket + 1))
            }
            val firstBrace = trimmed.indexOf('{')
            val lastBrace = trimmed.lastIndexOf('}')
            if (firstBrace != -1 && lastBrace > firstBrace) {
                add(trimmed.substring(firstBrace, lastBrace + 1))
            }
        }.distinct()

        for (candidate in candidates) {
            runCatching {
                json.decodeFromString<List<AiGameRecommendation>>(candidate)
            }.getOrNull()?.takeIf { it.isNotEmpty() }?.let { return it }

            runCatching {
                val element = json.parseToJsonElement(candidate)
                if (element is JsonObject) {
                    val array = element["games"]?.jsonArray
                        ?: element["recommendations"]?.jsonArray
                        ?: element["items"]?.jsonArray
                    if (array != null) {
                        array.map { item ->
                            val obj = item.jsonObject
                            AiGameRecommendation(
                                title = obj["title"]?.toString()?.trim('"').orEmpty(),
                                year = obj["year"]?.toString()?.trim('"')?.toIntOrNull(),
                                aiReason = obj["ai_reason"]?.toString()?.trim('"')
                                    ?: obj["reason"]?.toString()?.trim('"').orEmpty()
                            )
                        }.filter { it.title.isNotBlank() }
                    } else {
                        emptyList()
                    }
                } else {
                    emptyList()
                }
            }.getOrNull()?.takeIf { it.isNotEmpty() }?.let { return it }
        }

        return emptyList()
    }
}
