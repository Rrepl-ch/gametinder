package com.gametinder.app.data.repository

import com.gametinder.app.core.common.ApiResult
import com.gametinder.app.core.common.AppError
import com.gametinder.app.core.common.ParsedSteamInput
import com.gametinder.app.core.common.SteamUrlParser
import com.gametinder.app.data.local.datastore.UserPreferencesStore
import com.gametinder.app.data.local.db.SteamOwnedGameDao
import com.gametinder.app.data.local.db.SteamOwnedGameEntity
import com.gametinder.app.data.mapper.GameMappers
import com.gametinder.app.data.mapper.TitleNormalizer
import com.gametinder.app.data.remote.steam.SteamWebApi
import com.gametinder.app.domain.model.SteamOwnedGame
import com.gametinder.app.domain.model.SteamProfile
import com.gametinder.app.domain.repository.SteamRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.IOException

class SteamRepositoryImpl(
    private val steamWebApi: SteamWebApi,
    private val steamOwnedGameDao: SteamOwnedGameDao,
    private val prefsStore: UserPreferencesStore,
    private val mappers: GameMappers
) : SteamRepository {

    override fun observeSteamProfile(): Flow<SteamProfile?> = prefsStore.steamProfileFlow

    override suspend fun syncSteamLibrary(profileInput: String): ApiResult<SteamProfile> =
        withContext(Dispatchers.IO) {
            val settings = prefsStore.getSettings()
            val apiKey = settings.steamApiKey.trim()
            if (apiKey.isBlank()) {
                return@withContext ApiResult.Failure(
                    AppError.MissingApiKey("Сначала добавь Steam Web API Key в Настройках.")
                )
            }

            val parsed = SteamUrlParser.parse(profileInput)
                ?: return@withContext ApiResult.Failure(
                    AppError.InvalidSteamUrl("Неверный формат ссылки. Используй steamcommunity.com/id/... или /profiles/...")
                )

            try {
                val steamId64 = when (parsed) {
                    is ParsedSteamInput.SteamId64 -> parsed.value
                    is ParsedSteamInput.VanityUrl -> {
                        val res = steamWebApi.resolveVanityUrl(apiKey, parsed.value)
                        if (res.code() == 403 || res.code() == 401) {
                            return@withContext ApiResult.Failure(
                                AppError.InvalidApiKey("Неверный Steam Web API Key (HTTP ${res.code()}).")
                            )
                        }
                        val body = res.body()?.response
                        if (body?.success != 1 || body.steamid.isNullOrBlank()) {
                            return@withContext ApiResult.Failure(
                                AppError.InvalidSteamUrl("Steam-профиль «${parsed.value}» не найден.")
                            )
                        }
                        body.steamid
                    }
                }

                val summaryRes = steamWebApi.getPlayerSummaries(apiKey, steamId64)
                if (summaryRes.code() == 403 || summaryRes.code() == 401) {
                    return@withContext ApiResult.Failure(
                        AppError.InvalidApiKey("Неверный Steam Web API Key (HTTP ${summaryRes.code()}).")
                    )
                }
                val player = summaryRes.body()?.response?.players?.firstOrNull()

                val ownedRes = steamWebApi.getOwnedGames(apiKey, steamId64)
                if (ownedRes.code() == 403 || ownedRes.code() == 401) {
                    return@withContext ApiResult.Failure(
                        AppError.InvalidApiKey("Неверный Steam Web API Key (HTTP ${ownedRes.code()}).")
                    )
                }
                val ownedGamesDto = ownedRes.body()?.response?.games
                if (ownedGamesDto.isNullOrEmpty()) {
                    return@withContext ApiResult.Failure(
                        AppError.PrivateSteamProfile(
                            "Не удалось прочитать библиотеку Steam. Убедись, что профиль и «Игровые данные» открыты в настройках приватности Steam."
                        )
                    )
                }

                val now = System.currentTimeMillis()
                val entities = ownedGamesDto
                    .filter { !it.name.isNullOrBlank() }
                    .map { dto ->
                        val gameName = dto.name.orEmpty().trim()
                        SteamOwnedGameEntity(
                            appId = dto.appid,
                            name = gameName,
                            normalizedName = TitleNormalizer.normalize(gameName),
                            playtimeForeverMinutes = dto.playtimeForever,
                            playtime2WeeksMinutes = dto.playtime2Weeks,
                            imgIconUrl = dto.imgIconUrl?.takeIf { it.isNotBlank() }?.let {
                                "https://media.steampowered.com/steamcommunity/public/images/apps/${dto.appid}/$it.jpg"
                            },
                            lastSyncedAt = now
                        )
                    }

                steamOwnedGameDao.replaceAll(entities)
                val totalHours = entities.sumOf { it.playtimeForeverMinutes } / 60

                val profile = SteamProfile(
                    steamId64 = steamId64,
                    personaName = player?.personaname?.takeIf { it.isNotBlank() } ?: "Steam Player",
                    avatarUrl = player?.avatarfull.orEmpty(),
                    profileUrl = player?.profileurl?.takeIf { it.isNotBlank() }
                        ?: "https://steamcommunity.com/profiles/$steamId64/",
                    ownedGamesCount = entities.size,
                    totalPlaytimeHours = totalHours,
                    lastSyncedAt = now
                )

                prefsStore.saveSteamProfileUrl(profileInput.trim())
                prefsStore.saveSteamProfile(profile)

                ApiResult.Success(profile)
            } catch (_: IOException) {
                ApiResult.Failure(AppError.Network("Ошибка сети при подключении к Steam Web API."))
            } catch (e: Exception) {
                ApiResult.Failure(AppError.Unknown("Ошибка Steam: ${e.localizedMessage ?: "неизвестный сбой"}"))
            }
        }

    override suspend fun getTopOwnedGames(limit: Int): List<SteamOwnedGame> =
        steamOwnedGameDao.getTopByPlaytime(limit).map(mappers::toSteamDomain)

    override suspend fun getRecentlyPlayedGames(limit: Int): List<SteamOwnedGame> =
        steamOwnedGameDao.getRecentlyPlayed(limit).map(mappers::toSteamDomain)

    override suspend fun getAllOwnedTitles(): Set<String> =
        steamOwnedGameDao.getAllTitles().toSet()

    override suspend fun clearSteamData() {
        steamOwnedGameDao.clearAll()
        prefsStore.clearSteamProfile()
    }
}
