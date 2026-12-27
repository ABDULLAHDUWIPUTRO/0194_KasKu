package com.example.kasku

import android.content.Context
import com.example.kasku.data.local.SessionManager
import com.example.kasku.data.remote.ApiService
import com.example.kasku.data.remote.RetrofitClient
import com.example.kasku.data.repository.AuthRepository
import com.example.kasku.data.repository.KategoriRepository
import com.example.kasku.data.repository.DompetRepository
import com.example.kasku.data.repository.TransaksiRepository
import com.example.kasku.data.repository.AnggaranRepository
import com.example.kasku.data.repository.TargetRepository
import com.example.kasku.data.local.CsvReportHelper

class AppContainer(context: Context) {
    val sessionManager = SessionManager(context)
    val apiService: ApiService = RetrofitClient.createApiService(sessionManager)
    val authRepository = AuthRepository(apiService, sessionManager)

    val kategoriRepository = KategoriRepository(apiService)

    val dompetRepository = DompetRepository(apiService)

    val transaksiRepository = TransaksiRepository(apiService)

    val anggaranRepository = AnggaranRepository(apiService)

    val targetRepository = TargetRepository(apiService)

    val csvReportHelper = CsvReportHelper(context)
}