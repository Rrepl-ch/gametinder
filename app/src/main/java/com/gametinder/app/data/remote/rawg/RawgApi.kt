package com.gametinder.app.data.remote.rawg

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface RawgApi {
    @GET("games")
    suspend fun searchGames(
        @Query("key") apiKey: String,
        @Query("search") query: String,
        @Query("page_size") pageSize: Int = 5,
        @Query("platforms") platforms: String = "4" // 4 = PC
    ): Response<RawgGamesResponse>

    @GET("games/{id}")
    suspend fun getGameDetails(
        @Path("id") id: Int,
        @Query("key") apiKey: String
    ): Response<RawgGameDetailsDto>

    @GET("games/{id}/screenshots")
    suspend fun getGameScreenshots(
        @Path("id") id: Int,
        @Query("key") apiKey: String,
        @Query("page_size") pageSize: Int = 10
    ): Response<RawgScreenshotsResponse>

    @GET("games/{id}/movies")
    suspend fun getGameMovies(
        @Path("id") id: Int,
        @Query("key") apiKey: String
    ): Response<RawgMoviesResponse>
}
