package com.example.laporwarga.viewmodel

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.laporwarga.modeldata.FormLaporanState
import com.example.laporwarga.modeldata.KategoriDto
import com.example.laporwarga.repositori.RepositoryLaporWarga
import com.example.laporwarga.uicontroller.route.DestinasiEditLaporan
import com.example.laporwarga.util.InputValidator
import com.example.laporwarga.util.MultipartHelper
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface StatusLoadEditLaporan {
    data object Loading : StatusLoadEditLaporan
    data object Ready : StatusLoadEditLaporan
    data class Error(val message: String) : StatusLoadEditLaporan
}

class EditLaporanViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: RepositoryLaporWarga
) : ViewModel() {

    private val laporanId: Int = checkNotNull(savedStateHandle[DestinasiEditLaporan.laporanIdArg])

    var statusLoad: StatusLoadEditLaporan by mutableStateOf(StatusLoadEditLaporan.Loading)
        private set

    var formState by mutableStateOf(FormLaporanState())
        private set

    var daftarKategori by mutableStateOf<List<KategoriDto>>(emptyList())
        private set

    var statusSubmit: StatusSubmitLaporan by mutableStateOf(StatusSubmitLaporan.Idle)
        private set

    init {
        loadInitialData()
    }

    fun loadInitialData() {
        viewModelScope.launch {
            statusLoad = StatusLoadEditLaporan.Loading
            try {
                val katRes = repository.getKategori()
                if (katRes.isSuccessful) {
                    daftarKategori = katRes.body()?.data.orEmpty()
                }

                val detailRes = repository.getDetailLaporan(laporanId)
                val detail = detailRes.body()?.data
                if (detailRes.isSuccessful && detail != null) {
                    if (!detail.status.equals("MENUNGGU", ignoreCase = true)) {
                        statusLoad = StatusLoadEditLaporan.Error(
                            "Laporan tidak dapat diubah karena status sudah tidak Menunggu."
                        )
                        return@launch
                    }
                    formState = FormLaporanState(
                        judul = detail.judul,
                        kategoriId = detail.kategoriId,
                        patokanLokasi = detail.patokanLokasi,
                        deskripsi = detail.deskripsi,
                        existingFotoUrl = detail.fotoUrl,
                        selectedFotoName = "Foto laporan saat ini"
                    )
                    statusLoad = StatusLoadEditLaporan.Ready
                } else {
                    val errMsg = repository.extractErrorMessage(
                        detailRes,
                        "Gagal memuat data laporan (${detailRes.code()})."
                    )
                    statusLoad = StatusLoadEditLaporan.Error(errMsg)
                }
            } catch (_: IOException) {
                statusLoad = StatusLoadEditLaporan.Error(
                    "Gagal terhubung ke server. Periksa koneksi jaringan Anda."
                )
            } catch (e: Exception) {
                statusLoad = StatusLoadEditLaporan.Error(
                    e.message ?: "Terjadi kesalahan saat memuat data laporan."
                )
            }
        }
    }

    fun onJudulChange(value: String) {
        if (value.length <= 100) {
            formState = formState.copy(
                judul = value,
                judulError = if (value.isBlank()) null else InputValidator.validateJudul(value)
            )
        }
    }

    fun onKategoriSelect(kategoriId: Int) {
        formState = formState.copy(
            kategoriId = kategoriId,
            kategoriError = null
        )
    }

    fun onPatokanLokasiChange(value: String) {
        if (value.length <= 100) {
            formState = formState.copy(
                patokanLokasi = value,
                patokanLokasiError = if (value.isBlank()) null else InputValidator.validatePatokanLokasi(value)
            )
        }
    }

    fun onDeskripsiChange(value: String) {
        if (value.length <= 300) {
            formState = formState.copy(
                deskripsi = value,
                deskripsiError = if (value.isBlank()) null else InputValidator.validateDeskripsi(value)
            )
        }
    }

    fun onFotoSelected(context: Context, uri: Uri) {
        val fileName = MultipartHelper.getFileName(context, uri)
        formState = formState.copy(
            selectedFotoUri = uri,
            selectedFotoName = fileName,
            fotoError = null
        )
    }

    fun simpanPerubahan(context: Context) {
        if (statusSubmit is StatusSubmitLaporan.Loading) return

        val judulErr = InputValidator.validateJudul(formState.judul)
        val kategoriErr = if (formState.kategoriId == null) "Kategori masalah wajib dipilih" else null
        val lokasiErr = InputValidator.validatePatokanLokasi(formState.patokanLokasi)
        val deskripsiErr = InputValidator.validateDeskripsi(formState.deskripsi)

        formState = formState.copy(
            judulError = judulErr,
            kategoriError = kategoriErr,
            patokanLokasiError = lokasiErr,
            deskripsiError = deskripsiErr
        )

        if (listOf(judulErr, kategoriErr, lokasiErr, deskripsiErr).any { it != null }) {
            return
        }

        val kategoriId = formState.kategoriId ?: return

        viewModelScope.launch {
            statusSubmit = StatusSubmitLaporan.Loading

            val fotoPart = formState.selectedFotoUri?.let { uri ->
                MultipartHelper.uriToFotoPart(context, uri).getOrElse { err ->
                    formState = formState.copy(fotoError = err.message)
                    statusSubmit = StatusSubmitLaporan.Error(err.message ?: "Berkas foto tidak valid.")
                    return@launch
                }
            }

            statusSubmit = try {
                val response = repository.editLaporan(
                    laporanId = laporanId,
                    judul = formState.judul.trim(),
                    kategoriId = kategoriId,
                    patokanLokasi = formState.patokanLokasi.trim(),
                    deskripsi = formState.deskripsi.trim(),
                    foto = fotoPart
                )
                if (response.isSuccessful) {
                    val msg = response.body()?.message?.ifBlank { "Perubahan laporan berhasil disimpan." }
                        ?: "Perubahan laporan berhasil disimpan."
                    StatusSubmitLaporan.Success(msg)
                } else {
                    val errMsg = repository.extractErrorMessage(
                        response,
                        "Gagal menyimpan perubahan (${response.code()})."
                    )
                    StatusSubmitLaporan.Error(errMsg)
                }
            } catch (_: IOException) {
                StatusSubmitLaporan.Error("Gagal terhubung ke server. Periksa koneksi jaringan Anda.")
            } catch (e: Exception) {
                StatusSubmitLaporan.Error(e.message ?: "Terjadi kesalahan saat mengubah laporan.")
            }
        }
    }

    fun resetStatus() {
        statusSubmit = StatusSubmitLaporan.Idle
    }
}
