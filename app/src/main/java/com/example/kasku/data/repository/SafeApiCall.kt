// SafeApiCall.kt
package com.example.kasku.data.repository

import com.example.kasku.data.model.ErrorResponse
import com.google.gson.Gson
import retrofit2.HttpException
import java.io.IOException

private val gson = Gson()

suspend fun <T> safeApiCall(block: suspend () -> T): Resource<T> {
    return try {
        Resource.Success(block())
    } catch (e: HttpException) {
        val raw = try {
            e.response()?.errorBody()?.string()
        } catch (_: Exception) {
            null
        }
        val msg = try {
            if (!raw.isNullOrBlank()) gson.fromJson(raw, ErrorResponse::class.java)?.message else null
        } catch (_: Exception) {
            null
        } ?: "Terjadi kesalahan (${e.code()})"
        Resource.Error(msg, e.code())
    } catch (e: IOException) {
        Resource.Error("Tidak dapat terhubung ke server. Pastikan server API aktif.")
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Terjadi kesalahan tidak terduga.")
    }
}