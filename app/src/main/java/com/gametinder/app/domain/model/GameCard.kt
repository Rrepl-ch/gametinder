package com.gametinder.app.domain.model

data class GameCard(
    val id: String,
    val title: String,
    val year: Int?,
    val releaseDate: String?,
    val aiReason: String,
    val coverUrl: String?,
    val screenshots: List<String> = emptyList(),
    val videoUrl: String? = null,
    val shortDescription: String = "",
    val fullDescription: String = "",
    val genres: List<String> = emptyList(),
    val tags: List<String> = emptyList(),
    val metacriticScore: Int? = null,
    val rawgRating: Double? = null,
    val playtimeHours: Int? = null,
    val steamAppId: Int? = null,
    val steamUrl: String? = null,
    val metacriticUrl: String? = null,
    val minimumRequirements: String? = null,
    val recommendedRequirements: String? = null,
    val developers: List<String> = emptyList(),
    val publishers: List<String> = emptyList(),
    val status: SwipeStatus? = null,
    val swipedAt: Long? = null
) {
    val allSlides: List<MediaSlide>
        get() = buildList {
            if (!coverUrl.isNullOrBlank()) {
                add(MediaSlide.Image(coverUrl, isCover = true))
            }
            screenshots
                .filter { it.isNotBlank() && it != coverUrl }
                .distinct()
                .take(8)
                .forEach { add(MediaSlide.Image(it, isCover = false)) }
            if (!videoUrl.isNullOrBlank()) {
                add(MediaSlide.Video(videoUrl))
            }
            if (isEmpty()) {
                add(MediaSlide.Placeholder(title))
            }
        }

    val displayRating: String?
        get() = when {
            metacriticScore != null && metacriticScore > 0 -> "$metacriticScore"
            rawgRating != null && rawgRating > 0.0 -> String.format("%.1f", rawgRating)
            else -> null
        }

    val isMetacriticRating: Boolean
        get() = metacriticScore != null && metacriticScore > 0

    val resolvedSteamUrl: String
        get() = when {
            !steamUrl.isNullOrBlank() -> steamUrl
            steamAppId != null && steamAppId > 0 -> "https://store.steampowered.com/app/$steamAppId/"
            else -> "https://store.steampowered.com/search/?term=${java.net.URLEncoder.encode(title, "UTF-8")}"
        }

    val resolvedMetacriticUrl: String
        get() = if (!metacriticUrl.isNullOrBlank()) {
            metacriticUrl
        } else {
            val slug = title.lowercase()
                .replace(Regex("[^a-z0-9]+"), "-")
                .trim('-')
            "https://www.metacritic.com/game/$slug/"
        }
}

sealed interface MediaSlide {
    data class Image(val url: String, val isCover: Boolean) : MediaSlide
    data class Video(val url: String) : MediaSlide
    data class Placeholder(val title: String) : MediaSlide
}
