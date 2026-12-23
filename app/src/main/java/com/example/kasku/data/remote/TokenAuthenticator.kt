package com.example.kasku.data.remote

import com.example.kasku.data.local.SessionManager
import com.example.kasku.data.model.BaseResponse
import com.example.kasku.data.model.RefreshData
import com.example.kasku.data.model.RefreshRequest
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator(
    private val sessionManager: SessionManager
) : Authenticator {

    private val gson = Gson()
    private val refreshClient = OkHttpClient()

    override fun authenticate(route: Route?, response: Response): Request? {
        // Jangan loop jika gagal dari endpoint auth sendiri
        val path = response.request.url.encodedPath
        if (path.contains("/auth/login") || path.contains("/auth/register") || path.contains("/auth/refresh")) {
            return null
        }

        // Hindari retry berulang
        if (responseCount(response) >= 2) {
            return null
        }

        val refreshToken = sessionManager.getRefreshTokenBlocking() ?: return null

        val bodyJson = gson.toJson(RefreshRequest(refreshToken))
        val refreshReq = Request.Builder()
            .url("${ApiConfig.BASE_URL}auth/refresh")
            .post(bodyJson.toRequestBody("application/json".toMediaType()))
            .build()

        return try {
            refreshClient.newCall(refreshReq).execute().use { res ->
                if (!res.isSuccessful) {
                    runBlocking { sessionManager.clearSession() }
                    return null
                }
                val raw = res.body?.string() ?: return null
                val type = object : TypeToken<BaseResponse<RefreshData>>() {}.type
                val parsed: BaseResponse<RefreshData> = gson.fromJson(raw, type)
                val newAccess = parsed.data?.accessToken ?: return null

                runBlocking { sessionManager.updateAccessToken(newAccess) }

                response.request.newBuilder()
                    .header("Authorization", "Bearer $newAccess")
                    .build()
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}