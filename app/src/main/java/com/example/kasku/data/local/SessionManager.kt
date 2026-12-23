package com.example.kasku.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

private val Context.dataStore by preferencesDataStore(name = "kasku_session")

data class UserSession(
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val nama: String? = null,
    val email: String? = null,
    val role: String? = null
)

class SessionManager(context: Context) {

    private val appContext = context.applicationContext

    companion object {
        private val KEY_ACCESS = stringPreferencesKey("access_token")
        private val KEY_REFRESH = stringPreferencesKey("refresh_token")
        private val KEY_NAMA = stringPreferencesKey("nama")
        private val KEY_EMAIL = stringPreferencesKey("email")
        private val KEY_ROLE = stringPreferencesKey("role")
    }

    val sessionFlow: Flow<UserSession> = appContext.dataStore.data.map { prefs ->
        UserSession(
            accessToken = prefs[KEY_ACCESS],
            refreshToken = prefs[KEY_REFRESH],
            nama = prefs[KEY_NAMA],
            email = prefs[KEY_EMAIL],
            role = prefs[KEY_ROLE]
        )
    }

    suspend fun getAccessToken(): String? = appContext.dataStore.data.first()[KEY_ACCESS]
    suspend fun getRefreshToken(): String? = appContext.dataStore.data.first()[KEY_REFRESH]

    fun getAccessTokenBlocking(): String? = runBlocking { getAccessToken() }
    fun getRefreshTokenBlocking(): String? = runBlocking { getRefreshToken() }

    suspend fun saveSession(
        accessToken: String,
        refreshToken: String,
        nama: String,
        email: String,
        role: String
    ) {
        appContext.dataStore.edit { prefs ->
            prefs[KEY_ACCESS] = accessToken
            prefs[KEY_REFRESH] = refreshToken
            prefs[KEY_NAMA] = nama
            prefs[KEY_EMAIL] = email
            prefs[KEY_ROLE] = role
        }
    }

    suspend fun updateAccessToken(newAccessToken: String) {
        appContext.dataStore.edit { prefs ->
            prefs[KEY_ACCESS] = newAccessToken
        }
    }

    suspend fun clearSession() {
        appContext.dataStore.edit { it.clear() }
    }
}