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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.laporwarga.R
import com.example.laporwarga.modeldata.KategoriDto
import com.example.laporwarga.modeldata.LaporanRingkasDto
import com.example.laporwarga.repositori.UserSession
import com.example.laporwarga.ui.theme.BgGray
import com.example.laporwarga.ui.theme.BorderLight
import com.example.laporwarga.ui.theme.NavyPrimary
import com.example.laporwarga.ui.theme.SurfaceWhite
import com.example.laporwarga.ui.theme.TealAccent
import com.example.laporwarga.ui.theme.TealContainer
import com.example.laporwarga.ui.theme.TealText
import com.example.laporwarga.ui.theme.TextMuted
import com.example.laporwarga.ui.theme.TextPrimary
import com.example.laporwarga.ui.theme.TextSecondary
import com.example.laporwarga.util.DateFormatter
import com.example.laporwarga.view.components.EmptyStateView
import com.example.laporwarga.view.components.ErrorStateView
import com.example.laporwarga.view.components.LoadingStateView
import com.example.laporwarga.view.components.PeranPillBadge
import com.example.laporwarga.view.components.StatusLaporanBadge
import com.example.laporwarga.view.components.UpvoteChip
import com.example.laporwarga.viewmodel.BerandaViewModel
import com.example.laporwarga.viewmodel.PenyediaViewModel
import com.example.laporwarga.viewmodel.StatusUiBeranda

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanBerandaScreen(
    session: UserSession,
    onNavigateToDetail: (Int) -> Unit,
    refreshTrigger: Int = 0,
    modifier: Modifier = Modifier,
    viewModel: BerandaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarMsg = viewModel.snackbarMessage

    LaunchedEffect(refreshTrigger) {
        if (refreshTrigger > 0) {
            viewModel.refreshBeranda()
        }
    }

    LaunchedEffect(snackbarMsg) {
        if (!snackbarMsg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(snackbarMsg)
            viewModel.consumeSnackbarMessage()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BgGray,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            BerandaTopHeader(
                username = session.username,
                isPakDukuh = session.isPakDukuh,
                searchQuery = viewModel.searchQuery,
                selectedSort = viewModel.selectedSort,
                daftarKategori = viewModel.daftarKategori,
                selectedKategoriId = viewModel.selectedKategoriId,
                onSearchChange = viewModel::onSearchQueryChange,
                onToggleSort = viewModel::onToggleSort,
                onSelectKategori = viewModel::onSelectKategori
            )
        }
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = viewModel.isRefreshing,
            onRefresh = viewModel::refreshBeranda,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
        ) {
            BerandaBody(
                statusUi = viewModel.statusUiBeranda,
                isWarga = session.isWarga,
                isDefaultBerandaMode = viewModel.isDefaultBerandaMode,
                hasActiveFilterOrSearch = viewModel.hasActiveFilterOrSearch,
                votingInProgressIds = viewModel.votingInProgressIds,
                onCardClick = onNavigateToDetail,
                onToggleUpvote = viewModel::toggleUpvote,
                onRetry = { viewModel.loadLaporan() }
            )
        }
    }
}

@Composable
fun BerandaTopHeader(
    username: String,
    isPakDukuh: Boolean,
    searchQuery: String,
    selectedSort: String,
    daftarKategori: List<KategoriDto>,
    selectedKategoriId: Int?,
    onSearchChange: (String) -> Unit,
    onToggleSort: () -> Unit,
    onSelectKategori: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(SurfaceWhite)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = DateFormatter.sapaanWaktuSekarang(),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                Text(
                    text = "Halo, ${username.ifBlank { "Warga" }}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.size(10.dp))
            PeranPillBadge(isPakDukuh = isPakDukuh)
        }

        BerandaSearchAndSortRow(
            searchQuery = searchQuery,
            selectedSort = selectedSort,
            onSearchChange = onSearchChange,
            onToggleSort = onToggleSort
        )

        Spacer(modifier = Modifier.height(10.dp))

        BerandaKategoriFilterRow(
            daftarKategori = daftarKategori,
            selectedKategoriId = selectedKategoriId,
            onSelectKategori = onSelectKategori
        )

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(thickness = 1.dp, color = BorderLight)
    }
}

