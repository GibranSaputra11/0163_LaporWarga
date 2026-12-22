package com.example.laporwarga.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.laporwarga.repositori.AplikasiLaporWarga

fun CreationExtras.aplikasiLaporWarga(): AplikasiLaporWarga = (
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiLaporWarga
)

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            AuthViewModel(aplikasiLaporWarga().container.repositoryLaporWarga)
        }
        initializer {
            AkunViewModel(aplikasiLaporWarga().container.repositoryLaporWarga)
        }
        initializer {
            BerandaViewModel(aplikasiLaporWarga().container.repositoryLaporWarga)
        }
        initializer {
            DetailLaporanViewModel(
                savedStateHandle = this.createSavedStateHandle(),
                repository = aplikasiLaporWarga().container.repositoryLaporWarga
            )
        }
        initializer {
            TambahLaporanViewModel(aplikasiLaporWarga().container.repositoryLaporWarga)
        }
        initializer {
            EditLaporanViewModel(
                savedStateHandle = this.createSavedStateHandle(),
                repository = aplikasiLaporWarga().container.repositoryLaporWarga
            )
        }
        initializer {
            LaporanSayaViewModel(aplikasiLaporWarga().container.repositoryLaporWarga)
        }
        initializer {
            KelolaViewModel(aplikasiLaporWarga().container.repositoryLaporWarga)
        }
        initializer {
            DetailKelolaViewModel(
                savedStateHandle = this.createSavedStateHandle(),
                repository = aplikasiLaporWarga().container.repositoryLaporWarga
            )
        }
    }
}
