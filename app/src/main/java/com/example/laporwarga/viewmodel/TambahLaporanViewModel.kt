package com.example.laporwarga.viewmodel

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.laporwarga.modeldata.FormLaporanState
import com.example.laporwarga.modeldata.KategoriDto
import com.example.laporwarga.repositori.RepositoryLaporWarga
import com.example.laporwarga.util.InputValidator
import com.example.laporwarga.util.MultipartHelper
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface StatusSubmitLaporan {
    data object Idle : StatusSubmitLaporan
    data object Loading : StatusSubmitLaporan
    data class Success(val message: String) : StatusSubmitLaporan
    data class Error(val message: String) : StatusSubmitLaporan
}

class TambahLaporanViewModel(
    private val repository: RepositoryLaporWarga
) : ViewModel() {

    var formState by mutableStateOf(FormLaporanState())
        private set

    var daftarKategori by mutableStateOf<List<KategoriDto>>(emptyList())
        private set

    var statusSubmit: StatusSubmitLaporan by mutableStateOf(StatusSubmitLaporan.Idle)
        private set

    init {
        loadKategori()
    }

    fun loadKategori() {
        viewModelScope.launch {
            try {
                val response = repository.getKategori()
                if (response.isSuccessful) {
                    daftarKategori = response.body()?.data.orEmpty()
                }
            } catch (_: Exception) {
                // Kategori akan dicoba muat ulang jika kosong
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

    fun kirimLaporan(context: Context) {
        if (statusSubmit is StatusSubmitLaporan.Loading) return

        val judulErr = InputValidator.validateJudul(formState.judul)
        val kategoriErr = if (formState.kategoriId == null) "Kategori masalah wajib dipilih" else null
        val lokasiErr = InputValidator.validatePatokanLokasi(formState.patokanLokasi)
        val deskripsiErr = InputValidator.validateDeskripsi(formState.deskripsi)
        val fotoErr = if (formState.selectedFotoUri == null) {
            "Foto bukti laporan wajib dipilih dari galeri (JPG/PNG)"
        } else {
            null
        }

        formState = formState.copy(
            judulError = judulErr,
            kategoriError = kategoriErr,
            patokanLokasiError = lokasiErr,
            deskripsiError = deskripsiErr,
            fotoError = fotoErr
        )

        if (listOf(judulErr, kategoriErr, lokasiErr, deskripsiErr, fotoErr).any { it != null }) {
            return
        }

        val fotoUri = formState.selectedFotoUri ?: return
        val kategoriId = formState.kategoriId ?: return

        viewModelScope.launch {
            statusSubmit = StatusSubmitLaporan.Loading
            val partResult = MultipartHelper.uriToFotoPart(context, fotoUri)
            val fotoPart = partResult.getOrElse { err ->
                formState = formState.copy(fotoError = err.message)
                statusSubmit = StatusSubmitLaporan.Error(err.message ?: "Berkas foto tidak valid.")
                return@launch
            }

            statusSubmit = try {
                val response = repository.buatLaporan(
                    judul = formState.judul.trim(),
                    kategoriId = kategoriId,
                    patokanLokasi = formState.patokanLokasi.trim(),
                    deskripsi = formState.deskripsi.trim(),
                    foto = fotoPart
                )
                if (response.isSuccessful) {
                    val msg = response.body()?.message?.ifBlank { "Laporan berhasil dikirim." }
                        ?: "Laporan berhasil dikirim."
                    formState = FormLaporanState()
                    StatusSubmitLaporan.Success(msg)
                } else {
                    val errMsg = repository.extractErrorMessage(
                        response,
                        "Gagal mengirim laporan (${response.code()})."
                    )
                    StatusSubmitLaporan.Error(errMsg)
                }
            } catch (_: IOException) {
                StatusSubmitLaporan.Error("Gagal terhubung ke server. Periksa koneksi jaringan Anda.")
            } catch (e: Exception) {
                StatusSubmitLaporan.Error(e.message ?: "Terjadi kesalahan saat mengirim laporan.")
            }
        }
    }

    fun resetStatus() {
        statusSubmit = StatusSubmitLaporan.Idle
    }
}
