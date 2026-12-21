package com.example.laporwarga.repositori

import com.example.laporwarga.apiservice.ServiceApiLaporWarga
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
import com.example.laporwarga.modeldata.RegisterRequest
import com.example.laporwarga.modeldata.RegisterResponse
import com.example.laporwarga.modeldata.VotingToggleResponse
import com.example.laporwarga.util.MultipartHelper.toPlainTextBody
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.json.Json
import okhttp3.MultipartBody
import retrofit2.Response

interface RepositoryLaporWarga {
    val sessionFlow: Flow<UserSession>
    val sessionExpired: StateFlow<Boolean>

    suspend fun register(request: RegisterRequest): Response<RegisterResponse>
    suspend fun login(request: LoginRequest): Response<LoginResponse>
    suspend fun getProfil(): Response<ProfilResponse>

    suspend fun getKategori(): Response<KategoriListResponse>
    suspend fun getDaftarLaporan(
        search: String? = null,
        kategoriId: Int? = null,
        sort: String = "terbaru"
    ): Response<LaporanListResponse>
    suspend fun toggleVoting(laporanId: Int): Response<VotingToggleResponse>
    suspend fun getDetailLaporan(laporanId: Int): Response<LaporanDetailResponse>
    suspend fun kirimKomentar(laporanId: Int, request: KomentarRequest): Response<KomentarCreateResponse>
    suspend fun getLaporanSaya(): Response<LaporanListResponse>
    suspend fun buatLaporan(
        judul: String,
        kategoriId: Int,
        patokanLokasi: String,
        deskripsi: String,
        foto: MultipartBody.Part
    ): Response<LaporanSingleResponse>
    suspend fun editLaporan(
        laporanId: Int,
        judul: String,
        kategoriId: Int,
        patokanLokasi: String,
        deskripsi: String,
        foto: MultipartBody.Part? = null
    ): Response<LaporanSingleResponse>
    suspend fun hapusLaporan(laporanId: Int): Response<ApiMessageResponse>

    suspend fun saveSession(session: UserSession)
    suspend fun logout()
    fun consumeSessionExpiredFlag()
    fun extractErrorMessage(response: Response<*>, fallback: String): String
}

class JaringanRepositoryLaporWarga(
    private val serviceApi: ServiceApiLaporWarga,
    private val sessionManager: SessionManager,
    private val json: Json
) : RepositoryLaporWarga {

    override val sessionFlow: Flow<UserSession> = sessionManager.sessionFlow

    override val sessionExpired: StateFlow<Boolean> = sessionManager.sessionExpired

    override suspend fun register(request: RegisterRequest): Response<RegisterResponse> =
        serviceApi.register(request)

    override suspend fun login(request: LoginRequest): Response<LoginResponse> =
        serviceApi.login(request)

    override suspend fun getProfil(): Response<ProfilResponse> =
        serviceApi.getProfil()

    override suspend fun getKategori(): Response<KategoriListResponse> =
        serviceApi.getKategori()

    override suspend fun getDaftarLaporan(
        search: String?,
        kategoriId: Int?,
        sort: String
    ): Response<LaporanListResponse> =
        serviceApi.getDaftarLaporan(search = search, kategoriId = kategoriId, sort = sort)

    override suspend fun toggleVoting(laporanId: Int): Response<VotingToggleResponse> =
        serviceApi.toggleVoting(laporanId)

    override suspend fun getDetailLaporan(laporanId: Int): Response<LaporanDetailResponse> =
        serviceApi.getDetailLaporan(laporanId)

    override suspend fun kirimKomentar(
        laporanId: Int,
        request: KomentarRequest
    ): Response<KomentarCreateResponse> =
        serviceApi.kirimKomentar(laporanId, request)

    override suspend fun getLaporanSaya(): Response<LaporanListResponse> =
        serviceApi.getLaporanSaya()

    override suspend fun buatLaporan(
        judul: String,
        kategoriId: Int,
        patokanLokasi: String,
        deskripsi: String,
        foto: MultipartBody.Part
    ): Response<LaporanSingleResponse> =
        serviceApi.buatLaporan(
            judul = judul.toPlainTextBody(),
            kategoriId = kategoriId.toString().toPlainTextBody(),
            patokanLokasi = patokanLokasi.toPlainTextBody(),
            deskripsi = deskripsi.toPlainTextBody(),
            foto = foto
        )

    override suspend fun editLaporan(
        laporanId: Int,
        judul: String,
        kategoriId: Int,
        patokanLokasi: String,
        deskripsi: String,
        foto: MultipartBody.Part?
    ): Response<LaporanSingleResponse> =
        serviceApi.editLaporan(
            laporanId = laporanId,
            judul = judul.toPlainTextBody(),
            kategoriId = kategoriId.toString().toPlainTextBody(),
            patokanLokasi = patokanLokasi.toPlainTextBody(),
            deskripsi = deskripsi.toPlainTextBody(),
            foto = foto
        )

    override suspend fun hapusLaporan(laporanId: Int): Response<ApiMessageResponse> =
        serviceApi.hapusLaporan(laporanId)

    override suspend fun saveSession(session: UserSession) {
        sessionManager.saveSession(session)
    }

    override suspend fun logout() {
        sessionManager.clearSession(expired = false)
    }

    override fun consumeSessionExpiredFlag() {
        sessionManager.consumeSessionExpiredFlag()
    }

    override fun extractErrorMessage(response: Response<*>, fallback: String): String {
        val rawBody = response.errorBody()?.string().orEmpty()
        if (rawBody.isBlank()) return fallback
        return try {
            val parsed = json.decodeFromString<ApiMessageResponse>(rawBody)
            parsed.message.ifBlank { fallback }
        } catch (_: Exception) {
            fallback
        }
    }
}
