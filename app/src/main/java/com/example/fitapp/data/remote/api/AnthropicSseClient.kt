package com.example.fitapp.data.remote.api

import android.util.Log
import com.example.fitapp.BuildConfig
import com.example.fitapp.data.remote.dto.AnthropicRequest
import com.google.gson.Gson
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.sse.EventSource
import okhttp3.sse.EventSourceListener
import okhttp3.sse.EventSources
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AnthropicSseClient @Inject constructor(
    private val okHttpClient: OkHttpClient,
    private val gson: Gson
) {
    fun streamMessage(requestBody: AnthropicRequest): Flow<String> = callbackFlow {
        val requestJson = gson.toJson(requestBody)
        val request = Request.Builder()
            .url("https://api.anthropic.com/v1/messages")
            .post(requestJson.toRequestBody("application/json".toMediaType()))
            .addHeader("x-api-key", BuildConfig.ANTHROPIC_API_KEY)
            .addHeader("anthropic-version", "2023-06-01")
            .addHeader("Accept", "text/event-stream")
            .build()
            
        val eventSourceFactory = EventSources.createFactory(okHttpClient)
        val eventSource = eventSourceFactory.newEventSource(request, object : EventSourceListener() {
            override fun onEvent(eventSource: EventSource, id: String?, type: String?, data: String) {
                if (type == "content_block_delta") {
                    try {
                        val json = JSONObject(data)
                        val delta = json.optJSONObject("delta")
                        val text = delta?.optString("text")
                        if (text != null) {
                            trySend(text)
                        }
                    } catch (e: Exception) {
                        Log.e("AnthropicSseClient", "Error parsing SSE JSON", e)
                    }
                } else if (type == "message_stop") {
                    close()
                }
            }

            override fun onFailure(eventSource: EventSource, t: Throwable?, response: okhttp3.Response?) {
                Log.e("AnthropicSseClient", "SSE Error: ${response?.message}", t)
                close(t ?: Exception(response?.message ?: "SSE Unknown Error"))
            }

            override fun onClosed(eventSource: EventSource) {
                close()
            }
        })

        awaitClose {
            eventSource.cancel()
        }
    }
}
