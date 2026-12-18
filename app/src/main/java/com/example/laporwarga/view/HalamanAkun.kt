package com.example.laporwarga.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.laporwarga.R
import com.example.laporwarga.modeldata.UserDto
import com.example.laporwarga.ui.theme.BgGray
import com.example.laporwarga.ui.theme.BorderLight
import com.example.laporwarga.ui.theme.ErrorBg
import com.example.laporwarga.ui.theme.ErrorBorder
import com.example.laporwarga.ui.theme.ErrorText
import com.example.laporwarga.ui.theme.NavyContainer
import com.example.laporwarga.ui.theme.NavyPrimary
import com.example.laporwarga.ui.theme.SurfaceWhite
import com.example.laporwarga.ui.theme.TealAccent
import com.example.laporwarga.ui.theme.TextMuted
import com.example.laporwarga.ui.theme.TextPrimary
import com.example.laporwarga.view.components.DialogKonfirmasiAksi
import com.example.laporwarga.view.components.ErrorStateView
import com.example.laporwarga.view.components.LoadingStateView
import com.example.laporwarga.viewmodel.AkunViewModel
import com.example.laporwarga.viewmodel.PenyediaViewModel
import com.example.laporwarga.viewmodel.StatusUiAkun

@Composable
fun HalamanAkunScreen(
    onLogoutSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AkunViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }
    val statusUi = viewModel.statusUiAkun

    LaunchedEffect(statusUi) {
        if (statusUi is StatusUiAkun.Error && statusUi.cachedProfil != null) {
            snackbarHostState.showSnackbar(statusUi.message)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BgGray,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        when (statusUi) {
            is StatusUiAkun.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    LoadingStateView(message = "Memuat profil akun...")
                }
            }

            is StatusUiAkun.Success -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = innerPadding.calculateBottomPadding())
                        .verticalScroll(rememberScrollState())
                ) {
                    AkunHeroHeader(profil = statusUi.profil)
                    AkunBody(
                        profil = statusUi.profil,
                        isLoggingOut = viewModel.isLoggingOut,
                        onLogoutClick = { showLogoutDialog = true }
                    )
                }
            }

            is StatusUiAkun.Error -> {
                val cached = statusUi.cachedProfil
                if (cached != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = innerPadding.calculateBottomPadding())
                            .verticalScroll(rememberScrollState())
                    ) {
                        AkunHeroHeader(profil = cached)
                        AkunBody(
                            profil = cached,
                            isLoggingOut = viewModel.isLoggingOut,
                            onLogoutClick = { showLogoutDialog = true }
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        ErrorStateView(
                            message = statusUi.message,
                            onRetry = viewModel::loadProfil
                        )
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        DialogKonfirmasiAksi(
            title = stringResource(R.string.dialog_logout_title),
            message = stringResource(R.string.dialog_logout_msg),
            confirmText = stringResource(R.string.dialog_ya_keluar),
            icon = Icons.AutoMirrored.Rounded.Logout,
            isProcessing = viewModel.isLoggingOut,
            onDismiss = { showLogoutDialog = false },
            onConfirm = {
                viewModel.logout {
                    showLogoutDialog = false
                    onLogoutSuccess()
                }
            }
        )
    }
}

fun getInisialNama(username: String): String {
    val parts = username.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "U"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "${parts[0].first()}${parts[1].first()}".uppercase()
    }
}

@Composable
fun AkunHeroHeader(
    profil: UserDto,
    modifier: Modifier = Modifier
) {
    val isPakDukuh = profil.peran.equals("PAK_DUKUH", ignoreCase = true)
    val badgeText = if (isPakDukuh) {
        stringResource(R.string.role_badge_pak_dukuh)
    } else {
        stringResource(R.string.role_badge_warga)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(NavyPrimary)
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(TealAccent),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = getInisialNama(profil.username),
                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 24.sp),
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = profil.username,
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White,
            textAlign = TextAlign.Center
        )

        if (profil.alamat.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = profil.alamat,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            color = Color.White.copy(alpha = 0.14f),
            shape = CircleShape,
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun KartuIdentitasPengguna(
    profil: UserDto,
    modifier: Modifier = Modifier
) {
    val isPakDukuh = profil.peran.equals("PAK_DUKUH", ignoreCase = true)
    val peranLabel = if (isPakDukuh) {
        stringResource(R.string.role_pak_dukuh)
    } else {
        stringResource(R.string.role_warga)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, BorderLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(R.string.section_kartu_identitas),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )

            BarisIdentitasAkun(
                icon = Icons.Rounded.Email,
                label = stringResource(R.string.label_email),
                value = profil.email
            )
            HorizontalDivider(thickness = 1.dp, color = BorderLight)

            BarisIdentitasAkun(
                icon = Icons.Rounded.Phone,
                label = stringResource(R.string.label_no_telepon),
                value = profil.noTelepon
            )
            HorizontalDivider(thickness = 1.dp, color = BorderLight)

            BarisIdentitasAkun(
                icon = Icons.Rounded.LocationOn,
                label = stringResource(R.string.label_alamat),
                value = profil.alamat
            )
            HorizontalDivider(thickness = 1.dp, color = BorderLight)

            BarisIdentitasAkun(
                icon = Icons.Rounded.Shield,
                label = stringResource(R.string.label_peran_akun),
                value = peranLabel
            )
        }
    }
}

@Composable
private fun BarisIdentitasAkun(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(NavyContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = NavyPrimary,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value.ifBlank { "-" },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
        }
    }
}

@Composable
fun AkunBody(
    profil: UserDto,
    isLoggingOut: Boolean,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        KartuIdentitasPengguna(profil = profil)

        Button(
            onClick = onLogoutClick,
            enabled = !isLoggingOut,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ErrorBg,
                contentColor = ErrorText
            ),
            border = BorderStroke(1.dp, ErrorBorder),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Logout,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = stringResource(R.string.btn_keluar),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
