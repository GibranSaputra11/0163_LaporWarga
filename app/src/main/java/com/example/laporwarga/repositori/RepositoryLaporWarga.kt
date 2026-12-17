package com.example.laporwarga.repositori

import com.example.laporwarga.apiservice.ServiceApiLaporWarga
import com.example.laporwarga.modeldata.ApiMessageResponse
import com.example.laporwarga.modeldata.LoginRequest
import com.example.laporwarga.modeldata.LoginResponse
import com.example.laporwarga.modeldata.ProfilResponse
import com.example.laporwarga.modeldata.RegisterRequest
import com.example.laporwarga.modeldata.RegisterResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.json.Json
import retrofit2.Response

interface RepositoryLaporWarga {
    val sessionFlow: Flow<UserSession>
    val sessionExpired: StateFlow<Boolean>

    suspend fun register(request: RegisterRequest): Response<RegisterResponse>
    suspend fun login(request: LoginRequest): Response<LoginResponse>
    suspend fun getProfil(): Response<ProfilResponse>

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
