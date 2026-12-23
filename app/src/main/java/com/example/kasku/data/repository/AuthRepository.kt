package com.example.kasku.data.repository

import com.example.kasku.data.local.SessionManager
import com.example.kasku.data.local.UserSession
import com.example.kasku.data.model.LoginData
import com.example.kasku.data.model.LoginRequest
import com.example.kasku.data.model.RegisterRequest
import com.example.kasku.data.model.UserDto
import com.example.kasku.data.remote.ApiService
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val apiService: ApiService,
    private val sessionManager: SessionManager
) {
    val sessionFlow: Flow<UserSession> = sessionManager.sessionFlow

    suspend fun register(nama: String, email: String, password: String): Resource<UserDto> {
        return safeApiCall {
            val res = apiService.register(RegisterRequest(nama, email, password))
            res.data ?: throw Exception(res.message ?: "Registrasi gagal.")
        }
    }

    suspend fun login(email: String, password: String): Resource<LoginData> {
        val result = safeApiCall {
            val res = apiService.login(LoginRequest(email, password))
            res.data ?: throw Exception(res.message ?: "Login gagal.")
        }
        if (result is Resource.Success) {
            val data = result.data
            sessionManager.saveSession(
                accessToken = data.accessToken,
                refreshToken = data.refreshToken,
                nama = data.user.nama,
                email = data.user.email,
                role = data.user.role
            )
        }
        return result
    }

    suspend fun logout(): Resource<Unit> {
        val result = safeApiCall {
            apiService.logout()
            Unit
        }
        // REQ-7: selalu hapus token lokal meski server tidak terjangkau
        sessionManager.clearSession()
        return result
    }
}