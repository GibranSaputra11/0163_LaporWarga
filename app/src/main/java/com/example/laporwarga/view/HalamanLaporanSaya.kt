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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.laporwarga.ui.theme.ErrorBg
import com.example.laporwarga.ui.theme.ErrorBorder
import com.example.laporwarga.ui.theme.ErrorText
import com.example.laporwarga.ui.theme.NavyBorder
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
import com.example.laporwarga.ui.theme.SurfaceVariantLight
import com.example.laporwarga.ui.theme.SurfaceWhite
import com.example.laporwarga.ui.theme.TextMuted
import com.example.laporwarga.ui.theme.TextPrimary
import com.example.laporwarga.ui.theme.TextSecondary
import com.example.laporwarga.util.DateFormatter
import com.example.laporwarga.view.components.DialogKonfirmasiAksi
import com.example.laporwarga.view.components.EmptyStateView
import com.example.laporwarga.view.components.ErrorStateView
import com.example.laporwarga.view.components.LoadingStateView
import com.example.laporwarga.view.components.StatusLaporanBadge
import com.example.laporwarga.viewmodel.LaporanSayaViewModel
import com.example.laporwarga.viewmodel.PenyediaViewModel
import com.example.laporwarga.viewmodel.StatusUiLaporanSaya

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanLaporanSayaScreen(
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToEdit: (Int) -> Unit,
    onLaporanTerhapus: () -> Unit = {},
    initialBannerMessage: String? = null,
    refreshTrigger: Int = 0,
    onBannerMessageConsumed: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: LaporanSayaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val statusUi = viewModel.statusUi
    val ringkasan = (statusUi as? StatusUiLaporanSaya.Success)?.ringkasan ?: RingkasanStatusDto()
    var laporanUntukDihapus by remember { mutableStateOf<LaporanRingkasDto?>(null) }

    LaunchedEffect(refreshTrigger) {
        if (refreshTrigger > 0) {
            viewModel.loadLaporanSaya(fromRefresh = true)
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
            LaporanSayaHeaderRingkasan(ringkasan = ringkasan)
        }
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = viewModel.isRefreshing,
            onRefresh = { viewModel.loadLaporanSaya(fromRefresh = true) },
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
        ) {
            LaporanSayaBody(
                statusUi = statusUi,
                onRetry = { viewModel.loadLaporanSaya() },
                onCardClick = onNavigateToDetail,
                onEditClick = onNavigateToEdit,
                onHapusClick = { laporan -> laporanUntukDihapus = laporan }
            )
        }
    }

    laporanUntukDihapus?.let { target ->
        DialogKonfirmasiAksi(
            title = stringResource(R.string.dialog_hapus_laporan_title),
            message = stringResource(R.string.dialog_hapus_laporan_msg),
            confirmText = stringResource(R.string.dialog_ya_hapus),
            isProcessing = viewModel.isDeleting,
            onConfirm = {
                viewModel.hapusLaporan(
                    laporanId = target.laporanId,
                    onSuccess = onLaporanTerhapus,
                    onDone = { laporanUntukDihapus = null }
                )
            },
            onDismiss = { laporanUntukDihapus = null }
        )
    }
}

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

@Composable
fun KartuLaporanPribadi(
    laporan: LaporanRingkasDto,
    onCardClick: () -> Unit,
    onEditClick: () -> Unit,
    onHapusClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bisaDiubah = laporan.status.equals("MENUNGGU", ignoreCase = true)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onCardClick() },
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
                        modifier = Modifier.fillMaxWidth().height(84.dp)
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
                            modifier = Modifier.weight(1f).padding(end = 6.dp)
                        )
                        StatusLaporanBadge(status = laporan.status)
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
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${laporan.patokanLokasi} · ${DateFormatter.formatWaktuRingkas(laporan.dibuatPada)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            HorizontalDivider(thickness = 1.dp, color = BorderLight)

            if (bisaDiubah) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onEditClick() },
                        shape = RoundedCornerShape(10.dp),
                        color = NavyContainer,
                        border = BorderStroke(1.dp, NavyBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null,
                                tint = NavyPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = stringResource(R.string.btn_edit_laporan),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onHapusClick() },
                        shape = RoundedCornerShape(10.dp),
                        color = ErrorBg,
                        border = BorderStroke(1.dp, ErrorBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = ErrorText,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.size(5.dp))
                            Text(
                                text = stringResource(R.string.btn_hapus),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = ErrorText
                            )
                        }
                    }
                }
            } else {
                val pesanKunci = when (laporan.status.uppercase()) {
                    "DIPROSES" -> stringResource(R.string.status_terkunci_diproses)
                    "SELESAI" -> stringResource(R.string.status_terkunci_selesai)
                    else -> stringResource(R.string.status_terkunci_ditolak)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(SurfaceVariantLight)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = pesanKunci,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Normal,
                        color = TextMuted
                    )
                }
            }
        }
    }
}

@Composable
fun LaporanSayaBody(
    statusUi: StatusUiLaporanSaya,
    onRetry: () -> Unit,
    onCardClick: (Int) -> Unit,
    onEditClick: (Int) -> Unit,
    onHapusClick: (LaporanRingkasDto) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (statusUi) {
            is StatusUiLaporanSaya.Loading -> {
                LoadingStateView(
                    message = "Memuat daftar laporan Anda...",
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            is StatusUiLaporanSaya.Error -> {
                ErrorStateView(
                    message = statusUi.message,
                    onRetry = onRetry,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            is StatusUiLaporanSaya.Success -> {
                if (statusUi.daftarLaporan.isEmpty()) {
                    EmptyStateView(
                        title = stringResource(R.string.empty_laporan_saya),
                        subtitle = "Gunakan menu Tambah di bawah untuk melaporkan masalah lingkungan sekitar dusun.",
                        icon = Icons.AutoMirrored.Rounded.Assignment,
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
                            KartuLaporanPribadi(
                                laporan = laporan,
                                onCardClick = { onCardClick(laporan.laporanId) },
                                onEditClick = { onEditClick(laporan.laporanId) },
                                onHapusClick = { onHapusClick(laporan) }
                            )
                        }
                    }
                }
            }
        }
    }
}