@Composable
fun BerandaSearchAndSortRow(
    searchQuery: String,
    selectedSort: String,
    onSearchChange: (String) -> Unit,
    onToggleSort: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isSortVoting = selectedSort == "voting"

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier
                .weight(1f)
                .height(44.dp),
            shape = RoundedCornerShape(14.dp),
            color = BgGray
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(20.dp)
                )
                BasicTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                    cursorBrush = SolidColor(NavyPrimary),
                    modifier = Modifier.weight(1f),
                    decorationBox = { innerTextField ->
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = stringResource(R.string.search_hint),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        innerTextField()
                    }
                )
                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { onSearchChange("") },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        Surface(
            modifier = Modifier
                .height(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable { onToggleSort() },
            shape = RoundedCornerShape(14.dp),
            color = if (isSortVoting) TealContainer else BgGray,
            border = if (isSortVoting) BorderStroke(1.dp, TealText.copy(alpha = 0.25f)) else null
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Sort,
                    contentDescription = null,
                    tint = if (isSortVoting) TealText else TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (isSortVoting) {
                        stringResource(R.string.sort_voting)
                    } else {
                        stringResource(R.string.sort_terbaru)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isSortVoting) TealText else TextSecondary
                )
            }
        }
    }
}

@Composable
fun BerandaKategoriFilterRow(
    daftarKategori: List<KategoriDto>,
    selectedKategoriId: Int?,
    onSelectKategori: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            KategoriChipItem(
                label = stringResource(R.string.kategori_semua),
                selected = selectedKategoriId == null,
                onClick = { onSelectKategori(null) }
            )
        }
        items(items = daftarKategori, key = { it.kategoriId }) { kategori ->
            KategoriChipItem(
                label = kategori.namaKategori,
                selected = selectedKategoriId == kategori.kategoriId,
                onClick = { onSelectKategori(kategori.kategoriId) }
            )
        }
    }
}

@Composable
private fun KategoriChipItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(CircleShape)
            .clickable { onClick() },
        shape = CircleShape,
        color = if (selected) NavyPrimary else BgGray,
        border = if (selected) null else BorderStroke(1.dp, BorderLight)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Color.White else TextSecondary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun LaporanPrioritasHeroCard(
    laporan: LaporanRingkasDto,
    isWarga: Boolean,
    isVotingLoading: Boolean,
    onCardClick: () -> Unit,
    onToggleUpvote: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(186.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable { onCardClick() },
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = laporan.fotoUrl,
                contentDescription = laporan.judul,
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
                                Color.Black.copy(alpha = 0.20f),
                                Color.Black.copy(alpha = 0.25f),
                                Color.Black.copy(alpha = 0.80f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = TealAccent,
                        shape = CircleShape,
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Text(
                            text = laporan.namaKategori.ifBlank { "Laporan" },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.size(8.dp))
                    StatusLaporanBadge(status = laporan.status)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = laporan.judul,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val namaPelapor = laporan.pelapor?.username ?: "Warga"
                        val waktu = DateFormatter.formatWaktuRingkas(laporan.dibuatPada)
                        Text(
                            text = "$namaPelapor · $waktu",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Normal,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.size(10.dp))
                    UpvoteChip(
                        jumlahVoting = laporan.jumlahVoting,
                        sudahVoting = laporan.sudahVoting,
                        isInteractive = isWarga,
                        isLoading = isVotingLoading,
                        onToggleClick = onToggleUpvote,
                        onDarkOverlay = true
                    )
                }
            }
        }
    }
}

