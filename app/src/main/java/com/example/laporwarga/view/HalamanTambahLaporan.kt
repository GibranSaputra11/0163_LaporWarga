package com.example.laporwarga.view

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.laporwarga.R
import com.example.laporwarga.modeldata.FormLaporanState
import com.example.laporwarga.modeldata.KategoriDto
import com.example.laporwarga.ui.theme.BgGray
import com.example.laporwarga.ui.theme.BorderLight
import com.example.laporwarga.ui.theme.ErrorRed
import com.example.laporwarga.ui.theme.InputBorder
import com.example.laporwarga.ui.theme.NavyContainer
import com.example.laporwarga.ui.theme.NavyPrimary
import com.example.laporwarga.ui.theme.SurfaceWhite
import com.example.laporwarga.ui.theme.TealAccent
import com.example.laporwarga.ui.theme.TealContainer
import com.example.laporwarga.ui.theme.TealSoftBg
import com.example.laporwarga.ui.theme.TealText
import com.example.laporwarga.ui.theme.TextMuted
import com.example.laporwarga.ui.theme.TextPrimary
import com.example.laporwarga.ui.theme.TextSecondary
import com.example.laporwarga.viewmodel.PenyediaViewModel
import com.example.laporwarga.viewmodel.StatusSubmitLaporan
import com.example.laporwarga.viewmodel.TambahLaporanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanTambahLaporanScreen(
    onLaporanBerhasilDikirim: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TambahLaporanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val statusSubmit = viewModel.statusSubmit

    // Android Photo Picker resmi tanpa akses kamera langsung
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.onFotoSelected(context, uri)
        }
    }

    LaunchedEffect(Unit) {
        if (viewModel.daftarKategori.isEmpty()) {
            viewModel.loadKategori()
        }
    }

    LaunchedEffect(statusSubmit) {
        when (statusSubmit) {
            is StatusSubmitLaporan.Success -> {
                val msg = statusSubmit.message
                viewModel.resetStatus()
                onLaporanBerhasilDikirim(msg)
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
                    title = {
                        Text(
                            text = stringResource(R.string.tambah_laporan_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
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
        FormLaporanBody(
            formState = viewModel.formState,
            daftarKategori = viewModel.daftarKategori,
            isSubmitting = statusSubmit is StatusSubmitLaporan.Loading,
            submitButtonLabel = stringResource(R.string.btn_kirim_laporan),
            onPickFotoClick = {
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onJudulChange = viewModel::onJudulChange,
            onKategoriSelect = viewModel::onKategoriSelect,
            onPatokanLokasiChange = viewModel::onPatokanLokasiChange,
            onDeskripsiChange = viewModel::onDeskripsiChange,
            onSubmitClick = { viewModel.kirimLaporan(context) },
            modifier = Modifier
                .padding(top = innerPadding.calculateTopPadding())
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
        )
    }
}

@Composable
fun AreaFotoBuktiPicker(
    selectedFotoUri: Uri?,
    existingFotoUrl: String,
    selectedFotoName: String,
    fotoError: String?,
    enabled: Boolean,
    onPickFotoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val previewModel: Any? = selectedFotoUri ?: existingFotoUrl.ifBlank { null }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(186.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable(enabled = enabled) { onPickFotoClick() },
            shape = RoundedCornerShape(16.dp),
            color = TealSoftBg,
            border = BorderStroke(
                width = 1.5.dp,
                color = if (fotoError != null) ErrorRed else TealAccent
            )
        ) {
            if (previewModel == null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(TealContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddPhotoAlternate,
                            contentDescription = null,
                            tint = TealText,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.pilih_foto_prompt),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = TealText,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.galeri_perangkat_caption),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    AsyncImage(
                        model = previewModel,
                        contentDescription = stringResource(R.string.pratinjau_foto_chip),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.25f),
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.78f)
                                    )
                                )
                            )
                    )

                    Surface(
                        color = Color.Black.copy(alpha = 0.55f),
                        shape = CircleShape,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoLibrary,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = stringResource(R.string.pratinjau_foto_chip),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = Color.White
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedFotoName.ifBlank { "Foto bukti laporan" },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = stringResource(R.string.galeri_perangkat_caption),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                fontWeight = FontWeight.Normal,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                        Spacer(modifier = Modifier.size(10.dp))
                        Surface(
                            color = TealAccent,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.btn_ganti_foto),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        if (!fotoError.isNullOrBlank()) {
            Text(
                text = fotoError,
                style = MaterialTheme.typography.bodySmall,
                color = ErrorRed,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
    }
}

@Composable
fun GridPilihKategori(
    daftarKategori: List<KategoriDto>,
    selectedKategoriId: Int?,
    kategoriError: String?,
    enabled: Boolean,
    onSelectKategori: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.label_kategori_masalah),
            style = MaterialTheme.typography.labelLarge,
            color = TextPrimary
        )

        val rows = daftarKategori.chunked(2)
        rows.forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { kategori ->
                    val isSelected = selectedKategoriId == kategori.kategoriId
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = enabled) { onSelectKategori(kategori.kategoriId) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) NavyContainer else SurfaceWhite,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) NavyPrimary else BorderLight
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = NavyPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = kategori.namaKategori,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) NavyPrimary else TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        if (!kategoriError.isNullOrBlank()) {
            Text(
                text = kategoriError,
                style = MaterialTheme.typography.bodySmall,
                color = ErrorRed,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
    }
}

