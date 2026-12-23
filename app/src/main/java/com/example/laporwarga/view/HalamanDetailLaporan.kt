package com.example.laporwarga.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.laporwarga.R
import com.example.laporwarga.modeldata.LaporanDetailDto
import com.example.laporwarga.repositori.UserSession
import com.example.laporwarga.ui.theme.BgGray
import com.example.laporwarga.ui.theme.BorderLight
import com.example.laporwarga.ui.theme.ErrorRed
import com.example.laporwarga.ui.theme.InputBorder
import com.example.laporwarga.ui.theme.NavyBadgeBg
import com.example.laporwarga.ui.theme.NavyContainer
import com.example.laporwarga.ui.theme.NavyPrimary
import com.example.laporwarga.ui.theme.SurfaceWhite
import com.example.laporwarga.ui.theme.TealAccent
import com.example.laporwarga.ui.theme.TextEditorial
import com.example.laporwarga.ui.theme.TextMuted
import com.example.laporwarga.ui.theme.TextPrimary
import com.example.laporwarga.util.DateFormatter
import com.example.laporwarga.view.components.BannerTindakLanjutCard
import com.example.laporwarga.view.components.ChatBubbleKomentar
import com.example.laporwarga.view.components.EmptyStateView
import com.example.laporwarga.view.components.ErrorStateView
import com.example.laporwarga.view.components.LoadingStateView
import com.example.laporwarga.view.components.StatusLaporanBadge
import com.example.laporwarga.view.components.UpvoteChip
import com.example.laporwarga.viewmodel.DetailLaporanViewModel
import com.example.laporwarga.viewmodel.PenyediaViewModel
import com.example.laporwarga.viewmodel.StatusUiDetailLaporan

@Composable
fun HalamanDetailLaporanScreen(
    session: UserSession,
    onNavigateBack: () -> Unit,
    onVotingBerubah: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: DetailLaporanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()
    val statusUi = viewModel.statusUi
    val snackbarMsg = viewModel.snackbarMessage

    LaunchedEffect(snackbarMsg) {
        if (!snackbarMsg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(snackbarMsg)
            viewModel.consumeSnackbarMessage()
        }
    }

    val komentarCount = (statusUi as? StatusUiDetailLaporan.Success)?.detail?.komentar?.size ?: 0
    LaunchedEffect(komentarCount) {
        if (komentarCount > 0 && listState.layoutInfo.totalItemsCount > 0) {
            listState.animateScrollToItem(listState.layoutInfo.totalItemsCount - 1)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BgGray,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (statusUi is StatusUiDetailLaporan.Success) {
                StickyInputKomentarBar(
                    komentarInput = viewModel.komentarInput,
                    komentarError = viewModel.komentarError,
                    canSend = viewModel.canSendKomentar,
                    isSending = viewModel.isSendingKomentar,
                    onInputChange = viewModel::onKomentarInputChange,
                    onSendClick = viewModel::kirimKomentar
                )
            }
        }
    ) { innerPadding ->
        when (statusUi) {
            is StatusUiDetailLaporan.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    LoadingStateView(message = "Memuat detail laporan...")
                }
            }

            is StatusUiDetailLaporan.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(innerPadding)
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.btn_kembali),
                            tint = TextPrimary
                        )
                    }
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        ErrorStateView(
                            message = statusUi.message,
                            onRetry = viewModel::loadDetailLaporan
                        )
                    }
                }
            }

            is StatusUiDetailLaporan.Success -> {
                val detail = statusUi.detail
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = innerPadding.calculateBottomPadding()),
                    contentPadding = PaddingValues(bottom = 20.dp)
                ) {
                    item(key = "hero_and_sheet") {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            DetailHeroFotoHeader(
                                detail = detail,
                                onNavigateBack = onNavigateBack
                            )
                            DetailInfoPelaporDanDeskripsi(
                                detail = detail,
                                isWarga = session.isWarga,
                                isVotingLoading = viewModel.isVotingLoading,
                                onToggleUpvote = { viewModel.toggleUpvote(onSuccess = onVotingBerubah) },
                                modifier = Modifier.offset(y = (-20).dp)
                            )
                        }
                    }

                    item(key = "header_diskusi") {
                        DetailZonaDiskusiHeader(
                            jumlahKomentar = detail.komentar.size,
                            modifier = Modifier.offset(y = (-16).dp)
                        )
                    }

                    if (detail.komentar.isEmpty()) {
                        item(key = "empty_diskusi") {
                            EmptyStateView(
                                title = stringResource(R.string.empty_diskusi),
                                subtitle = "Jadilah yang pertama berdiskusi atau memberi informasi lapangan.",
                                icon = Icons.AutoMirrored.Rounded.Chat,
                                modifier = Modifier.offset(y = (-12).dp)
                            )
                        }
                    } else {
                        items(
                            items = detail.komentar,
                            key = { it.komentarId }
                        ) { komentar ->
                            ChatBubbleKomentar(
                                komentar = komentar,
                                currentUserId = session.userId,
                                modifier = Modifier
                                    .offset(y = (-12).dp)
                                    .padding(horizontal = 16.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DetailHeroFotoHeader(
    detail: LaporanDetailDto,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(268.dp)
    ) {
        AsyncImage(
            model = detail.fotoUrl,
            contentDescription = detail.judul,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .background(NavyPrimary.copy(alpha = 0.25f))
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.45f),
                            Color.Black.copy(alpha = 0.15f),
                            Color.Black.copy(alpha = 0.82f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 34.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.42f)
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.btn_kembali),
                            tint = Color.White
                        )
                    }
                }

                StatusLaporanBadge(status = detail.status)
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    color = TealAccent,
                    shape = CircleShape
                ) {
                    Text(
                        text = detail.namaKategori.ifBlank { "Laporan" },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = detail.judul,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${detail.patokanLokasi} · ${DateFormatter.formatTanggalLengkap(detail.dibuatPada)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Normal,
                        color = Color.White.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun DetailInfoPelaporDanDeskripsi(
    detail: LaporanDetailDto,
    isWarga: Boolean,
    isVotingLoading: Boolean,
    onToggleUpvote: () -> Unit,
    modifier: Modifier = Modifier
) {
    val namaPelapor = detail.pelapor?.username?.ifBlank { "Warga" } ?: "Warga"

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SurfaceWhite,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Baris Pelapor & Upvote (hanya username demi privasi)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(NavyContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = getInisialNama(namaPelapor),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary
                        )
                    }
                    Column {
                        Text(
                            text = "Dilaporkan oleh",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            fontWeight = FontWeight.Normal,
                            color = TextMuted
                        )
                        Text(
                            text = namaPelapor,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.size(10.dp))

                UpvoteChip(
                    jumlahVoting = detail.jumlahVoting,
                    sudahVoting = detail.sudahVoting,
                    isInteractive = isWarga,
                    isLoading = isVotingLoading,
                    onToggleClick = onToggleUpvote,
                    showLabelDukungan = true
                )
            }

            // Level 1: Kartu Pengumuman Resmi Dua-Nada (hanya tampil jika tersedia)
            val tindakLanjut = detail.tindakLanjut
            if (tindakLanjut != null) {
                BannerTindakLanjutCard(tindakLanjut = tindakLanjut)
            }

            // Level 2: Area Baca Editorial (DESKRIPSI MASALAH)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(13.dp)
                            .clip(CircleShape)
                            .background(TealAccent)
                    )
                    Text(
                        text = stringResource(R.string.label_deskripsi_masalah),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            letterSpacing = 0.6.sp
                        ),
                        fontWeight = FontWeight.Bold,
                        color = TextMuted
                    )
                }

                Text(
                    text = detail.deskripsi,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        lineHeight = 20.sp
                    ),
                    color = TextEditorial
                )
            }
        }
    }
    HorizontalDivider(thickness = 1.dp, color = BorderLight)
}

