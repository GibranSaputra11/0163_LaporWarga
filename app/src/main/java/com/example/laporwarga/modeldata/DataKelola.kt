package com.example.laporwarga.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class KelolaListResponse(
    val message: String = "",
    @SerialName("status_filter")
    val statusFilter: String = "MENUNGGU",
    val ringkasan: RingkasanStatusDto? = null,
    val data: List<LaporanRingkasDto> = emptyList()
)

@Serializable
data class UpdateStatusRequest(
    val status: String
)

@Serializable
data class TindakLanjutRequest(
    @SerialName("isi_catatan")
    val isiCatatan: String
)

@Serializable
data class TindakLanjutResponse(
    val message: String = "",
    val data: TindakLanjutDto? = null
)
