package com.gametinder.app.data.remote.steam

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface SteamWebApi {
    @GET("ISteamUser/ResolveVanityURL/v0001/")
    suspend fun resolveVanityUrl(
        @Query("key") apiKey: String,
        @Query("vanityurl") vanityUrl: String
    ): Response<SteamResolveVanityEnvelope>

    @GET("IPlayerService/GetOwnedGames/v0001/")
    suspend fun getOwnedGames(
        @Query("key") apiKey: String,
        @Query("steamid") steamId: String,
        @Query("include_appinfo") includeAppInfo: Int = 1,
        @Query("include_played_free_games") includePlayedFreeGames: Int = 1,
        @Query("format") format: String = "json"
    ): Response<SteamOwnedGamesEnvelope>

    @GET("ISteamUser/GetPlayerSummaries/v0002/")
    suspend fun getPlayerSummaries(
        @Query("key") apiKey: String,
        @Query("steamids") steamIds: String
    ): Response<SteamPlayerSummariesEnvelope>
}
