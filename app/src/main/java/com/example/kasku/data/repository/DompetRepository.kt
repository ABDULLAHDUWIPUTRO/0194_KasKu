package com.example.kasku.data.repository

import com.example.kasku.data.model.DompetDto
import com.example.kasku.data.model.DompetRequest
import com.example.kasku.data.remote.ApiService

class DompetRepository(private val apiService: ApiService) {

    suspend fun getAll(q: String? = null): Resource<List<DompetDto>> {
        return safeApiCall {
            apiService.getDompet(q = q?.ifBlank { null }).data.orEmpty()
        }
    }

    suspend fun create(
        nama: String,
        jenisDompet: String,
        saldo: Double,
        catatan: String?
    ): Resource<DompetDto> {
        return safeApiCall {
            val res = apiService.createDompet(
                DompetRequest(nama, jenisDompet, saldo, catatan?.ifBlank { null })
            )
            res.data ?: throw Exception(res.message ?: "Gagal menambah dompet.")
        }
    }

    suspend fun update(
        id: Int,
        nama: String,
        jenisDompet: String,
        saldo: Double,
        catatan: String?
    ): Resource<DompetDto> {
        return safeApiCall {
            val res = apiService.updateDompet(
                id,
                DompetRequest(nama, jenisDompet, saldo, catatan?.ifBlank { null })
            )
            res.data ?: throw Exception(res.message ?: "Gagal mengubah dompet.")
        }
    }

    suspend fun delete(id: Int): Resource<Unit> {
        return safeApiCall {
            apiService.deleteDompet(id)
            Unit
        }
    }
}