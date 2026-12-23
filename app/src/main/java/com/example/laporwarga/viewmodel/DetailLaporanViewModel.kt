package com.example.laporwarga.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.laporwarga.modeldata.KomentarRequest
import com.example.laporwarga.modeldata.LaporanDetailDto
import com.example.laporwarga.repositori.RepositoryLaporWarga
import com.example.laporwarga.uicontroller.route.DestinasiDetailLaporan
import com.example.laporwarga.util.InputValidator
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface StatusUiDetailLaporan {
    data object Loading : StatusUiDetailLaporan
    data class Success(val detail: LaporanDetailDto) : StatusUiDetailLaporan
    data class Error(val message: String) : StatusUiDetailLaporan
}

class DetailLaporanViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: RepositoryLaporWarga
) : ViewModel() {

    private val laporanId: Int = checkNotNull(savedStateHandle[DestinasiDetailLaporan.laporanIdArg])

    var statusUi: StatusUiDetailLaporan by mutableStateOf(StatusUiDetailLaporan.Loading)
        private set

    var komentarInput: String by mutableStateOf("")
        private set

    var komentarError: String? by mutableStateOf(null)
        private set

    var isSendingKomentar: Boolean by mutableStateOf(false)
        private set

    var isVotingLoading: Boolean by mutableStateOf(false)
        private set

    var snackbarMessage: String? by mutableStateOf(null)
        private set

    val canSendKomentar: Boolean
        get() = !isSendingKomentar &&
            komentarInput.trim().isNotEmpty() &&
            InputValidator.validateKomentar(komentarInput) == null

    init {
        loadDetailLaporan()
    }

    fun loadDetailLaporan() {
        viewModelScope.launch {
            statusUi = StatusUiDetailLaporan.Loading
            statusUi = try {
                val response = repository.getDetailLaporan(laporanId)
                val detail = response.body()?.data
                if (response.isSuccessful && detail != null) {
                    StatusUiDetailLaporan.Success(detail)
                } else {
                    val errMsg = repository.extractErrorMessage(
                        response,
                        "Laporan tidak ditemukan (${response.code()})."
                    )
                    StatusUiDetailLaporan.Error(errMsg)
                }
            } catch (_: IOException) {
                StatusUiDetailLaporan.Error("Gagal terhubung ke server. Periksa koneksi jaringan Anda.")
            } catch (e: Exception) {
                StatusUiDetailLaporan.Error(e.message ?: "Terjadi kesalahan saat memuat detail laporan.")
            }
        }
    }

    fun onKomentarInputChange(value: String) {
        if (value.length <= 300) {
            komentarInput = value
            komentarError = if (value.isBlank()) null else InputValidator.validateKomentar(value)
        }
    }

    fun toggleUpvote(onSuccess: () -> Unit = {}) {
        if (isVotingLoading) return
        val current = statusUi as? StatusUiDetailLaporan.Success ?: return

        viewModelScope.launch {
            isVotingLoading = true
            try {
                val response = repository.toggleVoting(laporanId)
                val result = response.body()?.data
                if (response.isSuccessful && result != null) {
                    statusUi = StatusUiDetailLaporan.Success(
                        current.detail.copy(
                            sudahVoting = result.sudahVoting,
                            jumlahVoting = result.jumlahVoting
                        )
                    )
                    onSuccess()
                } else {
                    snackbarMessage = repository.extractErrorMessage(
                        response,
                        "Gagal memproses dukungan (${response.code()})."
                    )
                }
            } catch (_: IOException) {
                snackbarMessage = "Gagal terhubung ke server. Dukungan tidak berubah."
            } catch (e: Exception) {
                snackbarMessage = e.message ?: "Terjadi kesalahan saat memproses dukungan."
            } finally {
                isVotingLoading = false
            }
        }
    }

    fun kirimKomentar() {
        if (isSendingKomentar) return
        val current = statusUi as? StatusUiDetailLaporan.Success ?: return

        val err = InputValidator.validateKomentar(komentarInput)
        if (err != null) {
            komentarError = err
            return
        }

        viewModelScope.launch {
            isSendingKomentar = true
            try {
                val response = repository.kirimKomentar(
                    laporanId = laporanId,
                    request = KomentarRequest(isiKomentar = komentarInput.trim())
                )
                val created = response.body()?.data
                if (response.isSuccessful && created != null) {
                    komentarInput = ""
                    komentarError = null
                    statusUi = StatusUiDetailLaporan.Success(
                        current.detail.copy(
                            komentar = current.detail.komentar + created
                        )
                    )
                } else {
                    snackbarMessage = repository.extractErrorMessage(
                        response,
                        "Gagal mengirim komentar (${response.code()})."
                    )
                }
            } catch (_: IOException) {
                snackbarMessage = "Gagal terhubung ke server. Komentar gagal dikirim."
            } catch (e: Exception) {
                snackbarMessage = e.message ?: "Terjadi kesalahan saat mengirim komentar."
            } finally {
                isSendingKomentar = false
            }
        }
    }

    fun consumeSnackbarMessage() {
        snackbarMessage = null
    }
}