@Composable
fun FormIsianLaporan(
    formState: FormLaporanState,
    daftarKategori: List<KategoriDto>,
    enabled: Boolean,
    onJudulChange: (String) -> Unit,
    onKategoriSelect: (Int) -> Unit,
    onPatokanLokasiChange: (String) -> Unit,
    onDeskripsiChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        OutlinedTextField(
            value = formState.judul,
            onValueChange = onJudulChange,
            label = { Text(stringResource(R.string.label_judul_laporan)) },
            placeholder = { Text("Contoh: Lampu jalan mati di pertigaan", color = TextMuted) },
            isError = formState.judulError != null,
            supportingText = formState.judulError?.let { err -> { Text(err) } },
            singleLine = true,
            enabled = enabled,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next
            ),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NavyPrimary,
                unfocusedBorderColor = InputBorder,
                focusedContainerColor = SurfaceWhite,
                unfocusedContainerColor = SurfaceWhite
            ),
            modifier = Modifier.fillMaxWidth()
        )

        GridPilihKategori(
            daftarKategori = daftarKategori,
            selectedKategoriId = formState.kategoriId,
            kategoriError = formState.kategoriError,
            enabled = enabled,
            onSelectKategori = onKategoriSelect
        )

        OutlinedTextField(
            value = formState.patokanLokasi,
            onValueChange = onPatokanLokasiChange,
            label = { Text(stringResource(R.string.label_patokan_lokasi)) },
            placeholder = { Text("Contoh: Depan Pos Ronda RT 02 / RW 01", color = TextMuted) },
            leadingIcon = {
                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = TextMuted)
            },
            isError = formState.patokanLokasiError != null,
            supportingText = formState.patokanLokasiError?.let { err -> { Text(err) } },
            singleLine = true,
            enabled = enabled,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next
            ),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NavyPrimary,
                unfocusedBorderColor = InputBorder,
                focusedContainerColor = SurfaceWhite,
                unfocusedContainerColor = SurfaceWhite
            ),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = formState.deskripsi,
            onValueChange = onDeskripsiChange,
            label = { Text(stringResource(R.string.label_deskripsi)) },
            placeholder = {
                Text("Jelaskan kondisi masalah lingkungan secara singkat dan jelas...", color = TextMuted)
            },
            isError = formState.deskripsiError != null,
            supportingText = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formState.deskripsiError.orEmpty(),
                        color = ErrorRed,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${formState.deskripsi.length} / 300",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            },
            minLines = 4,
            maxLines = 6,
            enabled = enabled,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Default
            ),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NavyPrimary,
                unfocusedBorderColor = InputBorder,
                focusedContainerColor = SurfaceWhite,
                unfocusedContainerColor = SurfaceWhite
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun FormLaporanBody(
    formState: FormLaporanState,
    daftarKategori: List<KategoriDto>,
    isSubmitting: Boolean,
    submitButtonLabel: String,
    onPickFotoClick: () -> Unit,
    onJudulChange: (String) -> Unit,
    onKategoriSelect: (Int) -> Unit,
    onPatokanLokasiChange: (String) -> Unit,
    onDeskripsiChange: (String) -> Unit,
    onSubmitClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        AreaFotoBuktiPicker(
            selectedFotoUri = formState.selectedFotoUri,
            existingFotoUrl = formState.existingFotoUrl,
            selectedFotoName = formState.selectedFotoName,
            fotoError = formState.fotoError,
            enabled = !isSubmitting,
            onPickFotoClick = onPickFotoClick
        )

        FormIsianLaporan(
            formState = formState,
            daftarKategori = daftarKategori,
            enabled = !isSubmitting,
            onJudulChange = onJudulChange,
            onKategoriSelect = onKategoriSelect,
            onPatokanLokasiChange = onPatokanLokasiChange,
            onDeskripsiChange = onDeskripsiChange
        )

        Button(
            onClick = onSubmitClick,
            enabled = !isSubmitting,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = TealAccent,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            if (isSubmitting) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Text(
                    text = submitButtonLabel,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
