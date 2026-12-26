package com.gametinder.app.data.mapper

import com.gametinder.app.data.local.db.SteamOwnedGameEntity
import com.gametinder.app.data.local.db.SwipedGameEntity
import com.gametinder.app.domain.model.GameCard
import com.gametinder.app.domain.model.SteamOwnedGame
import com.gametinder.app.domain.model.SwipeStatus
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object TitleNormalizer {
    private val NON_ALNUM = Regex("[^a-zа-я0-9]+")

    fun normalize(title: String): String =
        title.lowercase()
            .replace("™", "")
            .replace("®", "")
            .replace(NON_ALNUM, " ")
            .trim()
}

class GameMappers(private val json: Json) {
    fun toEntity(game: GameCard, status: SwipeStatus, swipedAt: Long = System.currentTimeMillis()): SwipedGameEntity =
        SwipedGameEntity(
            id = game.id,
            title = game.title,
            normalizedTitle = TitleNormalizer.normalize(game.title),
            year = game.year,
            releaseDate = game.releaseDate,
            aiReason = game.aiReason,
            coverUrl = game.coverUrl,
            screenshotsJson = json.encodeToString(game.screenshots),
            videoUrl = game.videoUrl,
            shortDescription = game.shortDescription,
            fullDescription = game.fullDescription,
            genresJson = json.encodeToString(game.genres),
            tagsJson = json.encodeToString(game.tags),
            metacriticScore = game.metacriticScore,
            rawgRating = game.rawgRating,
            playtimeHours = game.playtimeHours,
            steamAppId = game.steamAppId,
            steamUrl = game.steamUrl,
            metacriticUrl = game.metacriticUrl,
            minimumRequirements = game.minimumRequirements,
            recommendedRequirements = game.recommendedRequirements,
            developersJson = json.encodeToString(game.developers),
            publishersJson = json.encodeToString(game.publishers),
            status = status.name,
            swipedAt = swipedAt
        )

    fun toDomain(entity: SwipedGameEntity): GameCard = GameCard(
        id = entity.id,
        title = entity.title,
        year = entity.year,
        releaseDate = entity.releaseDate,
        aiReason = entity.aiReason,
        coverUrl = entity.coverUrl,
        screenshots = decodeStringList(entity.screenshotsJson),
        videoUrl = entity.videoUrl,
        shortDescription = entity.shortDescription,
        fullDescription = entity.fullDescription,
        genres = decodeStringList(entity.genresJson),
        tags = decodeStringList(entity.tagsJson),
        metacriticScore = entity.metacriticScore,
        rawgRating = entity.rawgRating,
        playtimeHours = entity.playtimeHours,
        steamAppId = entity.steamAppId,
        steamUrl = entity.steamUrl,
        metacriticUrl = entity.metacriticUrl,
        minimumRequirements = entity.minimumRequirements,
        recommendedRequirements = entity.recommendedRequirements,
        developers = decodeStringList(entity.developersJson),
        publishers = decodeStringList(entity.publishersJson),
        status = runCatching { SwipeStatus.valueOf(entity.status) }.getOrNull(),
        swipedAt = entity.swipedAt
    )

    fun toSteamDomain(entity: SteamOwnedGameEntity): SteamOwnedGame = SteamOwnedGame(
        appId = entity.appId,
        name = entity.name,
        playtimeForeverMinutes = entity.playtimeForeverMinutes,
        playtime2WeeksMinutes = entity.playtime2WeeksMinutes
    )

    private fun decodeStringList(raw: String): List<String> =
        runCatching { json.decodeFromString<List<String>>(raw) }.getOrDefault(emptyList())
}
