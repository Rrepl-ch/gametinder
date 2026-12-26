package com.gametinder.app.data.remote.steam

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface SteamStoreApi {
    @GET("api/storesearch/")
    suspend fun searchStore(
        @Query("term") term: String,
        @Query("l") lang: String = "russian",
        @Query("cc") country: String = "ru"
    ): Response<SteamStoreSearchResponse>

    @GET("api/appdetails")
    suspend fun getAppDetails(
        @Query("appids") appId: Int,
        @Query("l") lang: String = "russian"
    ): Response<Map<String, SteamAppDetailsEnvelope>>
}
