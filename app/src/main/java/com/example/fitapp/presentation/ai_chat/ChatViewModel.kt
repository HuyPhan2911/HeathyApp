package com.example.fitapp.presentation.ai_chat

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitapp.data.model.AIResult
import com.example.fitapp.data.model.ChatMessage
import com.example.fitapp.data.model.ErrorType
import com.example.fitapp.data.repository.AIRepository
import com.example.fitapp.data.repository.SyncRepository
import com.example.fitapp.util.isNetworkAvailable
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AIChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val currentInput: String = "",
    val isLoading: Boolean = false,
    val errorType: ErrorType? = null,
    val errorMsg: String? = null,
    val canRetry: Boolean = false
)

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val aiRepository: AIRepository,
    private val syncRepository: SyncRepository,
    @ApplicationContext private val appContext: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(AIChatUiState())
    val uiState: StateFlow<AIChatUiState> = _uiState.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>()
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private var lastConversationSnapshot: List<ChatMessage> = emptyList()

    init {
        aiRepository.getAllMessages()
            .onEach { messages ->
                _uiState.update { it.copy(messages = messages) }
            }
            .launchIn(viewModelScope)
    }

    fun handleContext(contextMessage: String) {
        viewModelScope.launch {
            if (_uiState.value.messages.none { it.content.contains(contextMessage) }) {
                aiRepository.saveMessage(
                    ChatMessage(
                        content = "Chao ban! Toi thay ban dang xem bai tap $contextMessage. " +
                            "Ban muon tim ky thuat, loi thuong gap hay bai thay the?",
                        isFromUser = false
                    )
                )
                syncRepository.syncPendingChanges()
            }
        }
    }

    fun onInputChanged(input: String) {
        _uiState.update { it.copy(currentInput = input) }
    }

    fun sendMessage() {
        if (_uiState.value.isLoading) return

        val input = _uiState.value.currentInput.trim()
        if (input.isBlank()) return

        if (!isNetworkAvailable(appContext)) {
            showError(ErrorType.NETWORK, "Khong co ket noi mang. Thu lai khi online.")
            return
        }

        viewModelScope.launch {
            val userMessage = ChatMessage(content = input, isFromUser = true)
            aiRepository.saveMessage(userMessage)
            syncRepository.syncPendingChanges()

            lastConversationSnapshot = _uiState.value.messages + userMessage
            _uiState.update {
                it.copy(
                    currentInput = "",
                    isLoading = true,
                    errorType = null,
                    errorMsg = null,
                    canRetry = false
                )
            }

            requestAssistantReply(lastConversationSnapshot)
        }
    }

    fun retry() {
        if (_uiState.value.isLoading || lastConversationSnapshot.isEmpty()) return

        if (!isNetworkAvailable(appContext)) {
            showError(ErrorType.NETWORK, "Khong co ket noi mang. Thu lai khi online.")
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorType = null,
                    errorMsg = null,
                    canRetry = false
                )
            }
            requestAssistantReply(lastConversationSnapshot)
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorType = null, errorMsg = null, canRetry = false) }
    }

    fun clearChat() {
        viewModelScope.launch {
            aiRepository.clearMessages()
            syncRepository.syncPendingChanges()
            lastConversationSnapshot = emptyList()
            dismissError()
        }
    }

    private suspend fun requestAssistantReply(messages: List<ChatMessage>) {
        when (val result = aiRepository.sendMessageToAI(messages)) {
            is AIResult.Success -> {
                aiRepository.saveMessage(ChatMessage(content = result.data, isFromUser = false))
                syncRepository.syncPendingChanges()
                _uiState.update { it.copy(isLoading = false, canRetry = false) }
            }

            is AIResult.Error -> showError(result.type, result.msg)
        }
    }

    private fun showError(type: ErrorType, message: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorType = type,
                    errorMsg = message,
                    canRetry = lastConversationSnapshot.isNotEmpty()
                )
            }
            _snackbarEvents.emit(message)
        }
    }
}
