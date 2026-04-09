package com.example.fitapp.ui.components

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

enum class SnackbarType { SUCCESS, ERROR, INFO, WARNING }

data class SnackbarMessage(
    val message: String,
    val type: SnackbarType = SnackbarType.INFO,
    val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null
)

object SnackbarManager {
    private val _messages = MutableSharedFlow<SnackbarMessage>(extraBufferCapacity = 1)
    val messages = _messages.asSharedFlow()

    suspend fun show(message: SnackbarMessage) {
        _messages.emit(message)
    }

    suspend fun showSuccess(msg: String) = show(SnackbarMessage(msg, SnackbarType.SUCCESS))
    suspend fun showError(msg: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) = 
        show(SnackbarMessage(msg, SnackbarType.ERROR, actionLabel, onAction))
    suspend fun showInfo(msg: String) = show(SnackbarMessage(msg, SnackbarType.INFO))
    suspend fun showWarning(msg: String) = show(SnackbarMessage(msg, SnackbarType.WARNING))
}
