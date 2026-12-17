package com.example.laporwarga.repositori

import com.example.laporwarga.apiservice.ServiceApiLaporWarga
import com.example.laporwarga.modeldata.RefreshTokenRequest
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator(
    private val sessionManager: SessionManager,
    private val refreshApiProvider: () -> ServiceApiLaporWarga
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        val path = response.request.url.encodedPath
        if (path.endsWith("/auth/login") ||
            path.endsWith("/auth/register") ||
            path.endsWith("/auth/refresh")
        ) {
            return null
        }

        // Batasi percobaan ulang agar tidak terjadi loop tak terbatas
        if (responseCount(response) >= 2) {
            runBlocking { sessionManager.clearSession(expired = true) }
            return null
        }

        synchronized(this) {
            val currentSession = runBlocking { sessionManager.getSessionSnapshot() }
            val requestToken = response.request.header("Authorization")
                ?.removePrefix("Bearer ")
                ?.trim()

            // Jika token sudah diperbarui oleh thread lain, langsung pakai token terbaru
            if (currentSession.accessToken.isNotBlank() &&
                currentSession.accessToken != requestToken
            ) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer ${currentSession.accessToken}")
                    .build()
            }

            if (currentSession.refreshToken.isBlank()) {
                runBlocking { sessionManager.clearSession(expired = true) }
                return null
            }

            return try {
                val refreshResponse = refreshApiProvider()
                    .refreshTokenSync(RefreshTokenRequest(currentSession.refreshToken))
                    .execute()

                val body = refreshResponse.body()
                if (refreshResponse.isSuccessful &&
                    body != null &&
                    body.accessToken.isNotBlank() &&
                    body.refreshToken.isNotBlank()
                ) {
                    runBlocking {
                        sessionManager.updateTokens(
                            accessToken = body.accessToken,
                            refreshToken = body.refreshToken
                        )
                    }
                    response.request.newBuilder()
                        .header("Authorization", "Bearer ${body.accessToken}")
                        .build()
                } else {
                    runBlocking { sessionManager.clearSession(expired = true) }
                    null
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
