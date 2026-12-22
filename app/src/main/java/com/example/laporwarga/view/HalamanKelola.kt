package com.example.laporwarga.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.laporwarga.R
import com.example.laporwarga.modeldata.RingkasanStatusDto
import com.example.laporwarga.ui.theme.BorderLight
import com.example.laporwarga.ui.theme.NavyPrimary
import com.example.laporwarga.ui.theme.SurfaceVariantLight
import com.example.laporwarga.ui.theme.SurfaceWhite
import com.example.laporwarga.ui.theme.TextPrimary
import com.example.laporwarga.ui.theme.TextSecondary
import com.example.laporwarga.view.components.PeranPillBadge

private data class TabStatusKelola(
    val kode: String,
    val labelRes: Int,
    val jumlah: Int
)

@Composable
fun KelolaHeaderTabStatus(
    selectedStatus: String,
    ringkasan: RingkasanStatusDto,
    onSelectStatus: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val daftarTab = listOf(
        TabStatusKelola("MENUNGGU", R.string.status_menunggu, ringkasan.menunggu),
        TabStatusKelola("DIPROSES", R.string.status_diproses, ringkasan.diproses),
        TabStatusKelola("SELESAI", R.string.status_selesai, ringkasan.selesai),
        TabStatusKelola("DITOLAK", R.string.status_ditolak, ringkasan.ditolak)
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SurfaceWhite
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.kelola_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
                PeranPillBadge(isPakDukuh = true)
            }

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(daftarTab, key = { it.kode }) { tab ->
                    val isSelected = selectedStatus.equals(tab.kode, ignoreCase = true)
                    Surface(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onSelectStatus(tab.kode) },
                        shape = CircleShape,
                        color = if (isSelected) NavyPrimary else SurfaceVariantLight,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) NavyPrimary else BorderLight
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = stringResource(tab.labelRes),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else TextSecondary
                            )
                            Surface(
                                shape = CircleShape,
                                color = if (isSelected) {
                                    Color.White.copy(alpha = 0.22f)
                                } else {
                                    SurfaceWhite
                                }
                            ) {
                                Text(
                                    text = tab.jumlah.toString(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else TextPrimary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            HorizontalDivider(thickness = 1.dp, color = BorderLight)
        }
    }
}
