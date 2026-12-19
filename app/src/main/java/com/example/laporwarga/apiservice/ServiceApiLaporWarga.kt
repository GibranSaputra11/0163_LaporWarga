package com.example.laporwarga.apiservice

import com.example.laporwarga.modeldata.KategoriListResponse
import com.example.laporwarga.modeldata.LaporanListResponse
import com.example.laporwarga.modeldata.LoginRequest
import com.example.laporwarga.modeldata.LoginResponse
import com.example.laporwarga.modeldata.ProfilResponse
import com.example.laporwarga.modeldata.RefreshTokenRequest
import com.example.laporwarga.modeldata.RegisterRequest
import com.example.laporwarga.modeldata.RegisterResponse
import com.example.laporwarga.modeldata.VotingToggleResponse
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ServiceApiLaporWarga {

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("auth/refresh")
    fun refreshTokenSync(@Body request: RefreshTokenRequest): Call<LoginResponse>

    @GET("auth/me")
    suspend fun getProfil(): Response<ProfilResponse>

    @GET("kategori")
    suspend fun getKategori(): Response<KategoriListResponse>

    @GET("laporan")
    suspend fun getDaftarLaporan(
        @Query("search") search: String? = null,
        @Query("kategori_id") kategoriId: Int? = null,
        @Query("sort") sort: String = "terbaru"
    ): Response<LaporanListResponse>

    @POST("laporan/{id}/voting")
    suspend fun toggleVoting(@Path("id") laporanId: Int): Response<VotingToggleResponse>
}
