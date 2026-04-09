package com.example.fitapp.data.remote.dto

import com.google.gson.annotations.SerializedName

data class AnthropicRequest(
    val model: String = "claude-sonnet-4-20250514",
    @SerializedName("max_tokens")
    val maxTokens: Int = 4096,
    val system: String? = null,
    val stream: Boolean = false,
    val messages: List<AnthropicMessage>
)

data class AnthropicMessage(
    val role: String, // "user" or "assistant"
    val content: String
)

data class AnthropicResponse(
    val id: String,
    val type: String,
    val role: String,
    val content: List<AnthropicContent>,
    val model: String,
    @SerializedName("stop_reason")
    val stopReason: String?,
    val usage: AnthropicUsage?
)

data class AnthropicContent(
    val type: String,
    val text: String
)

data class AnthropicUsage(
    @SerializedName("input_tokens")
    val inputTokens: Int,
    @SerializedName("output_tokens")
    val outputTokens: Int
)
