package com.example.kasku.data.remote

import com.example.kasku.data.model.*
import retrofit2.http.*

interface ApiService {
    // Auth
    @POST("auth/register")
    suspend fun register(@Body req: RegisterRequest): BaseResponse<UserDto>

    @POST("auth/login")
    suspend fun login(@Body req: LoginRequest): BaseResponse<LoginData>

    @POST("auth/refresh")
    suspend fun refresh(@Body req: RefreshRequest): BaseResponse<RefreshData>

    @POST("auth/logout")
    suspend fun logout(): BaseResponse<Unit>

    // Kategori (CRUDS 1)
    @GET("kategori")
    suspend fun getKategori(@Query("q") q: String? = null, @Query("jenis") jenis: String? = null): BaseResponse<List<KategoriDto>>

    @POST("kategori")
    suspend fun createKategori(@Body req: KategoriRequest): BaseResponse<KategoriDto>

    @PUT("kategori/{id}")
    suspend fun updateKategori(@Path("id") id: Int, @Body req: KategoriRequest): BaseResponse<KategoriDto>

    @DELETE("kategori/{id}")
    suspend fun deleteKategori(@Path("id") id: Int): BaseResponse<Unit>

    // Dompet (CRUDS 2)
    @GET("dompet")
    suspend fun getDompet(@Query("q") q: String? = null): BaseResponse<List<DompetDto>>

    @POST("dompet")
    suspend fun createDompet(@Body req: DompetRequest): BaseResponse<DompetDto>

    @PUT("dompet/{id}")
    suspend fun updateDompet(@Path("id") id: Int, @Body req: DompetRequest): BaseResponse<DompetDto>

    @DELETE("dompet/{id}")
    suspend fun deleteDompet(@Path("id") id: Int): BaseResponse<Unit>

    // Transaksi (CRUDS 3) & Ringkasan
    @GET("transaksi")
    suspend fun getTransaksi(@Query("q") q: String? = null): BaseResponse<List<TransaksiDto>>

    @POST("transaksi")
    suspend fun createTransaksi(@Body req: TransaksiRequest): BaseResponse<TransaksiDto>

    @PUT("transaksi/{id}")
    suspend fun updateTransaksi(@Path("id") id: Int, @Body req: TransaksiRequest): BaseResponse<TransaksiDto>

    @DELETE("transaksi/{id}")
    suspend fun deleteTransaksi(@Path("id") id: Int): BaseResponse<Unit>

    @GET("ringkasan")
    suspend fun getRingkasan(): BaseResponse<RingkasanDto>

    // Anggaran (CRUDS 4)
    @GET("anggaran")
    suspend fun getAnggaran(@Query("q") q: String? = null): BaseResponse<List<AnggaranDto>>

    @POST("anggaran")
    suspend fun createAnggaran(@Body req: AnggaranRequest): BaseResponse<AnggaranDto>

    @PUT("anggaran/{id}")
    suspend fun updateAnggaran(@Path("id") id: Int, @Body req: AnggaranRequest): BaseResponse<AnggaranDto>

    @DELETE("anggaran/{id}")
    suspend fun deleteAnggaran(@Path("id") id: Int): BaseResponse<Unit>

    // Target Tabungan (CRUDS 5)
    @GET("target")
    suspend fun getTarget(@Query("q") q: String? = null): BaseResponse<List<TargetDto>>

    @POST("target")
    suspend fun createTarget(@Body req: TargetRequest): BaseResponse<TargetDto>

    @PUT("target/{id}")
    suspend fun updateTarget(@Path("id") id: Int, @Body req: TargetRequest): BaseResponse<TargetDto>

    @DELETE("target/{id}")
    suspend fun deleteTarget(@Path("id") id: Int): BaseResponse<Unit>
}