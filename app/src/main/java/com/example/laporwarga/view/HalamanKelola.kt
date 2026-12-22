package com.example.laporwarga.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.laporwarga.R
import com.example.laporwarga.modeldata.LaporanRingkasDto
import com.example.laporwarga.modeldata.RingkasanStatusDto
import com.example.laporwarga.ui.theme.BgGray
import com.example.laporwarga.ui.theme.BorderLight
import com.example.laporwarga.ui.theme.NavyBorder
import com.example.laporwarga.ui.theme.NavyContainer
import com.example.laporwarga.ui.theme.NavyPrimary
import com.example.laporwarga.ui.theme.SurfaceVariantLight
import com.example.laporwarga.ui.theme.SurfaceWhite
import com.example.laporwarga.ui.theme.TealSoftBg
import com.example.laporwarga.ui.theme.TealText
import com.example.laporwarga.ui.theme.TextMuted
import com.example.laporwarga.ui.theme.TextPrimary
import com.example.laporwarga.ui.theme.TextSecondary
import com.example.laporwarga.util.DateFormatter
import com.example.laporwarga.view.components.EmptyStateView
import com.example.laporwarga.view.components.ErrorStateView
import com.example.laporwarga.view.components.LoadingStateView
import com.example.laporwarga.view.components.PeranPillBadge
import com.example.laporwarga.viewmodel.KelolaViewModel
import com.example.laporwarga.viewmodel.PenyediaViewModel
import com.example.laporwarga.viewmodel.StatusUiKelola

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanKelolaScreen(
    onNavigateToDetailKelola: (Int) -> Unit,
    initialBannerMessage: String? = null,
    refreshTrigger: Int = 0,
    onBannerMessageConsumed: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: KelolaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(refreshTrigger) {
        if (refreshTrigger > 0) {
            viewModel.loadAntreanKelola(fromRefresh = true)
        }
    }

    LaunchedEffect(initialBannerMessage) {
        if (!initialBannerMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(initialBannerMessage)
            onBannerMessageConsumed()
        }
    }

    LaunchedEffect(viewModel.snackbarMessage) {
        val msg = viewModel.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbarMessage()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BgGray,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            KelolaHeaderTabStatus(
                selectedStatus = viewModel.selectedStatus,
                ringkasan = viewModel.ringkasan,
                onSelectStatus = viewModel::pilihStatus
            )
        }
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = viewModel.isRefreshing,
            onRefresh = { viewModel.loadAntreanKelola(fromRefresh = true) },
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
        ) {
            KelolaAntreanBody(
                statusUi = viewModel.statusUi,
                onRetry = { viewModel.loadAntreanKelola(showLoading = true) },
                onTinjauClick = onNavigateToDetailKelola
            )
        }
    }
}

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

@Composable
fun KartuAntreanKelola(
    laporan: LaporanRingkasDto,
    onTinjauClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val namaPelapor = laporan.pelapor?.username?.ifBlank { "Warga" } ?: "Warga"
    val wilayahPelapor = laporan.pelapor?.alamat?.ifBlank { laporan.patokanLokasi } ?: laporan.patokanLokasi

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onTinjauClick() },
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
                        .size(84.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceVariantLight)
                ) {
                    AsyncImage(
                        model = laporan.fotoUrl,
                        contentDescription = laporan.judul,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(84.dp)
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

                        // Indikator dukungan read-only sebagai skala prioritas Pak Dukuh
                        Surface(
                            color = TealSoftBg,
                            shape = CircleShape
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ThumbUp,
                                    contentDescription = null,
                                    tint = TealText,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = "${laporan.jumlahVoting} dukungan",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    fontWeight = FontWeight.SemiBold,
                                    color = TealText
                                )
                            }
                        }
                    }

                    Text(
                        text = laporan.judul,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PersonOutline,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "$namaPelapor · $wilayahPelapor",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            HorizontalDivider(thickness = 1.dp, color = BorderLight)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = DateFormatter.formatWaktuRingkas(laporan.dibuatPada),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Normal,
                        color = TextMuted
                    )
                    if (laporan.tindakLanjut != null) {
                        Surface(
                            color = NavyContainer,
                            shape = CircleShape
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = NavyPrimary,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = "Ada Pengumuman",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                            }
                        }
                    }
                }

                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onTinjauClick() },
                    shape = RoundedCornerShape(10.dp),
                    color = NavyContainer,
                    border = BorderStroke(1.dp, NavyBorder)
                ) {
                    Text(
                        text = stringResource(R.string.btn_tinjau),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun KelolaAntreanBody(
    statusUi: StatusUiKelola,
    onRetry: () -> Unit,
    onTinjauClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (statusUi) {
            is StatusUiKelola.Loading -> {
                LoadingStateView(
                    message = "Memuat antrean laporan...",
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            is StatusUiKelola.Error -> {
                ErrorStateView(
                    message = statusUi.message,
                    onRetry = onRetry,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            is StatusUiKelola.Success -> {
                if (statusUi.daftarLaporan.isEmpty()) {
                    EmptyStateView(
                        title = stringResource(R.string.empty_antrean_kelola),
                        subtitle = "Pilih tab status lain di atas atau tarik ke bawah untuk menyegarkan antrean.",
                        icon = Icons.AutoMirrored.Rounded.FactCheck,
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = statusUi.daftarLaporan,
                            key = { it.laporanId }
                        ) { laporan ->
                            KartuAntreanKelola(
                                laporan = laporan,
                                onTinjauClick = { onTinjauClick(laporan.laporanId) }
                            )
                        }
                    }
                }
            }
        }
    }
}
