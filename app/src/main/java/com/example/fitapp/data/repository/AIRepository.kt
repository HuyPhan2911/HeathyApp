package com.example.fitapp.data.repository

import android.util.Log
import com.example.fitapp.BuildConfig
import com.example.fitapp.data.local.dao.ChatMessageDao
import com.example.fitapp.data.local.entity.ChatMessageEntity
import com.example.fitapp.data.model.AIResult
import com.example.fitapp.data.model.ChatMessage
import com.example.fitapp.data.model.ErrorType
import com.example.fitapp.data.remote.api.AnthropicApiService
import com.example.fitapp.data.remote.api.AnthropicSseClient
import com.example.fitapp.data.remote.dto.AnthropicMessage
import com.example.fitapp.data.remote.dto.AnthropicRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withTimeout
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AIRepository @Inject constructor(
    private val apiService: AnthropicApiService,
    private val sseClient: AnthropicSseClient,
    private val chatMessageDao: ChatMessageDao
) {
    companion object {
        private const val TAG = "AIRepository"
        const val SYSTEM_PROMPT = """Ban la huan luyen vien the hinh chuyen nghiep ten IronBot.
Luon hoi: muc tieu (tang co/giam mo), trinh do, so ngay/tuan, thiet bi (gym/nha).
Tao lich tap chi tiet: ten bai, sets, reps, thoi gian nghi, ky thuat.
Tra loi tieng Viet, than thien, khuyen khich nguoi dung."""
    }

    fun getAllMessages(): Flow<List<ChatMessage>> =
        chatMessageDao.getAllMessages().map { list -> list.map { it.toModel() } }

    suspend fun saveMessage(message: ChatMessage) {
        chatMessageDao.insertMessage(message.toEntity())
    }

    suspend fun clearMessages() = chatMessageDao.clearAllMessages()

    fun streamMessageToAI(messages: List<ChatMessage>): Flow<String> {
        val request = AnthropicRequest(
            model = "claude-sonnet-4-20250514",
            maxTokens = 4096,
            system = SYSTEM_PROMPT,
            stream = true,
            messages = messages.map { message ->
                AnthropicMessage(
                    role = if (message.isFromUser) "user" else "assistant",
                    content = message.content
                )
            }
        )

        return sseClient.streamMessage(request)
    }

    suspend fun sendMessageToAI(messages: List<ChatMessage>): AIResult<String> {
        return try {
            val text = withTimeout(30_000L) {
                val request = AnthropicRequest(
                    model = "claude-sonnet-4-20250514",
                    maxTokens = 4096,
                    system = SYSTEM_PROMPT,
                    stream = false,
                    messages = messages.map { message ->
                        AnthropicMessage(
                            role = if (message.isFromUser) "user" else "assistant",
                            content = message.content
                        )
                    }
                )

                apiService.sendMessage(
                    apiKey = BuildConfig.ANTHROPIC_API_KEY,
                    version = "2023-06-01",
                    request = request
                ).content.firstOrNull()?.text ?: "Xin loi, toi khong the phan hoi luc nay."
            }
            AIResult.Success(text)
        } catch (error: Exception) {
            Log.e(TAG, "Error sending message to AI", error)
            when (error) {
                is HttpException -> when (error.code()) {
                    401, 403 -> AIResult.Error(
                        ErrorType.API_KEY_INVALID,
                        "API key cua IronBot dang khong hop le."
                    )

                    429 -> AIResult.Error(
                        ErrorType.RATE_LIMIT,
                        "IronBot dang qua tai. Thu lai sau it phut."
                    )

                    in 500..599 -> AIResult.Error(
                        ErrorType.SERVER_ERROR,
                        "May chu AI dang ban. Thu lai sau."
                    )

                    else -> AIResult.Error(
                        ErrorType.SERVER_ERROR,
                        "May chu tra ve loi ${error.code()}."
                    )
                }

                is kotlinx.coroutines.TimeoutCancellationException,
                is SocketTimeoutException -> AIResult.Error(
                    ErrorType.TIMEOUT,
                    "Het thoi gian cho phan hoi. Thu lai nhe."
                )

                is UnknownHostException -> AIResult.Error(
                    ErrorType.NETWORK,
                    "Khong the ket noi den may chu. Kiem tra mang roi thu lai."
                )

                is IOException -> AIResult.Error(
                    ErrorType.NETWORK,
                    "Khong co ket noi mang. Kiem tra Wi-Fi hoac 4G nhe."
                )

                else -> AIResult.Error(
                    ErrorType.UNKNOWN,
                    error.message ?: "Da xay ra loi khong xac dinh."
                )
            }
        }
    }

    private fun ChatMessageEntity.toModel() = ChatMessage(
        id = id,
        content = content,
        isFromUser = isFromUser,
        timestamp = timestamp
    )

    private fun ChatMessage.toEntity() = ChatMessageEntity(
        id = id,
        content = content,
        isFromUser = isFromUser,
        timestamp = timestamp
    )
}
