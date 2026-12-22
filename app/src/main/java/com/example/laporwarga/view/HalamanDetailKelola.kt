package com.example.laporwarga.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.laporwarga.R
import com.example.laporwarga.modeldata.LaporanRingkasDto
import com.example.laporwarga.modeldata.PelaporDto
import com.example.laporwarga.modeldata.TindakLanjutDto
import com.example.laporwarga.ui.theme.BgGray
import com.example.laporwarga.ui.theme.BorderLight
import com.example.laporwarga.ui.theme.ErrorBg
import com.example.laporwarga.ui.theme.ErrorBorder
import com.example.laporwarga.ui.theme.ErrorRed
import com.example.laporwarga.ui.theme.ErrorText
import com.example.laporwarga.ui.theme.InputBorder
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
import com.example.laporwarga.ui.theme.TealAccent
import com.example.laporwarga.ui.theme.TealSoftBg
import com.example.laporwarga.ui.theme.TealText
import com.example.laporwarga.ui.theme.TextEditorial
import com.example.laporwarga.ui.theme.TextMuted
import com.example.laporwarga.ui.theme.TextPrimary
import com.example.laporwarga.ui.theme.TextSecondary
import com.example.laporwarga.util.DateFormatter
import com.example.laporwarga.view.components.BannerTindakLanjutCard
import com.example.laporwarga.view.components.DialogKonfirmasiAksi
import com.example.laporwarga.view.components.ErrorStateView
import com.example.laporwarga.view.components.LoadingStateView
import com.example.laporwarga.view.components.StatusLaporanBadge
import com.example.laporwarga.viewmodel.DetailKelolaViewModel
import com.example.laporwarga.viewmodel.PenyediaViewModel
import com.example.laporwarga.viewmodel.StatusUiDetailKelola

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanDetailKelolaScreen(
    onNavigateBack: () -> Unit,
    onDataBerubah: () -> Unit,
    onLaporanDihapus: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailKelolaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val statusUi = viewModel.statusUi
    var showHapusBannerDialog by remember { mutableStateOf(false) }
    var showHapusSpamDialog by remember { mutableStateOf(false) }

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
            Column {
                TopAppBar(
                    navigationIcon = {
                        IconButton(
                            onClick = onNavigateBack,
                            modifier = Modifier
                                .padding(start = 8.dp)
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(SurfaceVariantLight)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.btn_kembali),
                                tint = TextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    },
                    title = {
                        Text(
                            text = stringResource(R.string.kelola_detail_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            modifier = Modifier.padding(start = 6.dp)
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = SurfaceWhite
                    )
                )
                HorizontalDivider(thickness = 1.dp, color = BorderLight)
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
        ) {
            when (statusUi) {
                is StatusUiDetailKelola.Loading -> {
                    LoadingStateView(
                        message = "Memuat detail kelola laporan...",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                is StatusUiDetailKelola.Error -> {
                    ErrorStateView(
                        message = statusUi.message,
                        onRetry = { viewModel.loadDetailKelola() },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                is StatusUiDetailKelola.Success -> {
                    DetailKelolaBody(
                        laporan = statusUi.laporan,
                        selectedStatus = viewModel.selectedStatus,
                        isSavingStatus = viewModel.isSavingStatus,
                        catatanInput = viewModel.catatanInput,
                        catatanError = viewModel.catatanError,
                        isEditingBanner = viewModel.isEditingBanner,
                        isSavingBanner = viewModel.isSavingBanner,
                        isDeletingLaporan = viewModel.isDeletingLaporan,
                        onSelectStatus = viewModel::onStatusSelect,
                        onSimpanStatus = { viewModel.simpanStatus(onStatusUpdated = onDataBerubah) },
                        onCatatanChange = viewModel::onCatatanChange,
                        onSimpanBanner = { viewModel.simpanBanner(onBannerUpdated = onDataBerubah) },
                        onMulaiEditBanner = viewModel::mulaiEditBanner,
                        onBatalEditBanner = viewModel::batalEditBanner,
                        onHapusBannerClick = { showHapusBannerDialog = true },
                        onHapusSpamClick = { showHapusSpamDialog = true }
                    )
                }
            }
        }
    }

    if (showHapusBannerDialog) {
        DialogKonfirmasiAksi(
            title = stringResource(R.string.dialog_hapus_banner_title),
            message = stringResource(R.string.dialog_hapus_banner_msg),
            confirmText = stringResource(R.string.dialog_ya_hapus),
            isProcessing = viewModel.isDeletingBanner,
            onConfirm = {
                viewModel.hapusBanner {
                    showHapusBannerDialog = false
                    onDataBerubah()
                }
            },
            onDismiss = { showHapusBannerDialog = false }
        )
    }

    if (showHapusSpamDialog) {
        DialogKonfirmasiAksi(
            title = stringResource(R.string.dialog_hapus_laporan_title),
            message = stringResource(R.string.dialog_hapus_laporan_msg),
            confirmText = stringResource(R.string.dialog_ya_hapus),
            isProcessing = viewModel.isDeletingLaporan,
            onConfirm = {
                viewModel.hapusLaporanSpam(
                    onSuccess = onLaporanDihapus,
                    onDismissDialog = { showHapusSpamDialog = false }
                )
            },
            onDismiss = { showHapusSpamDialog = false }
        )
    }
}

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

@Composable
fun BagianKelolaBannerTindakLanjut(
    tindakLanjut: TindakLanjutDto?,
    catatanInput: String,
    catatanError: String?,
    isEditing: Boolean,
    isSaving: Boolean,
    onCatatanChange: (String) -> Unit,
    onSimpanBanner: () -> Unit,
    onMulaiEdit: () -> Unit,
    onBatalEdit: () -> Unit,
    onHapusBannerClick: () -> Unit,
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
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.section_kelola_banner),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "Maksimal 1 pengumuman resmi yang tampil di bagian atas detail laporan warga.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }

            if (tindakLanjut != null && !isEditing) {
                // State 08b: Banner aktif sudah terbit
                BannerTindakLanjutCard(tindakLanjut = tindakLanjut)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onMulaiEdit() },
                        shape = RoundedCornerShape(10.dp),
                        color = NavyContainer,
                        border = BorderStroke(1.dp, NavyBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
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
                                text = stringResource(R.string.btn_edit_pengumuman),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onHapusBannerClick() },
                        shape = RoundedCornerShape(10.dp),
                        color = ErrorBg,
                        border = BorderStroke(1.dp, ErrorBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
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
                // State 08: Form buat pengumuman baru atau mode edit pengumuman aktif
                OutlinedTextField(
                    value = catatanInput,
                    onValueChange = onCatatanChange,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.hint_catatan_tindak_lanjut),
                            color = TextMuted
                        )
                    },
                    isError = catatanError != null,
                    supportingText = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = catatanError.orEmpty(),
                                color = ErrorRed,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${catatanInput.length} / 300",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    },
                    minLines = 3,
                    maxLines = 5,
                    enabled = !isSaving,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences
                    ),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TealAccent,
                        unfocusedBorderColor = InputBorder,
                        focusedContainerColor = SurfaceWhite,
                        unfocusedContainerColor = SurfaceWhite
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (isEditing) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onBatalEdit,
                            enabled = !isSaving,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BorderLight),
                            modifier = Modifier.height(46.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.dialog_batal),
                                color = TextSecondary
                            )
                        }

                        Button(
                            onClick = onSimpanBanner,
                            enabled = !isSaving,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TealAccent,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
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
                                    text = stringResource(R.string.btn_simpan_perubahan),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                } else {
                    Button(
                        onClick = onSimpanBanner,
                        enabled = !isSaving,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TealAccent,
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
                                text = stringResource(R.string.btn_terbitkan_pengumuman),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BagianModerasiSpam(
    enabled: Boolean,
    onHapusSpamClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled) { onHapusSpamClick() },
        shape = RoundedCornerShape(14.dp),
        color = ErrorBg,
        border = BorderStroke(1.dp, ErrorBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.DeleteForever,
                contentDescription = null,
                tint = ErrorText,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = stringResource(R.string.btn_hapus_spam),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = ErrorText
            )
        }
    }
}

