package com.example.kasku.data.repository

import com.example.kasku.data.model.TargetDto
import com.example.kasku.data.model.TargetRequest
import com.example.kasku.data.remote.ApiService

class TargetRepository(private val apiService: ApiService) {

    suspend fun getAll(q: String? = null): Resource<List<TargetDto>> {
        return safeApiCall {
            apiService.getTarget(q = q?.ifBlank { null }).data.orEmpty()
        }
    }

    suspend fun create(req: TargetRequest): Resource<TargetDto> {
        return safeApiCall {
            val res = apiService.createTarget(req)
            res.data ?: throw Exception(res.message ?: "Gagal menambah target.")
        }
    }

    suspend fun update(id: Int, req: TargetRequest): Resource<TargetDto> {
        return safeApiCall {
            val res = apiService.updateTarget(id, req)
            res.data ?: throw Exception(res.message ?: "Gagal mengubah target.")
        }
    }

    suspend fun delete(id: Int): Resource<Unit> {
        return safeApiCall {
            apiService.deleteTarget(id)
            Unit
        }
    }
}