@Composable
fun KartuLaporanHorizontal(
    laporan: LaporanRingkasDto,
    isWarga: Boolean,
    isVotingLoading: Boolean,
    onCardClick: () -> Unit,
    onToggleUpvote: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onCardClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, BorderLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = laporan.fotoUrl,
                contentDescription = laporan.judul,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(BgGray)
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = laporan.namaKategori.ifBlank { "Laporan" },
                        style = MaterialTheme.typography.labelSmall,
                        color = TealText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    StatusLaporanBadge(status = laporan.status)
                }

                Text(
                    text = laporan.judul,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(13.dp)
                        )
                        val waktu = DateFormatter.formatWaktuRingkas(laporan.dibuatPada)
                        Text(
                            text = "${laporan.patokanLokasi} · $waktu",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Normal,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.size(8.dp))
                    UpvoteChip(
                        jumlahVoting = laporan.jumlahVoting,
                        sudahVoting = laporan.sudahVoting,
                        isInteractive = isWarga,
                        isLoading = isVotingLoading,
                        onToggleClick = onToggleUpvote
                    )
                }
            }
        }
    }
}

@Composable
fun BerandaBody(
    statusUi: StatusUiBeranda,
    isWarga: Boolean,
    isDefaultBerandaMode: Boolean,
    hasActiveFilterOrSearch: Boolean,
    votingInProgressIds: Set<Int>,
    onCardClick: (Int) -> Unit,
    onToggleUpvote: (Int) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (statusUi) {
        is StatusUiBeranda.Loading -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                LoadingStateView(message = "Memuat daftar laporan dusun...")
            }
        }

        is StatusUiBeranda.Error -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                ErrorStateView(
                    message = statusUi.message,
                    onRetry = onRetry
                )
            }
        }

        is StatusUiBeranda.Success -> {
            val daftar = statusUi.daftarLaporan
            if (daftar.isEmpty()) {
                Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    EmptyStateView(
                        title = if (hasActiveFilterOrSearch) {
                            stringResource(R.string.empty_pencarian)
                        } else {
                            stringResource(R.string.empty_beranda)
                        },
                        subtitle = if (hasActiveFilterOrSearch) {
                            "Coba ubah kata kunci pencarian atau pilih kategori lain."
                        } else {
                            "Laporan baru dari warga dusun akan tampil di sini."
                        },
                        icon = Icons.Rounded.Search
                    )
                }
                return
            }

            // Aturan Design Brief V6: Hero Card hanya tampil pada kondisi default Beranda
            val heroLaporan = if (isDefaultBerandaMode) {
                daftar.maxByOrNull { it.jumlahVoting }
            } else {
                null
            }
            val listLaporan = if (heroLaporan != null) {
                daftar.filter { it.laporanId != heroLaporan.laporanId }
            } else {
                daftar
            }

            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (heroLaporan != null) {
                    item(key = "header_prioritas") {
                        Text(
                            text = stringResource(R.string.section_laporan_prioritas),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                    item(key = "hero_${heroLaporan.laporanId}") {
                        LaporanPrioritasHeroCard(
                            laporan = heroLaporan,
                            isWarga = isWarga,
                            isVotingLoading = heroLaporan.laporanId in votingInProgressIds,
                            onCardClick = { onCardClick(heroLaporan.laporanId) },
                            onToggleUpvote = { onToggleUpvote(heroLaporan.laporanId) }
                        )
                    }
                }

                if (listLaporan.isNotEmpty()) {
                    item(key = "header_daftar") {
                        Text(
                            text = if (isDefaultBerandaMode) {
                                stringResource(R.string.section_laporan_terbaru)
                            } else {
                                "Hasil Laporan (${listLaporan.size})"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            modifier = Modifier.padding(top = if (heroLaporan != null) 4.dp else 0.dp)
                        )
                    }

                    items(items = listLaporan, key = { it.laporanId }) { laporan ->
                        KartuLaporanHorizontal(
                            laporan = laporan,
                            isWarga = isWarga,
                            isVotingLoading = laporan.laporanId in votingInProgressIds,
                            onCardClick = { onCardClick(laporan.laporanId) },
                            onToggleUpvote = { onToggleUpvote(laporan.laporanId) }
                        )
                    }
                }
            }
        }
    }
}
