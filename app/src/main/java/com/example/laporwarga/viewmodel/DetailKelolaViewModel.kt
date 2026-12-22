package com.example.laporwarga.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.laporwarga.modeldata.LaporanRingkasDto
import com.example.laporwarga.repositori.RepositoryLaporWarga
import com.example.laporwarga.uicontroller.route.DestinasiDetailKelola
import com.example.laporwarga.util.InputValidator
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface StatusUiDetailKelola {
    data object Loading : StatusUiDetailKelola
    data class Success(val laporan: LaporanRingkasDto) : StatusUiDetailKelola
    data class Error(val message: String) : StatusUiDetailKelola
}

class DetailKelolaViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: RepositoryLaporWarga
) : ViewModel() {

    private val laporanId: Int = checkNotNull(savedStateHandle[DestinasiDetailKelola.laporanIdArg])

    var statusUi: StatusUiDetailKelola by mutableStateOf(StatusUiDetailKelola.Loading)
        private set

    var selectedStatus: String by mutableStateOf("MENUNGGU")
        private set

    var isSavingStatus: Boolean by mutableStateOf(false)
        private set

    var catatanInput: String by mutableStateOf("")
        private set

    var catatanError: String? by mutableStateOf(null)
        private set

    var isEditingBanner: Boolean by mutableStateOf(false)
        private set

    var isSavingBanner: Boolean by mutableStateOf(false)
        private set

    var isDeletingBanner: Boolean by mutableStateOf(false)
        private set

    var isDeletingLaporan: Boolean by mutableStateOf(false)
        private set

    var snackbarMessage: String? by mutableStateOf(null)
        private set

    init {
        loadDetailKelola()
    }

    fun loadDetailKelola() {
        viewModelScope.launch {
            statusUi = StatusUiDetailKelola.Loading
            try {
                val response = repository.getDetailKelola(laporanId)
                val data = response.body()?.data
                if (response.isSuccessful && data != null) {
                    selectedStatus = data.status.uppercase()
                    statusUi = StatusUiDetailKelola.Success(data)
                } else {
                    val errMsg = repository.extractErrorMessage(
                        response,
                        "Gagal memuat detail kelola laporan (${response.code()})."
                    )
                    statusUi = StatusUiDetailKelola.Error(errMsg)
                }
            } catch (_: IOException) {
                statusUi = StatusUiDetailKelola.Error(
                    "Gagal terhubung ke server. Periksa koneksi jaringan Anda."
                )
            } catch (e: Exception) {
                statusUi = StatusUiDetailKelola.Error(
                    e.message ?: "Terjadi kesalahan saat memuat detail kelola."
                )
            }
        }
    }

    fun onStatusSelect(status: String) {
        selectedStatus = status.uppercase()
    }

    fun simpanStatus(onStatusUpdated: () -> Unit) {
        if (isSavingStatus) return
        val current = (statusUi as? StatusUiDetailKelola.Success)?.laporan ?: return
        if (current.status.equals(selectedStatus, ignoreCase = true)) {
            snackbarMessage = "Status laporan sudah $selectedStatus."
            return
        }

        viewModelScope.launch {
            isSavingStatus = true
            try {
                val response = repository.ubahStatusLaporan(laporanId, selectedStatus)
                val updated = response.body()?.data
                if (response.isSuccessful && updated != null) {
                    selectedStatus = updated.status.uppercase()
                    statusUi = StatusUiDetailKelola.Success(updated)
                    snackbarMessage = response.body()?.message?.ifBlank {
                        "Status laporan berhasil diperbarui."
                    } ?: "Status laporan berhasil diperbarui."
                    onStatusUpdated()
                } else {
                    snackbarMessage = repository.extractErrorMessage(
                        response,
                        "Gagal memperbarui status laporan (${response.code()})."
                    )
                }
            } catch (_: IOException) {
                snackbarMessage = "Gagal terhubung ke server. Status belum diperbarui."
            } catch (e: Exception) {
                snackbarMessage = e.message ?: "Terjadi kesalahan saat mengubah status."
            } finally {
                isSavingStatus = false
            }
        }
    }

    fun onCatatanChange(value: String) {
        if (value.length <= 300) {
            catatanInput = value
            catatanError = if (value.isBlank()) {
                null
            } else {
                InputValidator.validateDeskripsi(value, "Catatan tindak lanjut")
            }
        }
    }

    fun mulaiEditBanner() {
        val existing = (statusUi as? StatusUiDetailKelola.Success)?.laporan?.tindakLanjut ?: return
        catatanInput = existing.isiCatatan
        catatanError = null
        isEditingBanner = true
    }

    fun batalEditBanner() {
        catatanInput = ""
        catatanError = null
        isEditingBanner = false
    }

    fun simpanBanner(onBannerUpdated: () -> Unit) {
        if (isSavingBanner) return
        val current = (statusUi as? StatusUiDetailKelola.Success)?.laporan ?: return

        val err = InputValidator.validateDeskripsi(catatanInput, "Catatan tindak lanjut")
        catatanError = err
        if (err != null) return

        val sudahAdaBanner = current.tindakLanjut != null

        viewModelScope.launch {
            isSavingBanner = true
            try {
                val response = if (sudahAdaBanner) {
                    repository.ubahTindakLanjut(laporanId, catatanInput.trim())
                } else {
                    repository.buatTindakLanjut(laporanId, catatanInput.trim())
                }
                val newBanner = response.body()?.data
                if (response.isSuccessful && newBanner != null) {
                    statusUi = StatusUiDetailKelola.Success(
                        current.copy(tindakLanjut = newBanner)
                    )
                    catatanInput = ""
                    catatanError = null
                    isEditingBanner = false
                    snackbarMessage = response.body()?.message?.ifBlank {
                        if (sudahAdaBanner) "Perubahan pengumuman disimpan." else "Pengumuman tindak lanjut diterbitkan."
                    } ?: "Pengumuman tindak lanjut berhasil disimpan."
                    onBannerUpdated()
                } else {
                    snackbarMessage = repository.extractErrorMessage(
                        response,
                        "Gagal menyimpan catatan tindak lanjut (${response.code()})."
                    )
                }
            } catch (_: IOException) {
                snackbarMessage = "Gagal terhubung ke server. Pengumuman gagal disimpan."
            } catch (e: Exception) {
                snackbarMessage = e.message ?: "Terjadi kesalahan saat menyimpan pengumuman."
            } finally {
                isSavingBanner = false
            }
        }
    }

    fun hapusBanner(onDone: () -> Unit) {
        if (isDeletingBanner) return
        val current = (statusUi as? StatusUiDetailKelola.Success)?.laporan ?: return

        viewModelScope.launch {
            isDeletingBanner = true
            try {
                val response = repository.hapusTindakLanjut(laporanId)
                if (response.isSuccessful) {
                    statusUi = StatusUiDetailKelola.Success(current.copy(tindakLanjut = null))
                    catatanInput = ""
                    catatanError = null
                    isEditingBanner = false
                    snackbarMessage = response.body()?.message?.ifBlank {
                        "Pengumuman tindak lanjut berhasil dihapus."
                    } ?: "Pengumuman tindak lanjut berhasil dihapus."
                } else {
                    snackbarMessage = repository.extractErrorMessage(
                        response,
                        "Gagal menghapus pengumuman (${response.code()})."
                    )
                }
            } catch (_: IOException) {
                snackbarMessage = "Gagal terhubung ke server. Pengumuman gagal dihapus."
            } catch (e: Exception) {
                snackbarMessage = e.message ?: "Terjadi kesalahan saat menghapus pengumuman."
            } finally {
                isDeletingBanner = false
                onDone()
            }
        }
    }

    fun hapusLaporanSpam(
        onSuccess: (String) -> Unit,
        onDismissDialog: () -> Unit
    ) {
        if (isDeletingLaporan) return
        viewModelScope.launch {
            isDeletingLaporan = true
            try {
                val response = repository.hapusLaporan(laporanId)
                if (response.isSuccessful) {
                    val msg = response.body()?.message?.ifBlank {
                        "Laporan spam berhasil dihapus permanen."
                    } ?: "Laporan spam berhasil dihapus permanen."
                    onDismissDialog()
                    onSuccess(msg)
                } else {
                    onDismissDialog()
                    snackbarMessage = repository.extractErrorMessage(
                        response,
                        "Gagal menghapus laporan (${response.code()})."
                    )
                }
            } catch (_: IOException) {
                onDismissDialog()
                snackbarMessage = "Gagal terhubung ke server. Laporan gagal dihapus."
            } catch (e: Exception) {
                onDismissDialog()
                snackbarMessage = e.message ?: "Terjadi kesalahan saat menghapus laporan."
            } finally {
                isDeletingLaporan = false
            }
        }
    }

    fun consumeSnackbarMessage() {
        snackbarMessage = null
    }
}
