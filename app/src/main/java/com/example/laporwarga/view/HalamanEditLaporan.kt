package com.example.laporwarga.view

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.laporwarga.R
import com.example.laporwarga.ui.theme.BgGray
import com.example.laporwarga.ui.theme.BorderLight
import com.example.laporwarga.ui.theme.SurfaceVariantLight
import com.example.laporwarga.ui.theme.SurfaceWhite
import com.example.laporwarga.ui.theme.TextPrimary
import com.example.laporwarga.view.components.ErrorStateView
import com.example.laporwarga.view.components.LoadingStateView
import com.example.laporwarga.viewmodel.EditLaporanViewModel
import com.example.laporwarga.viewmodel.PenyediaViewModel
import com.example.laporwarga.viewmodel.StatusLoadEditLaporan
import com.example.laporwarga.viewmodel.StatusSubmitLaporan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanEditLaporanScreen(
    onNavigateBack: () -> Unit,
    onEditSuccess: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditLaporanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val statusLoad = viewModel.statusLoad
    val statusSubmit = viewModel.statusSubmit

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.onFotoSelected(context, uri)
        }
    }

    LaunchedEffect(statusSubmit) {
        when (statusSubmit) {
            is StatusSubmitLaporan.Success -> {
                val msg = statusSubmit.message
                viewModel.resetStatus()
                onEditSuccess(msg)
            }
            is StatusSubmitLaporan.Error -> {
                snackbarHostState.showSnackbar(statusSubmit.message)
                viewModel.resetStatus()
            }
            else -> Unit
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
                            text = stringResource(R.string.edit_laporan_title),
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
            when (statusLoad) {
                is StatusLoadEditLaporan.Loading -> {
                    LoadingStateView(
                        message = "Memuat data laporan...",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                is StatusLoadEditLaporan.Error -> {
                    ErrorStateView(
                        message = statusLoad.message,
                        onRetry = { viewModel.loadInitialData() },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                is StatusLoadEditLaporan.Ready -> {
                    FormLaporanBody(
                        formState = viewModel.formState,
                        daftarKategori = viewModel.daftarKategori,
                        isSubmitting = statusSubmit is StatusSubmitLaporan.Loading,
                        submitButtonLabel = stringResource(R.string.btn_simpan_perubahan),
                        onPickFotoClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onJudulChange = viewModel::onJudulChange,
                        onKategoriSelect = viewModel::onKategoriSelect,
                        onPatokanLokasiChange = viewModel::onPatokanLokasiChange,
                        onDeskripsiChange = viewModel::onDeskripsiChange,
                        onSubmitClick = { viewModel.simpanPerubahan(context) },
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .imePadding()
                    )
                }
            }
        }
    }
}
