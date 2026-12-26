package com.gametinder.app.data.remote.openrouter

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface OpenRouterApi {
    @POST("api/v1/chat/completions")
    suspend fun chatCompletions(
        @Header("Authorization") authorization: String,
        @Header("HTTP-Referer") referer: String = "https://github.com/Rrepl-ch/gametinder",
        @Header("X-Title") appTitle: String = "GameTinder",
        @Body request: OpenRouterChatRequest
    ): Response<OpenRouterChatResponse>
}