@Composable
fun DetailKelolaBody(
    laporan: LaporanRingkasDto,
    selectedStatus: String,
    isSavingStatus: Boolean,
    catatanInput: String,
    catatanError: String?,
    isEditingBanner: Boolean,
    isSavingBanner: Boolean,
    isDeletingLaporan: Boolean,
    onSelectStatus: (String) -> Unit,
    onSimpanStatus: () -> Unit,
    onCatatanChange: (String) -> Unit,
    onSimpanBanner: () -> Unit,
    onMulaiEditBanner: () -> Unit,
    onBatalEditBanner: () -> Unit,
    onHapusBannerClick: () -> Unit,
    onHapusSpamClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        KartuRingkasanLaporanKelola(laporan = laporan)

        KartuIdentitasPelaporPrivat(pelapor = laporan.pelapor)

        BagianPerbaruiStatus(
            currentStatus = laporan.status,
            selectedStatus = selectedStatus,
            isSaving = isSavingStatus,
            onSelectStatus = onSelectStatus,
            onSimpanStatus = onSimpanStatus
        )

        BagianKelolaBannerTindakLanjut(
            tindakLanjut = laporan.tindakLanjut,
            catatanInput = catatanInput,
            catatanError = catatanError,
            isEditing = isEditingBanner,
            isSaving = isSavingBanner,
            onCatatanChange = onCatatanChange,
            onSimpanBanner = onSimpanBanner,
            onMulaiEdit = onMulaiEditBanner,
            onBatalEdit = onBatalEditBanner,
            onHapusBannerClick = onHapusBannerClick
        )

        BagianModerasiSpam(
            enabled = !isDeletingLaporan,
            onHapusSpamClick = onHapusSpamClick
        )

        Spacer(modifier = Modifier.height(12.dp))
    }
}
