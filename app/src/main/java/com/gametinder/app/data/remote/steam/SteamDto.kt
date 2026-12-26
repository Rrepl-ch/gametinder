package com.gametinder.app.data.remote.steam

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// --- Steam Web API ---

@Serializable
data class SteamResolveVanityEnvelope(
    val response: SteamResolveVanityResponse? = null
)

@Serializable
data class SteamResolveVanityResponse(
    val success: Int = 0,
    val steamid: String? = null,
    val message: String? = null
)

@Serializable
data class SteamOwnedGamesEnvelope(
    val response: SteamOwnedGamesResponse? = null
)

@Serializable
data class SteamOwnedGamesResponse(
    @SerialName("game_count") val gameCount: Int = 0,
    val games: List<SteamOwnedGameDto>? = null
)

@Serializable
data class SteamOwnedGameDto(
    val appid: Int,
    val name: String? = null,
    @SerialName("playtime_forever") val playtimeForever: Int = 0,
    @SerialName("playtime_2weeks") val playtime2Weeks: Int = 0,
    @SerialName("img_icon_url") val imgIconUrl: String? = null
)

@Serializable
data class SteamPlayerSummariesEnvelope(
    val response: SteamPlayerSummariesResponse? = null
)

@Serializable
data class SteamPlayerSummariesResponse(
    val players: List<SteamPlayerDto> = emptyList()
)

@Serializable
data class SteamPlayerDto(
    val steamid: String,
    val personaname: String = "Steam Player",
    val profileurl: String = "",
    val avatarfull: String = "",
    val communityvisibilitystate: Int = 0
)

// --- Steam Store API (public, no key needed) ---

@Serializable
data class SteamStoreSearchResponse(
    val total: Int = 0,
    val items: List<SteamStoreSearchItemDto> = emptyList()
)

@Serializable
data class SteamStoreSearchItemDto(
    val id: Int,
    val name: String,
    @SerialName("tiny_image") val tinyImage: String? = null
)

@Serializable
data class SteamAppDetailsEnvelope(
    val success: Boolean = false,
    val data: SteamAppDetailsDataDto? = null
)

@Serializable
data class SteamAppDetailsDataDto(
    @SerialName("steam_appid") val steamAppId: Int? = null,
    val name: String? = null,
    @SerialName("short_description") val shortDescription: String? = null,
    @SerialName("detailed_description") val detailedDescription: String? = null,
    @SerialName("header_image") val headerImage: String? = null,
    val screenshots: List<SteamStoreScreenshotDto> = emptyList(),
    val movies: List<SteamStoreMovieDto> = emptyList(),
    @SerialName("pc_requirements") val pcRequirements: kotlinx.serialization.json.JsonElement? = null,
    val metacritic: SteamStoreMetacriticDto? = null
)

@Serializable
data class SteamStoreScreenshotDto(
    @SerialName("path_full") val pathFull: String? = null,
    @SerialName("path_thumbnail") val pathThumbnail: String? = null
)

@Serializable
data class SteamStoreMovieDto(
    val id: Int? = null,
    val name: String? = null,
    val thumbnail: String? = null,
    val webm: SteamMovieFormatsDto? = null,
    val mp4: SteamMovieFormatsDto? = null,
    val highlight: Boolean = false
)

@Serializable
data class SteamMovieFormatsDto(
    @SerialName("480") val quality480: String? = null,
    val max: String? = null
)

@Serializable
data class SteamStoreMetacriticDto(
    val score: Int? = null,
    val url: String? = null
)
