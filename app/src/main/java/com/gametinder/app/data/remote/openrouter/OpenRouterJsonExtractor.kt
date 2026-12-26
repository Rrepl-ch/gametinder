package com.gametinder.app.data.remote.openrouter

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

object OpenRouterJsonExtractor {
    private val THINK_BLOCK_REGEX = Regex("<think>[\\s\\S]*?</think>", RegexOption.IGNORE_CASE)
    private val FENCE_REGEX = Regex("```(?:json)?\\s*([\\s\\S]*?)```", RegexOption.IGNORE_CASE)
    private val TRAILING_COMMA_REGEX = Regex(",\\s*([}\\]])")
    private val OBJECT_REGEX = Regex("\\{[^{}]*\\}")

    fun extractRecommendations(rawContent: String, json: Json): List<AiGameRecommendation> {
        val cleaned = rawContent
            .replace(THINK_BLOCK_REGEX, "")
            .trim()
        if (cleaned.isEmpty()) return emptyList()

        val candidates = buildList {
            add(cleaned)
            FENCE_REGEX.findAll(cleaned).forEach { match ->
                add(match.groupValues[1].trim())
            }
            val firstBracket = cleaned.indexOf('[')
            val lastBracket = cleaned.lastIndexOf(']')
            if (firstBracket != -1 && lastBracket > firstBracket) {
                add(cleaned.substring(firstBracket, lastBracket + 1))
            }
            val firstBrace = cleaned.indexOf('{')
            val lastBrace = cleaned.lastIndexOf('}')
            if (firstBrace != -1 && lastBrace > firstBrace) {
                add(cleaned.substring(firstBrace, lastBrace + 1))
            }
        }.map { it.replace(TRAILING_COMMA_REGEX, "$1").trim() }.distinct()

        for (candidate in candidates) {
            runCatching {
                json.decodeFromString<List<AiGameRecommendation>>(candidate)
            }.getOrNull()?.filter { it.title.isNotBlank() }?.takeIf { it.isNotEmpty() }?.let { return it }

            runCatching {
                val element = json.parseToJsonElement(candidate)
                when (element) {
                    is JsonArray -> element.mapNotNull { parseItem(it as? JsonObject) }
                    is JsonObject -> {
                        val array = listOf("games", "recommendations", "items", "results", "data")
                            .firstNotNullOfOrNull { key -> element[key] as? JsonArray }
                        if (array != null) {
                            array.mapNotNull { parseItem(it as? JsonObject) }
                        } else {
                            listOfNotNull(parseItem(element))
                        }
                    }
                    else -> emptyList()
                }
            }.getOrNull()?.takeIf { it.isNotEmpty() }?.let { return it }
        }

        // Recover complete objects if the JSON array was truncated before closing ']'
        val recovered = OBJECT_REGEX.findAll(cleaned).mapNotNull { match ->
            val objText = match.value.replace(TRAILING_COMMA_REGEX, "$1")
            runCatching {
                val obj = json.parseToJsonElement(objText) as? JsonObject
                parseItem(obj)
            }.getOrNull()
        }.toList()

        return recovered.distinctBy { it.title.lowercase().trim() }
    }

    private fun parseItem(obj: JsonObject?): AiGameRecommendation? {
        if (obj == null) return null
        val title = listOf("title", "name", "game", "game_title")
            .firstNotNullOfOrNull { key -> (obj[key] as? JsonPrimitive)?.contentOrNull?.trim() }
            ?.takeIf { it.isNotBlank() }
            ?: return null

        val year = (obj["year"] as? JsonPrimitive)?.contentOrNull
            ?.trim()
            ?.take(4)
            ?.toIntOrNull()

        val reason = listOf("ai_reason", "reason", "why", "description")
            .firstNotNullOfOrNull { key -> (obj[key] as? JsonPrimitive)?.contentOrNull?.trim() }
            .orEmpty()

        return AiGameRecommendation(
            title = title,
            year = year,
            aiReason = reason
        )
    }
}
