package com.example.laporwarga.apiservice

import com.example.laporwarga.modeldata.ApiMessageResponse
import com.example.laporwarga.modeldata.KategoriListResponse
import com.example.laporwarga.modeldata.KomentarCreateResponse
import com.example.laporwarga.modeldata.KomentarRequest
import com.example.laporwarga.modeldata.LaporanDetailResponse
import com.example.laporwarga.modeldata.LaporanListResponse
import com.example.laporwarga.modeldata.LaporanSingleResponse
import com.example.laporwarga.modeldata.LoginRequest
import com.example.laporwarga.modeldata.LoginResponse
import com.example.laporwarga.modeldata.ProfilResponse
import com.example.laporwarga.modeldata.RefreshTokenRequest
import com.example.laporwarga.modeldata.RegisterRequest
import com.example.laporwarga.modeldata.RegisterResponse
import com.example.laporwarga.modeldata.VotingToggleResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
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

    @GET("laporan/{id}")
    suspend fun getDetailLaporan(@Path("id") laporanId: Int): Response<LaporanDetailResponse>

    @POST("laporan/{id}/komentar")
    suspend fun kirimKomentar(
        @Path("id") laporanId: Int,
        @Body request: KomentarRequest
    ): Response<KomentarCreateResponse>

    @GET("laporan/saya")
    suspend fun getLaporanSaya(): Response<LaporanListResponse>

    @Multipart
    @POST("laporan")
    suspend fun buatLaporan(
        @Part("judul") judul: RequestBody,
        @Part("kategori_id") kategoriId: RequestBody,
        @Part("patokan_lokasi") patokanLokasi: RequestBody,
        @Part("deskripsi") deskripsi: RequestBody,
        @Part foto: MultipartBody.Part
    ): Response<LaporanSingleResponse>

    @Multipart
    @PUT("laporan/{id}")
    suspend fun editLaporan(
        @Path("id") laporanId: Int,
        @Part("judul") judul: RequestBody,
        @Part("kategori_id") kategoriId: RequestBody,
        @Part("patokan_lokasi") patokanLokasi: RequestBody,
        @Part("deskripsi") deskripsi: RequestBody,
        @Part foto: MultipartBody.Part? = null
    ): Response<LaporanSingleResponse>

    @DELETE("laporan/{id}")
    suspend fun hapusLaporan(@Path("id") laporanId: Int): Response<ApiMessageResponse>
}
