package com.example.laporwarga.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.laporwarga.R
import com.example.laporwarga.modeldata.LaporanRingkasDto
import com.example.laporwarga.modeldata.PelaporDto
import com.example.laporwarga.ui.theme.BorderLight
import com.example.laporwarga.ui.theme.NavyBorder
import com.example.laporwarga.ui.theme.NavyContainer
import com.example.laporwarga.ui.theme.NavyPrimary
import com.example.laporwarga.ui.theme.StatusDiprosesBg
import com.example.laporwarga.ui.theme.StatusDiprosesDot
import com.example.laporwarga.ui.theme.StatusDiprosesText
import com.example.laporwarga.ui.theme.StatusDitolakBg
import com.example.laporwarga.ui.theme.StatusDitolakDot
import com.example.laporwarga.ui.theme.StatusDitolakText
import com.example.laporwarga.ui.theme.StatusMenungguBg
import com.example.laporwarga.ui.theme.StatusMenungguDot
import com.example.laporwarga.ui.theme.StatusMenungguText
import com.example.laporwarga.ui.theme.StatusSelesaiBg
import com.example.laporwarga.ui.theme.StatusSelesaiDot
import com.example.laporwarga.ui.theme.StatusSelesaiText
import com.example.laporwarga.ui.theme.SurfaceVariantLight
import com.example.laporwarga.ui.theme.SurfaceWhite
import com.example.laporwarga.ui.theme.TealSoftBg
import com.example.laporwarga.ui.theme.TealText
import com.example.laporwarga.ui.theme.TextEditorial
import com.example.laporwarga.ui.theme.TextMuted
import com.example.laporwarga.ui.theme.TextPrimary
import com.example.laporwarga.ui.theme.TextSecondary
import com.example.laporwarga.util.DateFormatter
import com.example.laporwarga.view.components.StatusLaporanBadge

@Composable
fun KartuRingkasanLaporanKelola(
    laporan: LaporanRingkasDto,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, BorderLight)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceVariantLight)
                ) {
                    AsyncImage(
                        model = laporan.fotoUrl,
                        contentDescription = laporan.judul,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(92.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = laporan.namaKategori.ifBlank { "Umum" },
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 6.dp)
                        )
                        StatusLaporanBadge(status = laporan.status)
                    }

                    Text(
                        text = laporan.judul,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = laporan.patokanLokasi,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (laporan.deskripsi.isNotBlank()) {
                Text(
                    text = laporan.deskripsi,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                    color = TextEditorial
                )
            }

            HorizontalDivider(thickness = 1.dp, color = BorderLight)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = DateFormatter.formatTanggalLengkap(laporan.dibuatPada),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Normal,
                        color = TextMuted
                    )
                }

                Surface(
                    color = TealSoftBg,
                    shape = CircleShape
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ThumbUp,
                            contentDescription = null,
                            tint = TealText,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "${laporan.jumlahVoting} dukungan",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = TealText
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun KartuIdentitasPelaporPrivat(
    pelapor: PelaporDto?,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = NavyContainer,
        border = BorderStroke(1.dp, NavyBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = NavyPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(R.string.section_identitas_pelapor),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary
                )
            }

            HorizontalDivider(thickness = 1.dp, color = NavyBorder)

            BarisInfoPelapor(
                icon = Icons.Rounded.Person,
                label = stringResource(R.string.label_username),
                value = pelapor?.username?.ifBlank { "-" } ?: "-",
                valueColor = TextPrimary
            )
            BarisInfoPelapor(
                icon = Icons.Rounded.Phone,
                label = stringResource(R.string.label_no_telepon),
                value = pelapor?.noTelepon?.ifBlank { "-" } ?: "-",
                valueColor = TealText,
                valueBold = true
            )
            BarisInfoPelapor(
                icon = Icons.Rounded.Home,
                label = stringResource(R.string.label_alamat),
                value = pelapor?.alamat?.ifBlank { "-" } ?: "-",
                valueColor = TextPrimary
            )
        }
    }
}

@Composable
private fun BarisInfoPelapor(
    icon: ImageVector,
    label: String,
    value: String,
    valueColor: Color,
    valueBold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = NavyPrimary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(16.dp)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Normal,
                color = TextMuted
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (valueBold) FontWeight.Bold else FontWeight.Medium,
                color = valueColor
            )
        }
    }
}

private data class OpsiStatusLaporan(
    val kode: String,
    val labelRes: Int,
    val bgColor: Color,
    val textColor: Color,
    val dotColor: Color
)

@Composable
fun BagianPerbaruiStatus(
    currentStatus: String,
    selectedStatus: String,
    isSaving: Boolean,
    onSelectStatus: (String) -> Unit,
    onSimpanStatus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val opsiList = listOf(
        OpsiStatusLaporan("MENUNGGU", R.string.status_menunggu, StatusMenungguBg, StatusMenungguText, StatusMenungguDot),
        OpsiStatusLaporan("DIPROSES", R.string.status_diproses, StatusDiprosesBg, StatusDiprosesText, StatusDiprosesDot),
        OpsiStatusLaporan("SELESAI", R.string.status_selesai, StatusSelesaiBg, StatusSelesaiText, StatusSelesaiDot),
        OpsiStatusLaporan("DITOLAK", R.string.status_ditolak, StatusDitolakBg, StatusDitolakText, StatusDitolakDot)
    )
    val adaPerubahan = !currentStatus.equals(selectedStatus, ignoreCase = true)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, BorderLight)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.section_perbarui_status),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            opsiList.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { opsi ->
                        val isSelected = selectedStatus.equals(opsi.kode, ignoreCase = true)
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = !isSaving) { onSelectStatus(opsi.kode) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) opsi.bgColor else SurfaceVariantLight,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) opsi.dotColor else BorderLight
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(opsi.dotColor)
                                    )
                                    Text(
                                        text = stringResource(opsi.labelRes),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) opsi.textColor else TextSecondary
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = opsi.dotColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onSimpanStatus,
                enabled = !isSaving && adaPerubahan,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NavyPrimary,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Text(
                        text = stringResource(R.string.btn_simpan_status),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
