package com.example.laporwarga.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.laporwarga.R
import com.example.laporwarga.modeldata.RingkasanStatusDto
import com.example.laporwarga.ui.theme.BorderLight
import com.example.laporwarga.ui.theme.NavyContainer
import com.example.laporwarga.ui.theme.NavyPrimary
import com.example.laporwarga.ui.theme.StatusDiprosesBg
import com.example.laporwarga.ui.theme.StatusDiprosesText
import com.example.laporwarga.ui.theme.StatusDitolakBg
import com.example.laporwarga.ui.theme.StatusDitolakText
import com.example.laporwarga.ui.theme.StatusMenungguBg
import com.example.laporwarga.ui.theme.StatusMenungguText
import com.example.laporwarga.ui.theme.StatusSelesaiBg
import com.example.laporwarga.ui.theme.StatusSelesaiText
import com.example.laporwarga.ui.theme.SurfaceWhite
import com.example.laporwarga.ui.theme.TextMuted
import com.example.laporwarga.ui.theme.TextPrimary

@Composable
fun LaporanSayaHeaderRingkasan(
    ringkasan: RingkasanStatusDto,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SurfaceWhite
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.laporan_saya_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    Surface(
                        color = NavyContainer,
                        shape = CircleShape
                    ) {
                        Text(
                            text = "Total: ${ringkasan.total}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = stringResource(R.string.laporan_saya_helper),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KotakRingkasanStatus(
                        label = stringResource(R.string.status_menunggu),
                        jumlah = ringkasan.menunggu,
                        bgColor = StatusMenungguBg,
                        textColor = StatusMenungguText,
                        modifier = Modifier.weight(1f)
                    )
                    KotakRingkasanStatus(
                        label = stringResource(R.string.status_diproses),
                        jumlah = ringkasan.diproses,
                        bgColor = StatusDiprosesBg,
                        textColor = StatusDiprosesText,
                        modifier = Modifier.weight(1f)
                    )
                    KotakRingkasanStatus(
                        label = stringResource(R.string.status_selesai),
                        jumlah = ringkasan.selesai,
                        bgColor = StatusSelesaiBg,
                        textColor = StatusSelesaiText,
                        modifier = Modifier.weight(1f)
                    )
                    KotakRingkasanStatus(
                        label = stringResource(R.string.status_ditolak),
                        jumlah = ringkasan.ditolak,
                        bgColor = StatusDitolakBg,
                        textColor = StatusDitolakText,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            HorizontalDivider(thickness = 1.dp, color = BorderLight)
        }
    }
}

@Composable
private fun KotakRingkasanStatus(
    label: String,
    jumlah: Int,
    bgColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = bgColor,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, textColor.copy(alpha = 0.12f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = jumlah.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                fontWeight = FontWeight.SemiBold,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
