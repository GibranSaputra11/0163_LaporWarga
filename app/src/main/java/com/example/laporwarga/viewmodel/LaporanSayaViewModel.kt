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

sealed interface StatusUiLaporanSaya {
    data object Loading : StatusUiLaporanSaya
    data class Success(
        val daftarLaporan: List<LaporanRingkasDto>,
        val ringkasan: RingkasanStatusDto
    ) : StatusUiLaporanSaya
    data class Error(val message: String) : StatusUiLaporanSaya
}

class LaporanSayaViewModel(
    private val repository: RepositoryLaporWarga
) : ViewModel() {

    var statusUi: StatusUiLaporanSaya by mutableStateOf(StatusUiLaporanSaya.Loading)
        private set

    var isRefreshing: Boolean by mutableStateOf(false)
        private set

    var isDeleting: Boolean by mutableStateOf(false)
        private set

    var snackbarMessage: String? by mutableStateOf(null)
        private set

    init {
        loadLaporanSaya()
    }

    fun loadLaporanSaya(fromRefresh: Boolean = false) {
        viewModelScope.launch {
            if (fromRefresh) {
                isRefreshing = true
            } else if (statusUi !is StatusUiLaporanSaya.Success) {
                statusUi = StatusUiLaporanSaya.Loading
            }

            try {
                val response = repository.getLaporanSaya()
                if (response.isSuccessful) {
                    val body = response.body()
                    val daftar = body?.data.orEmpty()
                    val ringkasan = body?.ringkasan ?: hitungRingkasan(daftar)
                    statusUi = StatusUiLaporanSaya.Success(daftar, ringkasan)
                } else {
                    val errMsg = repository.extractErrorMessage(
                        response,
                        "Gagal memuat laporan pribadi (${response.code()})."
                    )
                    if (fromRefresh && statusUi is StatusUiLaporanSaya.Success) {
                        snackbarMessage = errMsg
                    } else {
                        statusUi = StatusUiLaporanSaya.Error(errMsg)
                    }
                }
            } catch (_: IOException) {
                val errMsg = "Gagal terhubung ke server. Periksa koneksi jaringan Anda."
                if (fromRefresh && statusUi is StatusUiLaporanSaya.Success) {
                    snackbarMessage = errMsg
                } else {
                    statusUi = StatusUiLaporanSaya.Error(errMsg)
                }
            } catch (e: Exception) {
                val errMsg = e.message ?: "Terjadi kesalahan saat memuat laporan pribadi."
                if (fromRefresh && statusUi is StatusUiLaporanSaya.Success) {
                    snackbarMessage = errMsg
                } else {
                    statusUi = StatusUiLaporanSaya.Error(errMsg)
                }
            } finally {
                isRefreshing = false
            }
        }
    }

    fun hapusLaporan(
        laporanId: Int,
        onSuccess: () -> Unit = {},
        onDone: () -> Unit
    ) {
        if (isDeleting) return
        viewModelScope.launch {
            isDeleting = true
            try {
                val response = repository.hapusLaporan(laporanId)
                if (response.isSuccessful) {
                    val current = statusUi as? StatusUiLaporanSaya.Success
                    if (current != null) {
                        val updated = current.daftarLaporan.filter { it.laporanId != laporanId }
                        statusUi = StatusUiLaporanSaya.Success(updated, hitungRingkasan(updated))
                    }
                    snackbarMessage = response.body()?.message?.ifBlank { "Laporan berhasil dihapus." }
                        ?: "Laporan berhasil dihapus."
                    onSuccess()
                } else {
                    snackbarMessage = repository.extractErrorMessage(
                        response,
                        "Gagal menghapus laporan (${response.code()})."
                    )
                }
            } catch (_: IOException) {
                snackbarMessage = "Gagal terhubung ke server. Laporan gagal dihapus."
            } catch (e: Exception) {
                snackbarMessage = e.message ?: "Terjadi kesalahan saat menghapus laporan."
            } finally {
                isDeleting = false
                onDone()
            }
        }
    }

    private fun hitungRingkasan(daftar: List<LaporanRingkasDto>): RingkasanStatusDto {
        return RingkasanStatusDto(
            total = daftar.size,
            menunggu = daftar.count { it.status.equals("MENUNGGU", ignoreCase = true) },
            diproses = daftar.count { it.status.equals("DIPROSES", ignoreCase = true) },
            selesai = daftar.count { it.status.equals("SELESAI", ignoreCase = true) },
            ditolak = daftar.count { it.status.equals("DITOLAK", ignoreCase = true) }
        )
    }

    fun consumeSnackbarMessage() {
        snackbarMessage = null
    }
}
