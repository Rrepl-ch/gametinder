package com.gametinder.app.data.repository

import com.gametinder.app.core.common.ApiResult
import com.gametinder.app.core.common.AppError
import com.gametinder.app.core.common.HtmlCleaner
import com.gametinder.app.data.mapper.TitleNormalizer
import com.gametinder.app.data.remote.openrouter.AiGameRecommendation
import com.gametinder.app.data.remote.openrouter.OpenRouterApi
import com.gametinder.app.data.remote.openrouter.OpenRouterChatRequest
import com.gametinder.app.data.remote.openrouter.OpenRouterJsonExtractor
import com.gametinder.app.data.remote.openrouter.OpenRouterMessage
import com.gametinder.app.data.remote.openrouter.OpenRouterReasoning
import com.gametinder.app.data.remote.rawg.RawgApi
import com.gametinder.app.data.remote.rawg.RawgGameSummaryDto
import com.gametinder.app.data.remote.steam.SteamStoreApi
import com.gametinder.app.domain.model.FilterState
import com.gametinder.app.domain.model.GameBudget
import com.gametinder.app.domain.model.GameCard
import com.gametinder.app.domain.repository.DiscoveryRepository
import com.gametinder.app.domain.repository.LibraryRepository
import com.gametinder.app.domain.repository.SettingsRepository
import com.gametinder.app.domain.repository.SteamRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.IOException
import java.net.SocketTimeoutException

