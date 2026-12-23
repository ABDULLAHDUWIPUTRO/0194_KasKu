package com.example.kasku

import android.content.Context
import com.example.kasku.data.local.SessionManager
import com.example.kasku.data.remote.ApiService
import com.example.kasku.data.remote.RetrofitClient
import com.example.kasku.data.repository.AuthRepository

class AppContainer(context: Context) {
    val sessionManager = SessionManager(context)
    val apiService: ApiService = RetrofitClient.createApiService(sessionManager)
    val authRepository = AuthRepository(apiService, sessionManager)
}