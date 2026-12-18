package com.example.laporwarga.uicontroller.route

import com.example.laporwarga.R

object DestinasiDetailLaporan : DestinasiNavigasi {
    override val route = "laporan/detail"
    override val titleRes = R.string.detail_title
    const val laporanIdArg = "laporanId"
    val routeWithArgs = "$route/{$laporanIdArg}"

    fun createRoute(laporanId: Int): String = "$route/$laporanId"
}
