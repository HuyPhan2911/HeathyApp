package com.example.fitapp.data.model

sealed class AIResult<T> {
    data class Success<T>(val data: T) : AIResult<T>()
    data class Error<T>(val type: ErrorType, val msg: String) : AIResult<T>()
}

enum class ErrorType {
    NETWORK, API_KEY_INVALID, RATE_LIMIT, SERVER_ERROR, TIMEOUT, UNKNOWN
}