@Composable
fun DetailZonaDiskusiHeader(
    jumlahKomentar: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.section_diskusi_warga),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Surface(
                color = NavyBadgeBg,
                shape = CircleShape
            ) {
                Text(
                    text = jumlahKomentar.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        Text(
            text = stringResource(R.string.diskusi_caption),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            fontWeight = FontWeight.Normal,
            color = TextMuted
        )
    }
}

@Composable
fun StickyInputKomentarBar(
    komentarInput: String,
    komentarError: String?,
    canSend: Boolean,
    isSending: Boolean,
    onInputChange: (String) -> Unit,
    onSendClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SurfaceWhite,
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
        ) {
            HorizontalDivider(thickness = 1.dp, color = BorderLight)

            if (!komentarError.isNullOrBlank()) {
                Text(
                    text = komentarError,
                    style = MaterialTheme.typography.labelSmall,
                    color = ErrorRed,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(22.dp),
                    color = BgGray,
                    border = BorderStroke(
                        1.dp,
                        if (komentarError != null) ErrorRed else InputBorder
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 11.dp)
                    ) {
                        BasicTextField(
                            value = komentarInput,
                            onValueChange = onInputChange,
                            enabled = !isSending,
                            maxLines = 3,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                            cursorBrush = SolidColor(TealAccent),
                            modifier = Modifier.fillMaxWidth(),
                            decorationBox = { innerTextField ->
                                if (komentarInput.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.hint_komentar),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextMuted
                                    )
                                }
                                innerTextField()
                            }
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = if (canSend) TealAccent else BorderLight
                ) {
                    IconButton(
                        onClick = onSendClick,
                        enabled = canSend,
                        modifier = Modifier.size(44.dp)
                    ) {
                        if (isSending) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = stringResource(R.string.btn_kirim),
                                tint = if (canSend) Color.White else TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