class DiscoveryRepositoryImpl(
    private val openRouterApi: OpenRouterApi,
    private val rawgApi: RawgApi,
    private val steamStoreApi: SteamStoreApi,
    private val settingsRepository: SettingsRepository,
    private val libraryRepository: LibraryRepository,
    private val steamRepository: SteamRepository,
    private val json: Json
) : DiscoveryRepository {

    override suspend fun fetchNextBatch(
        filters: FilterState,
        excludeTitles: Set<String>
    ): ApiResult<List<GameCard>> = withContext(Dispatchers.IO) {
        val settings = settingsRepository.getSettings()
        if (settings.openRouterApiKey.isBlank()) {
            return@withContext ApiResult.Failure(
                AppError.MissingApiKey("Укажи OpenRouter API Key в Настройках, чтобы нейросеть подбирала игры.")
            )
        }
        if (settings.rawgApiKey.isBlank()) {
            return@withContext ApiResult.Failure(
                AppError.MissingApiKey("Укажи RAWG API Key в Настройках для загрузки обложек, скриншотов и описаний.")
            )
        }

        val recentLiked = libraryRepository.getRecentLikedTitles(20)
        val recentSkipped = libraryRepository.getRecentSkippedTitles(20)
        val allSwiped = libraryRepository.getAllSwipedTitles()

        val steamTop = if (filters.useSteamLibrary) steamRepository.getTopOwnedGames(25) else emptyList()
        val steamRecent = if (filters.useSteamLibrary) steamRepository.getRecentlyPlayedGames(10) else emptyList()
        val steamOwnedAll = if (filters.useSteamLibrary) steamRepository.getAllOwnedTitles() else emptySet()

        val allExcludedNormalized = buildSet {
            excludeTitles.forEach { add(TitleNormalizer.normalize(it)) }
            allSwiped.forEach { add(TitleNormalizer.normalize(it)) }
            steamOwnedAll.forEach { add(TitleNormalizer.normalize(it)) }
        }.filter { it.isNotBlank() }.toSet()

        val excludedDisplaySample = buildList {
            addAll(excludeTitles.take(40))
            addAll(allSwiped.take(40))
            addAll(steamTop.map { it.name })
            addAll(steamOwnedAll.take(60))
        }.distinct().take(120)

        val systemPrompt = buildSystemPrompt()
        val userPrompt = buildUserPrompt(
            filters = filters,
            steamTop = steamTop.map { "${it.name} (${"%.0f".format(it.playtimeHours)} ч)" },
            steamRecent = steamRecent.map { it.name },
            recentLiked = recentLiked,
            recentSkipped = recentSkipped,
            excludedTitles = excludedDisplaySample
        )

        val modelId = settings.openRouterModel.trim()
        val apiKeyHeader = "Bearer ${settings.openRouterApiKey.trim()}"
        val messages = listOf(
            OpenRouterMessage(role = "system", content = systemPrompt),
            OpenRouterMessage(role = "user", content = userPrompt)
        )

        val aiRecommendations = try {
            val firstAttempt = callOpenRouter(
                apiKeyHeader = apiKeyHeader,
                modelId = modelId,
                messages = messages,
                temperature = 0.85,
                maxTokens = 4096,
                useLowReasoning = shouldCapReasoning(modelId)
            )
            when (firstAttempt) {
                is OpenRouterCallResult.Error -> return@withContext ApiResult.Failure(firstAttempt.error)
                is OpenRouterCallResult.Success -> {
                    val parsed = OpenRouterJsonExtractor.extractRecommendations(firstAttempt.content, json)
                    if (parsed.isNotEmpty()) {
                        parsed
                    } else {
                        // Automatic retry with stricter prompt & bigger token budget
                        val retryMessages = messages + listOf(
                            OpenRouterMessage(
                                role = "user",
                                content = "Верни ТОЛЬКО чистый JSON-массив из 6 ПК-игр формата [{\"title\":\"English Title\",\"year\":2023,\"ai_reason\":\"Коротко на русском\"}]. Без markdown, без пояснений."
                            )
                        )
                        val secondAttempt = callOpenRouter(
                            apiKeyHeader = apiKeyHeader,
                            modelId = modelId,
                            messages = retryMessages,
                            temperature = 0.35,
                            maxTokens = 8192,
                            useLowReasoning = shouldCapReasoning(modelId)
                        )
                        when (secondAttempt) {
                            is OpenRouterCallResult.Error -> return@withContext ApiResult.Failure(secondAttempt.error)
                            is OpenRouterCallResult.Success -> {
                                val retryParsed = OpenRouterJsonExtractor.extractRecommendations(secondAttempt.content, json)
                                if (retryParsed.isEmpty()) {
                                    val preview = secondAttempt.content.trim().take(120)
                                        .ifBlank { "пустой ответ (finish_reason=${secondAttempt.finishReason ?: "?"})" }
                                    return@withContext ApiResult.Failure(
                                        AppError.Parsing(
                                            "Модель $modelId вернула нераспознаваемый ответ: $preview. Попробуй другую модель (например, openai/gpt-4o-mini) в Настройках."
                                        )
                                    )
                                }
                                retryParsed
                            }
                        }
                    }
                }
            }
        } catch (_: SocketTimeoutException) {
            return@withContext ApiResult.Failure(AppError.Network("Таймаут ответа от ИИ. Проверь интернет и попробуй снова."))
        } catch (_: IOException) {
            return@withContext ApiResult.Failure(AppError.Network("Нет подключения к интернету."))
        } catch (e: Exception) {
            return@withContext ApiResult.Failure(AppError.Unknown("Ошибка запроса к ИИ: ${e.localizedMessage ?: "сбой"}"))
        }

        val filteredRecs = aiRecommendations.filter { rec ->
            val norm = TitleNormalizer.normalize(rec.title)
            norm.isNotBlank() && norm !in allExcludedNormalized
        }.distinctBy { TitleNormalizer.normalize(it.title) }

        val enrichedCards = coroutineScope {
            filteredRecs.map { rec ->
                async {
                    enrichGame(rec, settings.rawgApiKey.trim())
                }
            }.awaitAll().filterNotNull()
        }

        if (enrichedCards.isEmpty()) {
            return@withContext ApiResult.Failure(
                AppError.Unknown("Не удалось загрузить данные об играх из RAWG. Проверь RAWG API Key или фильтры.")
            )
        }

        ApiResult.Success(enrichedCards)
    }

    private sealed interface OpenRouterCallResult {
        data class Success(val content: String, val finishReason: String?) : OpenRouterCallResult
        data class Error(val error: AppError) : OpenRouterCallResult
    }

    private fun shouldCapReasoning(modelId: String): Boolean {
        val m = modelId.lowercase()
        return m.contains("gemini-2.5") || m.contains("gemini-3") || m.contains("deepseek-r1")
    }

    private suspend fun callOpenRouter(
        apiKeyHeader: String,
        modelId: String,
        messages: List<OpenRouterMessage>,
        temperature: Double,
        maxTokens: Int,
        useLowReasoning: Boolean
    ): OpenRouterCallResult {
        val reasoning = if (useLowReasoning) OpenRouterReasoning(maxTokens = 256, exclude = true) else null
        var response = openRouterApi.chatCompletions(
            authorization = apiKeyHeader,
            request = OpenRouterChatRequest(
                model = modelId,
                messages = messages,
                temperature = temperature,
                maxTokens = maxTokens,
                reasoning = reasoning
            )
        )
        // If a provider rejects the `reasoning` parameter with HTTP 400, retry cleanly without it
        if (response.code() == 400 && reasoning != null) {
            response = openRouterApi.chatCompletions(
                authorization = apiKeyHeader,
                request = OpenRouterChatRequest(
                    model = modelId,
                    messages = messages,
                    temperature = temperature,
                    maxTokens = maxTokens,
                    reasoning = null
                )
            )
        }

        return when {
            response.code() == 401 || response.code() == 403 -> OpenRouterCallResult.Error(
                AppError.InvalidApiKey("Неверный OpenRouter API Key или доступ запрещён (HTTP ${response.code()}).")
            )
            response.code() == 429 -> OpenRouterCallResult.Error(
                AppError.RateLimited("Превышен лимит запросов к OpenRouter. Подожди немного и попробуй снова.")
            )
            !response.isSuccessful -> {
                val errText = response.errorBody()?.string().orEmpty().take(200)
                OpenRouterCallResult.Error(
                    AppError.Unknown("Ошибка OpenRouter (HTTP ${response.code()}): ${errText.ifBlank { "попробуй другую модель" }}")
                )
            }
            else -> {
                val body = response.body()
                if (body?.error != null) {
                    return OpenRouterCallResult.Error(
                        AppError.Unknown("OpenRouter: ${body.error.message ?: "неизвестная ошибка"}")
                    )
                }
                val choice = body?.choices?.firstOrNull()
                val text = choice?.message?.extractText().orEmpty()
                OpenRouterCallResult.Success(content = text, finishReason = choice?.finishReason)
            }
        }
    }

    private suspend fun enrichGame(
        rec: AiGameRecommendation,
        rawgApiKey: String
    ): GameCard? {
        val summary: RawgGameSummaryDto? = runCatching {
            val res = rawgApi.searchGames(apiKey = rawgApiKey, query = rec.title, pageSize = 5)
            if (res.code() == 401 || res.code() == 403) return null
            val list = res.body()?.results.orEmpty()
            pickBestRawgMatch(list, rec.title, rec.year)
        }.getOrNull()

        if (summary != null) {
            return coroutineScope {
                val detailsDeferred = async {
                    runCatching { rawgApi.getGameDetails(summary.id, rawgApiKey).body() }.getOrNull()
                }
                val screenshotsDeferred = async {
                    runCatching { rawgApi.getGameScreenshots(summary.id, rawgApiKey).body()?.results.orEmpty() }
                        .getOrDefault(emptyList())
                }
                val moviesDeferred = async {
                    runCatching { rawgApi.getGameMovies(summary.id, rawgApiKey).body()?.results.orEmpty() }
                        .getOrDefault(emptyList())
                }
                val details = detailsDeferred.await()
                val rawgScreenshots = screenshotsDeferred.await()
                val rawgMovies = moviesDeferred.await()

                var videoUrl = rawgMovies.firstNotNullOfOrNull { movie ->
                    movie.data?.quality480?.takeIf { it.isNotBlank() }
                        ?: movie.data?.max?.takeIf { it.isNotBlank() }
                }

                var steamAppId: Int? = details?.stores
                    ?.firstOrNull { it.store?.slug == "steam" || (it.url?.contains("store.steampowered.com") == true) }
                    ?.url
                    ?.let { extractSteamAppId(it) }

                val steamUrlFromRawg = details?.stores
                    ?.firstOrNull { it.store?.slug == "steam" || (it.url?.contains("store.steampowered.com") == true) }
                    ?.url

                val pcPlatform = details?.platforms?.firstOrNull {
                    it.platform?.slug == "pc" || it.platform?.id == 4
                }
                var minReq = HtmlCleaner.clean(pcPlatform?.requirements?.minimum).ifBlank { null }
                var recReq = HtmlCleaner.clean(pcPlatform?.requirements?.recommended).ifBlank { null }
                var steamShortRu: String? = null
                var steamScreenshots: List<String> = emptyList()

                // Fetch Steam Store details as fallback for video trailer, Russian description, or PC specs
                if (videoUrl.isNullOrBlank() || minReq.isNullOrBlank() || steamAppId == null) {
                    val steamData = fetchSteamFallback(steamAppId, details?.name ?: rec.title)
                    if (steamData != null) {
                        steamAppId = steamAppId ?: steamData.steamAppId
                        if (videoUrl.isNullOrBlank()) {
                            videoUrl = steamData.movies
                                .sortedByDescending { it.highlight }
                                .firstNotNullOfOrNull { movie ->
                                    (movie.mp4?.quality480 ?: movie.mp4?.max ?: movie.webm?.quality480 ?: movie.webm?.max)
                                        ?.replace("http://", "https://")
                                }
                        }
                        if (minReq.isNullOrBlank()) {
                            minReq = parseSteamRequirement(steamData.pcRequirements, "minimum")
                        }
                        if (recReq.isNullOrBlank()) {
                            recReq = parseSteamRequirement(steamData.pcRequirements, "recommended")
                        }
                        steamShortRu = HtmlCleaner.clean(steamData.shortDescription).ifBlank { null }
                        steamScreenshots = steamData.screenshots.mapNotNull { it.pathFull }
                    }
                }

                val screenshots = buildList {
                    rawgScreenshots.mapNotNullTo(this) { it.image }
                    summary.shortScreenshots.mapNotNullTo(this) { it.image }
                    details?.backgroundImageAdditional?.let { add(it) }
                    addAll(steamScreenshots)
                }.distinct().take(10)

                val rawDescription = steamShortRu
                    ?: details?.descriptionRaw?.takeIf { it.isNotBlank() }
                    ?: details?.description
                    ?: ""
                val fullCleanDescription = HtmlCleaner.clean(
                    details?.descriptionRaw?.takeIf { it.isNotBlank() }
                        ?: details?.description
                        ?: steamShortRu
                )
                val shortDesc = HtmlCleaner.toShortPreview(rawDescription, maxLength = 210)

                val releaseDate = details?.released ?: summary.released
                val year = releaseDate?.take(4)?.toIntOrNull() ?: rec.year
                val genres = (details?.genres?.takeIf { it.isNotEmpty() } ?: summary.genres).map { it.name }
                val tags = (details?.tags?.takeIf { it.isNotEmpty() } ?: summary.tags)
                    .map { it.name }
                    .filter { it.length in 2..24 }
                    .distinct()
                    .take(6)

                GameCard(
                    id = "rawg_${summary.id}",
                    title = details?.name ?: summary.name,
                    year = year,
                    releaseDate = releaseDate,
                    aiReason = rec.aiReason.ifBlank { "Подобрано ИИ под твои предпочтения и настроение." },
                    coverUrl = details?.backgroundImage ?: summary.backgroundImage,
                    screenshots = screenshots,
                    videoUrl = videoUrl,
                    shortDescription = shortDesc,
                    fullDescription = fullCleanDescription.ifBlank { shortDesc },
                    genres = genres,
                    tags = tags,
                    metacriticScore = details?.metacritic ?: summary.metacritic,
                    rawgRating = details?.rating ?: summary.rating,
                    playtimeHours = (details?.playtime ?: summary.playtime)?.takeIf { it > 0 },
                    steamAppId = steamAppId,
                    steamUrl = steamUrlFromRawg,
                    metacriticUrl = details?.metacriticUrl?.takeIf { it.isNotBlank() },
                    minimumRequirements = minReq,
                    recommendedRequirements = recReq,
                    developers = details?.developers?.map { it.name }.orEmpty(),
                    publishers = details?.publishers?.map { it.name }.orEmpty()
                )
            }
        }

        // Fallback entirely to Steam Store search if RAWG couldn't find the title
        val steamData = fetchSteamFallback(null, rec.title) ?: return null
        val screenshots = steamData.screenshots.mapNotNull { it.pathFull }.take(8)
        val videoUrl = steamData.movies
            .sortedByDescending { it.highlight }
            .firstNotNullOfOrNull { movie ->
                (movie.mp4?.quality480 ?: movie.mp4?.max ?: movie.webm?.quality480 ?: movie.webm?.max)
                    ?.replace("http://", "https://")
            }
        val fullDesc = HtmlCleaner.clean(steamData.detailedDescription ?: steamData.shortDescription)
        val shortDesc = HtmlCleaner.toShortPreview(steamData.shortDescription ?: fullDesc, maxLength = 210)
        return GameCard(
            id = "steam_${steamData.steamAppId ?: TitleNormalizer.normalize(rec.title).replace(' ', '_')}",
            title = steamData.name ?: rec.title,
            year = rec.year,
            releaseDate = rec.year?.toString(),
            aiReason = rec.aiReason.ifBlank { "Подобрано ИИ под твои предпочтения." },
            coverUrl = steamData.headerImage,
            screenshots = screenshots,
            videoUrl = videoUrl,
            shortDescription = shortDesc,
            fullDescription = fullDesc.ifBlank { shortDesc },
            metacriticScore = steamData.metacritic?.score,
            steamAppId = steamData.steamAppId,
            steamUrl = steamData.steamAppId?.let { "https://store.steampowered.com/app/$it/" },
            metacriticUrl = steamData.metacritic?.url,
            minimumRequirements = parseSteamRequirement(steamData.pcRequirements, "minimum"),
            recommendedRequirements = parseSteamRequirement(steamData.pcRequirements, "recommended")
        )
    }

    private suspend fun fetchSteamFallback(
        knownAppId: Int?,
        title: String
    ) = runCatching {
        val appId = knownAppId ?: run {
            val searchRes = steamStoreApi.searchStore(term = title).body()
            val items = searchRes?.items.orEmpty()
            val normTarget = TitleNormalizer.normalize(title)
            val best = items.firstOrNull { TitleNormalizer.normalize(it.name) == normTarget }
                ?: items.firstOrNull { TitleNormalizer.normalize(it.name).contains(normTarget) }
                ?: items.firstOrNull()
            best?.id
        } ?: return@runCatching null

        val detailsMap = steamStoreApi.getAppDetails(appId = appId).body() ?: return@runCatching null
        val env = detailsMap[appId.toString()] ?: detailsMap.values.firstOrNull()
        if (env?.success == true) env.data else null
    }.getOrNull()

    private fun parseSteamRequirement(element: kotlinx.serialization.json.JsonElement?, key: String): String? {
        if (element !is JsonObject) return null
        val raw = element[key]?.jsonPrimitive?.content ?: return null
        return HtmlCleaner.clean(raw).ifBlank { null }
    }

    private fun extractSteamAppId(url: String): Int? =
        Regex("/app/(\\d+)").find(url)?.groupValues?.getOrNull(1)?.toIntOrNull()

    private fun pickBestRawgMatch(
        results: List<RawgGameSummaryDto>,
        targetTitle: String,
        targetYear: Int?
    ): RawgGameSummaryDto? {
        if (results.isEmpty()) return null
        val normTarget = TitleNormalizer.normalize(targetTitle)
        return results.maxByOrNull { item ->
            var score = 0
            val normName = TitleNormalizer.normalize(item.name)
            if (normName == normTarget) score += 100
            else if (normName.startsWith(normTarget) || normTarget.startsWith(normName)) score += 60
            else if (normName.contains(normTarget)) score += 35
            val itemYear = item.released?.take(4)?.toIntOrNull()
            if (targetYear != null && itemYear == targetYear) score += 25
            if (!item.backgroundImage.isNullOrBlank()) score += 10
            if ((item.metacritic ?: 0) > 0) score += 5
            score
        }
    }

    private fun buildSystemPrompt(): String = """
        Ты — экспертный рекомендательный движок ПК-игр для приложения GameTinder.
        Твоя задача — подобрать от 6 до 8 реально существующих, качественных ПК-игр (доступных в Steam/PC), которые идеально подойдут пользователю.
        СТРОГИЕ ПРАВИЛА:
        1. Верни ТОЛЬКО валидный JSON-массив без markdown-обертки, без пояснений до или после JSON.
        2. Формат каждого элемента:
           {"title": "Exact Official English Title", "year": 2023, "ai_reason": "Короткое живое объяснение на русском (1 предложение, до 120 символов), почему игра зайдёт именно этому игроку"}
        3. Поле "title" должно быть официальным АНГЛИЙСКИМ названием игры для точного поиска в базе RAWG/Steam.
        4. Поле "ai_reason" строго на РУССКОМ языке.
        5. НИКОГДА не предлагай игры из списка исключений (библиотека Steam и уже свайпнутые игры).
        6. Не предлагай DLC, саундтреки или несуществующие игры. Чередуй культовые хиты и свежие жемчужины (инди и AA/AAA).
    """.trimIndent()

    private fun buildUserPrompt(
        filters: FilterState,
        steamTop: List<String>,
        steamRecent: List<String>,
        recentLiked: List<String>,
        recentSkipped: List<String>,
        excludedTitles: List<String>
    ): String = buildString {
        appendLine("Подбери 8 ПК-игр для свайп-ленты.")
        if (filters.isRandom && steamTop.isEmpty() && recentLiked.isEmpty()) {
            appendLine("Режим: ПОЛНЫЙ РАНДОМ — удиви разнообразной подборкой крутых ПК-игр разных жанров и эпох.")
        } else {
            appendLine("Критерии поиска:")
            if (filters.similarGames.isNotBlank()) appendLine("- Похоже на игры (Vibe Match): ${filters.similarGames}")
            if (filters.genres.isNotEmpty()) appendLine("- Жанры: ${filters.genres.joinToString { it.promptValue }}")
            filters.mode?.let { appendLine("- Режим игры: ${it.promptValue}") }
            filters.duration?.let { appendLine("- Длительность: ${it.promptValue}") }
            filters.era?.let { appendLine("- Год выхода / эпоха: ${it.promptValue}") }
            filters.mood?.let { appendLine("- Настроение (Vibe): ${it.promptValue}") }
            filters.pcSpec?.let { appendLine("- Требования к ПК: ${it.promptValue}") }
            if (filters.budget == GameBudget.FREE) appendLine("- Бюджет: СТРОГО Free-to-Play (бесплатные)")
            if (filters.freePrompt.isNotBlank()) appendLine("- Пожелание пользователя: ${filters.freePrompt}")
        }
        if (steamTop.isNotEmpty()) {
            appendLine("\nЛюбимые игры пользователя из Steam (ориентируйся на вкус, но НЕ предлагай их):")
            appendLine(steamTop.joinToString(", "))
        }
        if (steamRecent.isNotEmpty()) {
            appendLine("Недавно запускал в Steam: ${steamRecent.joinToString(", ")}")
        }
        if (recentLiked.isNotEmpty()) {
            appendLine("\nПользователь ЛАЙКНУЛ ранее (ориентируйся на вкус): ${recentLiked.joinToString(", ")}")
        }
        if (recentSkipped.isNotEmpty()) {
            appendLine("Пользователь ПРОПУСТИЛ ранее (избегай такого же): ${recentSkipped.joinToString(", ")}")
        }
        if (excludedTitles.isNotEmpty()) {
            appendLine("\nСТРОГО ИСКЛЮЧИ эти игры (уже есть в Steam или уже были показаны):")
            appendLine(excludedTitles.joinToString(", "))
        }
    }
}
