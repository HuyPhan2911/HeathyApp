package com.example.fitapp.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitapp.data.repository.AuthRepository
import com.example.fitapp.data.repository.SyncRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val syncRepository: SyncRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        checkSession()
    }

    private fun checkSession() {
        val user = authRepository.currentUser
        if (user != null) {
            viewModelScope.launch {
                syncRepository.pullFromFirebase()
                _uiState.value = AuthUiState.Success(user)
            }
        }
    }

    fun loginWithEmail(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _uiState.value = AuthUiState.Error("Vui lòng nhập đầy đủ thông tin.")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = authRepository.loginWithEmail(email.trim(), pass)
            if (result.isSuccess) {
                syncRepository.pullFromFirebase()
                _uiState.value = AuthUiState.Success(result.getOrNull())
            } else {
                _uiState.value = AuthUiState.Error(result.exceptionOrNull()?.message ?: "Lỗi đăng nhập")
            }
        }
    }

    fun register(name: String, email: String, pass: String, confirmPass: String) {
        if (name.isBlank() || email.isBlank() || pass.isBlank()) {
            _uiState.value = AuthUiState.Error("Vui lòng nhập đầy đủ thông tin.")
            return
        }
        if (pass.length < 8) {
            _uiState.value = AuthUiState.Error("Mật khẩu phải từ 8 ký tự trở lên.")
            return
        }
        if (pass != confirmPass) {
            _uiState.value = AuthUiState.Error("Mật khẩu xác nhận không khớp.")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = authRepository.register(name.trim(), email.trim(), pass)
            if (result.isSuccess) {
                _uiState.value = AuthUiState.Success(result.getOrNull())
            } else {
                _uiState.value = AuthUiState.Error(result.exceptionOrNull()?.message ?: "Lỗi đăng ký")
            }
        }
    }

    fun resetPassword(email: String) {
        if (email.isBlank()) {
            _uiState.value = AuthUiState.Error("Vui lòng nhập email.")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = authRepository.sendPasswordReset(email.trim())
            if (result.isSuccess) {
                _uiState.value = AuthUiState.Error("Email khôi phục đã được gửi.") // Reuse error showing as info temporarily
            } else {
                _uiState.value = AuthUiState.Error(result.exceptionOrNull()?.message ?: "Lỗi gửi email")
            }
        }
    }

    fun logout() {
        authRepository.logout()
        _uiState.value = AuthUiState.Idle
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }
}
