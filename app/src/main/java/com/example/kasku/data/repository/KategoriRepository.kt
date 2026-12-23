package com.example.kasku.data.repository

import com.example.kasku.data.model.KategoriDto
import com.example.kasku.data.model.KategoriRequest
import com.example.kasku.data.remote.ApiService

class KategoriRepository(private val apiService: ApiService) {

    suspend fun getAll(q: String? = null, jenis: String? = null): Resource<List<KategoriDto>> {
        return safeApiCall {
            apiService.getKategori(q = q?.ifBlank { null }, jenis = jenis?.ifBlank { null }).data.orEmpty()
        }
    }

    suspend fun create(nama: String, jenis: String, deskripsi: String?): Resource<KategoriDto> {
        return safeApiCall {
            val res = apiService.createKategori(KategoriRequest(nama, jenis, deskripsi?.ifBlank { null }))
            res.data ?: throw Exception(res.message ?: "Gagal menambah kategori.")
        }
    }

    suspend fun update(id: Int, nama: String, jenis: String, deskripsi: String?): Resource<KategoriDto> {
        return safeApiCall {
            val res = apiService.updateKategori(id, KategoriRequest(nama, jenis, deskripsi?.ifBlank { null }))
            res.data ?: throw Exception(res.message ?: "Gagal mengubah kategori.")
        }
    }

    suspend fun delete(id: Int): Resource<Unit> {
        return safeApiCall {
            apiService.deleteKategori(id)
            Unit
        }
    }
}