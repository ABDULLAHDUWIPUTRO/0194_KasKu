package com.example.kasku.data.repository

import com.example.kasku.data.model.RingkasanDto
import com.example.kasku.data.model.TransaksiDto
import com.example.kasku.data.model.TransaksiRequest
import com.example.kasku.data.remote.ApiService

class TransaksiRepository(private val apiService: ApiService) {

    suspend fun getAll(q: String? = null): Resource<List<TransaksiDto>> {
        return safeApiCall {
            apiService.getTransaksi(q = q?.ifBlank { null }).data.orEmpty()
        }
    }

    suspend fun getRingkasan(): Resource<RingkasanDto> {
        return safeApiCall {
            apiService.getRingkasan().data ?: RingkasanDto(0.0, 0.0, 0.0)
        }
    }

    suspend fun create(req: TransaksiRequest): Resource<TransaksiDto> {
        return safeApiCall {
            val res = apiService.createTransaksi(req)
            res.data ?: throw Exception(res.message ?: "Gagal menambah transaksi.")
        }
    }

    suspend fun update(id: Int, req: TransaksiRequest): Resource<TransaksiDto> {
        return safeApiCall {
            val res = apiService.updateTransaksi(id, req)
            res.data ?: throw Exception(res.message ?: "Gagal mengubah transaksi.")
        }
    }

    suspend fun delete(id: Int): Resource<Unit> {
        return safeApiCall {
            apiService.deleteTransaksi(id)
            Unit
        }
    }
}