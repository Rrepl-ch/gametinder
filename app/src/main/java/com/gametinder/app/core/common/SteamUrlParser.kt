package com.gametinder.app.core.common

sealed interface ParsedSteamInput {
    data class SteamId64(val value: String) : ParsedSteamInput
    data class VanityUrl(val value: String) : ParsedSteamInput
}

object SteamUrlParser {
    private val STEAM_ID_64_REGEX = Regex("^7656\\d{13}$")
    private val PROFILES_URL_REGEX = Regex(
        pattern = "(?:https?://)?(?:www\\.)?steamcommunity\\.com/profiles/(\\d{17})(?:/.*|\\?.*)?$",
        option = RegexOption.IGNORE_CASE
    )
    private val VANITY_URL_REGEX = Regex(
        pattern = "(?:https?://)?(?:www\\.)?steamcommunity\\.com/id/([A-Za-z0-9_-]{2,64})(?:/.*|\\?.*)?$",
        option = RegexOption.IGNORE_CASE
    )
    private val RAW_VANITY_REGEX = Regex("^[A-Za-z0-9_-]{2,64}$")

    fun parse(rawInput: String): ParsedSteamInput? {
        val trimmed = rawInput.trim().trimEnd('/')
        if (trimmed.isEmpty()) return null

        PROFILES_URL_REGEX.find(trimmed)?.groupValues?.getOrNull(1)?.let { id ->
            if (STEAM_ID_64_REGEX.matches(id)) return ParsedSteamInput.SteamId64(id)
        }

        VANITY_URL_REGEX.find(trimmed)?.groupValues?.getOrNull(1)?.let { vanity ->
            return ParsedSteamInput.VanityUrl(vanity)
        }

        if (STEAM_ID_64_REGEX.matches(trimmed)) {
            return ParsedSteamInput.SteamId64(trimmed)
        }

        if (!trimmed.contains('/') && !trimmed.contains('.') && RAW_VANITY_REGEX.matches(trimmed)) {
            return ParsedSteamInput.VanityUrl(trimmed)
        }

        return null
    }
}
