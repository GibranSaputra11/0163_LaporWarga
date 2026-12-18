package com.example.laporwarga.uicontroller.route

import com.example.laporwarga.R

object DestinasiDetailKelola : DestinasiNavigasi {
    override val route = "kelola/detail"
    override val titleRes = R.string.kelola_detail_title
    const val laporanIdArg = "laporanId"
    val routeWithArgs = "$route/{$laporanIdArg}"

    fun createRoute(laporanId: Int): String = "$route/$laporanId"
}
