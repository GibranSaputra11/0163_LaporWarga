package com.example.laporwarga.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.laporwarga.modeldata.UserDto
import com.example.laporwarga.repositori.RepositoryLaporWarga
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface StatusUiAkun {
    data object Loading : StatusUiAkun
    data class Success(val profil: UserDto) : StatusUiAkun
    data class Error(val message: String, val cachedProfil: UserDto? = null) : StatusUiAkun
}

class AkunViewModel(
    private val repository: RepositoryLaporWarga
) : ViewModel() {

    var statusUiAkun: StatusUiAkun by mutableStateOf(StatusUiAkun.Loading)
        private set

    var isLoggingOut: Boolean by mutableStateOf(false)
        private set

    init {
        loadProfil()
    }

    fun loadProfil() {
        viewModelScope.launch {
            val localSession = repository.sessionFlow.first()
            val fallbackUser = if (localSession.username.isNotBlank()) {
                UserDto(
                    userId = localSession.userId,
                    username = localSession.username,
                    email = localSession.email,
                    noTelepon = localSession.noTelepon,
                    alamat = localSession.alamat,
                    peran = localSession.peran
                )
            } else {
                null
            }

            if (fallbackUser == null) {
                statusUiAkun = StatusUiAkun.Loading
            }

            statusUiAkun = try {
                val response = repository.getProfil()
                val data = response.body()?.data
                if (response.isSuccessful && data != null) {
                    StatusUiAkun.Success(data)
                } else {
                    val errMsg = repository.extractErrorMessage(
                        response,
                        "Gagal memuat profil pengguna (${response.code()})."
                    )
                    StatusUiAkun.Error(errMsg, cachedProfil = fallbackUser)
                }
            } catch (_: IOException) {
                StatusUiAkun.Error(
                    message = "Gagal terhubung ke server. Periksa koneksi jaringan Anda.",
                    cachedProfil = fallbackUser
                )
            } catch (e: Exception) {
                StatusUiAkun.Error(
                    message = e.message ?: "Terjadi kesalahan saat memuat profil.",
                    cachedProfil = fallbackUser
                )
            }
        }
    }

    fun logout(onComplete: () -> Unit) {
        if (isLoggingOut) return
        viewModelScope.launch {
            isLoggingOut = true
            try {
                repository.logout()
            } finally {
                isLoggingOut = false
                onComplete()
            }
        }
    }
}
