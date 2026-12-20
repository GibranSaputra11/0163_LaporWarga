package com.example.laporwarga.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class KategoriDto(
    @SerialName("kategori_id")
    val kategoriId: Int = 0,
    @SerialName("nama_kategori")
    val namaKategori: String = ""
)

@Serializable
data class KategoriListResponse(
    val message: String = "",
    val data: List<KategoriDto> = emptyList()
)

@Serializable
data class PelaporDto(
    @SerialName("user_id")
    val userId: Int = 0,
    val username: String = "",
    @SerialName("no_telepon")
    val noTelepon: String? = null,
    val alamat: String? = null
)

@Serializable
data class TindakLanjutDto(
    @SerialName("tindak_lanjut_id")
    val tindakLanjutId: Int = 0,
    @SerialName("laporan_id")
    val laporanId: Int = 0,
    @SerialName("user_id")
    val userId: Int = 0,
    @SerialName("penulis_username")
    val penulisUsername: String = "Pak Dukuh",
    @SerialName("isi_catatan")
    val isiCatatan: String = "",
    @SerialName("dibuat_pada")
    val dibuatPada: String = "",
    @SerialName("diperbarui_pada")
    val diperbaruiPada: String = ""
)

@Serializable
data class KomentarDto(
    @SerialName("komentar_id")
    val komentarId: Int = 0,
    @SerialName("laporan_id")
    val laporanId: Int = 0,
    @SerialName("user_id")
    val userId: Int = 0,
    val username: String = "",
    val peran: String = "WARGA",
    @SerialName("isi_komentar")
    val isiKomentar: String = "",
    @SerialName("dibuat_pada")
    val dibuatPada: String = ""
)

@Serializable
data class LaporanRingkasDto(
    @SerialName("laporan_id")
    val laporanId: Int = 0,
    @SerialName("user_id")
    val userId: Int = 0,
    @SerialName("kategori_id")
    val kategoriId: Int = 0,
    @SerialName("nama_kategori")
    val namaKategori: String = "",
    val judul: String = "",
    @SerialName("patokan_lokasi")
    val patokanLokasi: String = "",
    val deskripsi: String = "",
    @SerialName("foto_url")
    val fotoUrl: String = "",
    val status: String = "MENUNGGU",
    @SerialName("dibuat_pada")
    val dibuatPada: String = "",
    val pelapor: PelaporDto? = null,
    @SerialName("jumlah_voting")
    val jumlahVoting: Int = 0,
    @SerialName("sudah_voting")
    val sudahVoting: Boolean = false,
    @SerialName("tindak_lanjut")
    val tindakLanjut: TindakLanjutDto? = null
)

@Serializable
data class LaporanDetailDto(
    @SerialName("laporan_id")
    val laporanId: Int = 0,
    @SerialName("user_id")
    val userId: Int = 0,
    @SerialName("kategori_id")
    val kategoriId: Int = 0,
    @SerialName("nama_kategori")
    val namaKategori: String = "",
    val judul: String = "",
    @SerialName("patokan_lokasi")
    val patokanLokasi: String = "",
    val deskripsi: String = "",
    @SerialName("foto_url")
    val fotoUrl: String = "",
    val status: String = "MENUNGGU",
    @SerialName("dibuat_pada")
    val dibuatPada: String = "",
    val pelapor: PelaporDto? = null,
    @SerialName("jumlah_voting")
    val jumlahVoting: Int = 0,
    @SerialName("sudah_voting")
    val sudahVoting: Boolean = false,
    @SerialName("tindak_lanjut")
    val tindakLanjut: TindakLanjutDto? = null,
    val komentar: List<KomentarDto> = emptyList()
)

@Serializable
data class RingkasanStatusDto(
    val total: Int = 0,
    val menunggu: Int = 0,
    val diproses: Int = 0,
    val selesai: Int = 0,
    val ditolak: Int = 0
)

@Serializable
data class LaporanListResponse(
    val message: String = "",
    val ringkasan: RingkasanStatusDto? = null,
    val data: List<LaporanRingkasDto> = emptyList()
)

@Serializable
data class LaporanSingleResponse(
    val message: String = "",
    val data: LaporanRingkasDto? = null
)

@Serializable
data class LaporanDetailResponse(
    val message: String = "",
    val data: LaporanDetailDto? = null
)

@Serializable
data class VotingToggleData(
    @SerialName("laporan_id")
    val laporanId: Int = 0,
    @SerialName("sudah_voting")
    val sudahVoting: Boolean = false,
    @SerialName("jumlah_voting")
    val jumlahVoting: Int = 0
)

@Serializable
data class VotingToggleResponse(
    val message: String = "",
    val data: VotingToggleData? = null
)

@Serializable
data class KomentarRequest(
    @SerialName("isi_komentar")
    val isiKomentar: String
)

@Serializable
data class KomentarCreateResponse(
    val message: String = "",
    val data: KomentarDto? = null
)
