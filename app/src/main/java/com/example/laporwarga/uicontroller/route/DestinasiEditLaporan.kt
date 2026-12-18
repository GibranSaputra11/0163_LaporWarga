package com.example.laporwarga.uicontroller.route

import com.example.laporwarga.R

object DestinasiEditLaporan : DestinasiNavigasi {
    override val route = "laporan/edit"
    override val titleRes = R.string.edit_laporan_title
    const val laporanIdArg = "laporanId"
    val routeWithArgs = "$route/{$laporanIdArg}"

    fun createRoute(laporanId: Int): String = "$route/$laporanId"
}
