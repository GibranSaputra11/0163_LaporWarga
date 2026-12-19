package com.example.laporwarga.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.laporwarga.modeldata.KategoriDto
import com.example.laporwarga.modeldata.LaporanRingkasDto
import com.example.laporwarga.repositori.RepositoryLaporWarga
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface StatusUiBeranda {
    data object Loading : StatusUiBeranda
    data class Success(val daftarLaporan: List<LaporanRingkasDto>) : StatusUiBeranda
    data class Error(val message: String) : StatusUiBeranda
}

class BerandaViewModel(
    private val repository: RepositoryLaporWarga
) : ViewModel() {

    var statusUiBeranda: StatusUiBeranda by mutableStateOf(StatusUiBeranda.Loading)
        private set

    var daftarKategori: List<KategoriDto> by mutableStateOf(emptyList())
        private set

    var searchQuery: String by mutableStateOf("")
        private set

    var selectedKategoriId: Int? by mutableStateOf(null)
        private set

    var selectedSort: String by mutableStateOf("terbaru")
        private set

    var isRefreshing: Boolean by mutableStateOf(false)
        private set

    var votingInProgressIds: Set<Int> by mutableStateOf(emptySet())
        private set

    var snackbarMessage: String? by mutableStateOf(null)
        private set

    private var searchDebounceJob: Job? = null

    val isDefaultBerandaMode: Boolean
        get() = searchQuery.isBlank() && selectedKategoriId == null && selectedSort == "terbaru"

    val hasActiveFilterOrSearch: Boolean
        get() = searchQuery.isNotBlank() || selectedKategoriId != null

    init {
        loadKategori()
        loadLaporan()
    }

    fun loadKategori() {
        viewModelScope.launch {
            try {
                val response = repository.getKategori()
                if (response.isSuccessful) {
                    daftarKategori = response.body()?.data.orEmpty()
                }
            } catch (_: Exception) {
                // Jika gagal memuat kategori awal, coba lagi saat refresh
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
        searchDebounceJob?.cancel()
        searchDebounceJob = viewModelScope.launch {
            delay(350L)
            loadLaporan()
        }
    }

    fun onSelectKategori(kategoriId: Int?) {
        if (selectedKategoriId == kategoriId) return
        selectedKategoriId = kategoriId
        loadLaporan()
    }

    fun onToggleSort() {
        selectedSort = if (selectedSort == "terbaru") "voting" else "terbaru"
        loadLaporan()
    }

    fun refreshBeranda() {
        if (daftarKategori.isEmpty()) {
            loadKategori()
        }
        loadLaporan(fromRefresh = true)
    }

    fun loadLaporan(fromRefresh: Boolean = false) {
        viewModelScope.launch {
            if (fromRefresh) {
                isRefreshing = true
            } else if (statusUiBeranda !is StatusUiBeranda.Success) {
                statusUiBeranda = StatusUiBeranda.Loading
            }

            try {
                val response = repository.getDaftarLaporan(
                    search = searchQuery.trim().ifBlank { null },
                    kategoriId = selectedKategoriId,
                    sort = selectedSort
                )
                if (response.isSuccessful) {
                    val data = response.body()?.data.orEmpty()
                    statusUiBeranda = StatusUiBeranda.Success(data)
                } else {
                    val errMsg = repository.extractErrorMessage(
                        response,
                        "Gagal memuat daftar laporan (${response.code()})."
                    )
                    if (fromRefresh && statusUiBeranda is StatusUiBeranda.Success) {
                        snackbarMessage = errMsg
                    } else {
                        statusUiBeranda = StatusUiBeranda.Error(errMsg)
                    }
                }
            } catch (_: IOException) {
                val errMsg = "Gagal terhubung ke server. Periksa koneksi jaringan Anda."
                if (fromRefresh && statusUiBeranda is StatusUiBeranda.Success) {
                    snackbarMessage = errMsg
                } else {
                    statusUiBeranda = StatusUiBeranda.Error(errMsg)
                }
            } catch (e: Exception) {
                val errMsg = e.message ?: "Terjadi kesalahan saat memuat laporan."
                if (fromRefresh && statusUiBeranda is StatusUiBeranda.Success) {
                    snackbarMessage = errMsg
                } else {
                    statusUiBeranda = StatusUiBeranda.Error(errMsg)
                }
            } finally {
                isRefreshing = false
            }
        }
    }

    fun toggleUpvote(laporanId: Int) {
        if (laporanId in votingInProgressIds) return

        viewModelScope.launch {
            votingInProgressIds = votingInProgressIds + laporanId
            try {
                val response = repository.toggleVoting(laporanId)
                val result = response.body()?.data
                if (response.isSuccessful && result != null) {
                    val current = statusUiBeranda
                    if (current is StatusUiBeranda.Success) {
                        val updatedList = current.daftarLaporan.map { item ->
                            if (item.laporanId == laporanId) {
                                item.copy(
                                    sudahVoting = result.sudahVoting,
                                    jumlahVoting = result.jumlahVoting
                                )
                            } else {
                                item
                            }
                        }
                        val sortedList = if (selectedSort == "voting") {
                            updatedList.sortedByDescending { it.jumlahVoting }
                        } else {
                            updatedList
                        }
                        statusUiBeranda = StatusUiBeranda.Success(sortedList)
                    }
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
                votingInProgressIds = votingInProgressIds - laporanId
            }
        }
    }

    fun consumeSnackbarMessage() {
        snackbarMessage = null
    }
}
