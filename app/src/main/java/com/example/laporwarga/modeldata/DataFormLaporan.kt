package com.example.laporwarga.modeldata

import android.net.Uri

data class FormLaporanState(
    val judul: String = "",
    val kategoriId: Int? = null,
    val patokanLokasi: String = "",
    val deskripsi: String = "",
    val selectedFotoUri: Uri? = null,
    val selectedFotoName: String = "",
    val existingFotoUrl: String = "",
    val judulError: String? = null,
    val kategoriError: String? = null,
    val patokanLokasiError: String? = null,
    val deskripsiError: String? = null,
    val fotoError: String? = null
) {
    val hasAnyFoto: Boolean
        get() = selectedFotoUri != null || existingFotoUrl.isNotBlank()
}
