package com.example.laporwarga.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.laporwarga.modeldata.LaporanRingkasDto
import com.example.laporwarga.modeldata.RingkasanStatusDto
import com.example.laporwarga.repositori.RepositoryLaporWarga
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface StatusUiKelola {
    data object Loading : StatusUiKelola
    data class Success(val daftarLaporan: List<LaporanRingkasDto>) : StatusUiKelola
    data class Error(val message: String) : StatusUiKelola
}

class KelolaViewModel(
    private val repository: RepositoryLaporWarga
) : ViewModel() {

    var statusUi: StatusUiKelola by mutableStateOf(StatusUiKelola.Loading)
        private set

    var selectedStatus: String by mutableStateOf("MENUNGGU")
        private set

    var ringkasan: RingkasanStatusDto by mutableStateOf(RingkasanStatusDto())
        private set

    var isRefreshing: Boolean by mutableStateOf(false)
        private set

    var snackbarMessage: String? by mutableStateOf(null)
        private set

    init {
        loadAntreanKelola()
    }

    fun pilihStatus(status: String) {
        if (selectedStatus.equals(status, ignoreCase = true)) return
        selectedStatus = status.uppercase()
        loadAntreanKelola(showLoading = true)
    }

    fun loadAntreanKelola(
        fromRefresh: Boolean = false,
        showLoading: Boolean = false
    ) {
        viewModelScope.launch {
            if (fromRefresh) {
                isRefreshing = true
            } else if (showLoading || statusUi !is StatusUiKelola.Success) {
                statusUi = StatusUiKelola.Loading
            }

            try {
                val response = repository.getAntreanKelola(status = selectedStatus)
                if (response.isSuccessful) {
                    val body = response.body()
                    body?.ringkasan?.let { ringkasan = it }
                    statusUi = StatusUiKelola.Success(body?.data.orEmpty())
                } else {
                    val errMsg = repository.extractErrorMessage(
                        response,
                        "Gagal memuat antrean laporan (${response.code()})."
                    )
                    if (fromRefresh && statusUi is StatusUiKelola.Success) {
                        snackbarMessage = errMsg
                    } else {
                        statusUi = StatusUiKelola.Error(errMsg)
                    }
                }
            } catch (_: IOException) {
                val errMsg = "Gagal terhubung ke server. Periksa koneksi jaringan Anda."
                if (fromRefresh && statusUi is StatusUiKelola.Success) {
                    snackbarMessage = errMsg
                } else {
                    statusUi = StatusUiKelola.Error(errMsg)
                }
            } catch (e: Exception) {
                val errMsg = e.message ?: "Terjadi kesalahan saat memuat antrean kelola."
                if (fromRefresh && statusUi is StatusUiKelola.Success) {
                    snackbarMessage = errMsg
                } else {
                    statusUi = StatusUiKelola.Error(errMsg)
                }
            } finally {
                isRefreshing = false
            }
        }
    }

    fun consumeSnackbarMessage() {
        snackbarMessage = null
    }
}
