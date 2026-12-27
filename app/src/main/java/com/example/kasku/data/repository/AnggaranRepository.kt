package com.example.kasku.data.repository

import com.example.kasku.data.model.AnggaranDto
import com.example.kasku.data.model.AnggaranRequest
import com.example.kasku.data.remote.ApiService

class AnggaranRepository(private val apiService: ApiService) {

    suspend fun getAll(q: String? = null): Resource<List<AnggaranDto>> {
        return safeApiCall {
            apiService.getAnggaran(q = q?.ifBlank { null }).data.orEmpty()
        }
    }

    suspend fun create(req: AnggaranRequest): Resource<AnggaranDto> {
        return safeApiCall {
            val res = apiService.createAnggaran(req)
            res.data ?: throw Exception(res.message ?: "Gagal menambah anggaran.")
        }
    }

    suspend fun update(id: Int, req: AnggaranRequest): Resource<AnggaranDto> {
        return safeApiCall {
            val res = apiService.updateAnggaran(id, req)
            res.data ?: throw Exception(res.message ?: "Gagal mengubah anggaran.")
        }
    }

    suspend fun delete(id: Int): Resource<Unit> {
        return safeApiCall {
            apiService.deleteAnggaran(id)
            Unit
        }
    }
}