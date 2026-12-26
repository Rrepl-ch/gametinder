package com.gametinder.app.data.remote.rawg

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RawgGamesResponse(
    val count: Int = 0,
    val results: List<RawgGameSummaryDto> = emptyList()
)

@Serializable
data class RawgGameSummaryDto(
    val id: Int,
    val slug: String? = null,
    val name: String,
    val released: String? = null,
    @SerialName("background_image") val backgroundImage: String? = null,
    val rating: Double? = null,
    val metacritic: Int? = null,
    val playtime: Int? = null,
    val genres: List<RawgNamedItemDto> = emptyList(),
    val tags: List<RawgNamedItemDto> = emptyList(),
    @SerialName("short_screenshots") val shortScreenshots: List<RawgScreenshotDto> = emptyList()
)

@Serializable
data class RawgGameDetailsDto(
    val id: Int,
    val slug: String? = null,
    val name: String,
    val released: String? = null,
    @SerialName("description_raw") val descriptionRaw: String? = null,
    val description: String? = null,
    @SerialName("background_image") val backgroundImage: String? = null,
    @SerialName("background_image_additional") val backgroundImageAdditional: String? = null,
    val rating: Double? = null,
    val metacritic: Int? = null,
    @SerialName("metacritic_url") val metacriticUrl: String? = null,
    val playtime: Int? = null,
    val genres: List<RawgNamedItemDto> = emptyList(),
    val tags: List<RawgNamedItemDto> = emptyList(),
    val developers: List<RawgNamedItemDto> = emptyList(),
    val publishers: List<RawgNamedItemDto> = emptyList(),
    val platforms: List<RawgPlatformWrapperDto> = emptyList(),
    val stores: List<RawgStoreWrapperDto> = emptyList()
)

@Serializable
data class RawgNamedItemDto(
    val id: Int? = null,
    val name: String,
    val slug: String? = null
)

@Serializable
data class RawgPlatformWrapperDto(
    val platform: RawgPlatformInfoDto? = null,
    val requirements: RawgRequirementsDto? = null
)

@Serializable
data class RawgPlatformInfoDto(
    val id: Int? = null,
    val slug: String? = null,
    val name: String? = null
)

@Serializable
data class RawgRequirementsDto(
    val minimum: String? = null,
    val recommended: String? = null
)

@Serializable
data class RawgStoreWrapperDto(
    val url: String? = null,
    val store: RawgNamedItemDto? = null
)

@Serializable
data class RawgScreenshotsResponse(
    val results: List<RawgScreenshotDto> = emptyList()
)

@Serializable
data class RawgScreenshotDto(
    val id: Int? = null,
    val image: String? = null
)

@Serializable
data class RawgMoviesResponse(
    val results: List<RawgMovieDto> = emptyList()
)

@Serializable
data class RawgMovieDto(
    val id: Int? = null,
    val name: String? = null,
    val preview: String? = null,
    val data: RawgMovieDataDto? = null
)

@Serializable
data class RawgMovieDataDto(
    @SerialName("480") val quality480: String? = null,
    val max: String? = null
)
