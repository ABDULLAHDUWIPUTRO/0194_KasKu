package com.example.kasku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kasku.data.local.UserSession
import com.example.kasku.data.repository.AuthRepository
import com.example.kasku.data.repository.Resource
import com.example.kasku.ui.util.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val loginRole: String? = null,
    val registerSuccess: Boolean = false
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    val sessionState: StateFlow<UserSession> = authRepository.sessionFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSession())

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        val cleanEmail = email.trim()
        if (!Validators.isValidEmail(cleanEmail)) {
            _uiState.update { it.copy(errorMessage = "Format email tidak valid.") }
            return
        }
        if (password.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Kata sandi wajib diisi.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, loginRole = null) }
            when (val res = authRepository.login(cleanEmail, password)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loginRole = res.data.user.role,
                            errorMessage = null
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = res.message)
                    }
                }
            }
        }
    }

    fun register(nama: String, email: String, password: String) {
        val cleanNama = nama.trim()
        val cleanEmail = email.trim()
        if (cleanNama.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Nama lengkap wajib diisi.") }
            return
        }
        if (!Validators.isValidEmail(cleanEmail)) {
            _uiState.update { it.copy(errorMessage = "Format email tidak valid.") }
            return
        }
        if (!Validators.isValidPassword(password)) {
            _uiState.update { it.copy(errorMessage = "Kata sandi minimal 6 karakter.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, registerSuccess = false) }
            when (val res = authRepository.register(cleanNama, cleanEmail, password)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            registerSuccess = true,
                            successMessage = "Registrasi berhasil. Silakan login."
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = res.message)
                    }
                }
            }
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.value = AuthUiState()
            onDone()
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null, loginRole = null, registerSuccess = false) }
    }
}