package com.example.kasku.data.model

import com.google.gson.annotations.SerializedName

data class BaseResponse<T>(
    val success: Boolean,
    val message: String? = null,
    val data: T? = null
)

data class ErrorResponse(
    val success: Boolean = false,
    val message: String? = null
)

// Auth
data class RegisterRequest(val nama: String, val email: String, val password: String)
data class LoginRequest(val email: String, val password: String)
data class RefreshRequest(val refreshToken: String)

data class UserDto(
    val id: Int,
    val nama: String,
    val email: String,
    val role: String
)

data class LoginData(
    val accessToken: String,
    val refreshToken: String,
    val user: UserDto
)

data class RefreshData(val accessToken: String)

// Kategori (CRUDS 1)
data class KategoriDto(
    val id: Int,
    val nama: String,
    val jenis: String,
    val deskripsi: String? = null
)

data class KategoriRequest(
    val nama: String,
    val jenis: String,
    val deskripsi: String? = null
)

// Dompet (CRUDS 2)
data class DompetDto(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    val nama: String,
    @SerializedName("jenis_dompet") val jenisDompet: String,
    val saldo: Double,
    val catatan: String? = null
)

data class DompetRequest(
    val nama: String,
    @SerializedName("jenis_dompet") val jenisDompet: String,
    val saldo: Double,
    val catatan: String? = null
)

// Transaksi (CRUDS 3) & Ringkasan
data class TransaksiDto(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("dompet_id") val dompetId: Int,
    @SerializedName("nama_dompet") val namaDompet: String,
    @SerializedName("kategori_id") val kategoriId: Int,
    @SerializedName("nama_kategori") val namaKategori: String,
    val jenis: String,
    val nominal: Double,
    val tanggal: String,
    val catatan: String? = null
)

data class TransaksiRequest(
    @SerializedName("dompet_id") val dompetId: Int,
    @SerializedName("kategori_id") val kategoriId: Int,
    val jenis: String,
    val nominal: Double,
    val tanggal: String,
    val catatan: String? = null
)

data class RingkasanDto(
    @SerializedName("total_pemasukan") val totalPemasukan: Double,
    @SerializedName("total_pengeluaran") val totalPengeluaran: Double,
    val selisih: Double
)

// Anggaran (CRUDS 4)
data class AnggaranDto(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("kategori_id") val kategoriId: Int,
    @SerializedName("nama_kategori") val namaKategori: String,
    val bulan: Int,
    val tahun: Int,
    @SerializedName("batas_nominal") val batasNominal: Double,
    val terpakai: Double,
    val catatan: String? = null
)

data class AnggaranRequest(
    @SerializedName("kategori_id") val kategoriId: Int,
    val bulan: Int,
    val tahun: Int,
    @SerializedName("batas_nominal") val batasNominal: Double,
    val terpakai: Double,
    val catatan: String? = null
)

// Target Tabungan (CRUDS 5)
data class TargetDto(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("dompet_id") val dompetId: Int,
    @SerializedName("nama_dompet") val namaDompet: String,
    @SerializedName("nama_target") val namaTarget: String,
    @SerializedName("target_nominal") val targetNominal: Double,
    val terkumpul: Double,
    val tenggat: String,
    val status: String
)

data class TargetRequest(
    @SerializedName("dompet_id") val dompetId: Int,
    @SerializedName("nama_target") val namaTarget: String,
    @SerializedName("target_nominal") val targetNominal: Double,
    val terkumpul: Double,
    val tenggat: String,
    val status: String
)