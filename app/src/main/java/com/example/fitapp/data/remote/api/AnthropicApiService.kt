package com.example.fitapp.data.remote.api

import com.example.fitapp.data.remote.dto.*
import retrofit2.http.*

interface AnthropicApiService {

    @POST("v1/messages")
    suspend fun sendMessage(
        @Header("x-api-key") apiKey: String,
        @Header("anthropic-version") version: String = "2023-06-01",
        @Body request: AnthropicRequest
    ): AnthropicResponse
}
