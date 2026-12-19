package com.example.laporwarga.uicontroller

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.PostAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.laporwarga.R
import com.example.laporwarga.repositori.AplikasiLaporWarga
import com.example.laporwarga.repositori.UserSession
import com.example.laporwarga.ui.theme.BgGray
import com.example.laporwarga.ui.theme.NavyPrimary
import com.example.laporwarga.ui.theme.TextPrimary
import com.example.laporwarga.uicontroller.route.DestinasiAkun
import com.example.laporwarga.uicontroller.route.DestinasiBeranda
import com.example.laporwarga.uicontroller.route.DestinasiDetailLaporan
import com.example.laporwarga.uicontroller.route.DestinasiKelola
import com.example.laporwarga.uicontroller.route.DestinasiLaporanSaya
import com.example.laporwarga.uicontroller.route.DestinasiLogin
import com.example.laporwarga.uicontroller.route.DestinasiRegister
import com.example.laporwarga.uicontroller.route.DestinasiTambah
import com.example.laporwarga.view.HalamanAkunScreen
import com.example.laporwarga.view.HalamanBerandaScreen
import com.example.laporwarga.view.HalamanLoginScreen
import com.example.laporwarga.view.HalamanRegisterScreen
import com.example.laporwarga.view.components.BottomNavLaporWarga
import com.example.laporwarga.view.components.EmptyStateView
import com.example.laporwarga.view.components.PeranPillBadge

@Composable
fun LaporWargaApp(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val app = context.applicationContext as AplikasiLaporWarga
    val repository = app.container.repositoryLaporWarga

    var initialRoute by remember { mutableStateOf<String?>(null) }
    var loginBannerMessage by remember { mutableStateOf<String?>(null) }

    val currentSession by repository.sessionFlow.collectAsState(initial = UserSession())
    val isSessionExpired by repository.sessionExpired.collectAsState()
    val sessionExpiredMsg = stringResource(R.string.msg_session_expired)

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val mainTabRoutes = remember {
        setOf(
            DestinasiBeranda.route,
            DestinasiTambah.route,
            DestinasiLaporanSaya.route,
            DestinasiKelola.route,
            DestinasiAkun.route
        )
    }

    LaunchedEffect(Unit) {
        val snapshot = app.container.sessionManager.getSessionSnapshot()
        initialRoute = if (snapshot.isLoggedIn) {
            DestinasiBeranda.route
        } else {
            DestinasiLogin.route
        }
    }

    LaunchedEffect(isSessionExpired) {
        if (isSessionExpired) {
            loginBannerMessage = sessionExpiredMsg
            repository.consumeSessionExpiredFlag()
            navController.navigate(DestinasiLogin.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    val startDestination = initialRoute
    if (startDestination == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = NavyPrimary)
        }
        return
    }

    val showBottomBar = currentRoute in mainTabRoutes

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BgGray,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                BottomNavLaporWarga(
                    isPakDukuh = currentSession.isPakDukuh,
                    currentRoute = currentRoute,
                    onSelectRoute = { targetRoute ->
                        navController.navigate(targetRoute) {
                            popUpTo(DestinasiBeranda.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            composable(DestinasiLogin.route) {
                HalamanLoginScreen(
                    initialBannerMessage = loginBannerMessage,
                    onBannerMessageConsumed = { loginBannerMessage = null },
                    onLoginSuccess = {
                        navController.navigate(DestinasiBeranda.route) {
                            popUpTo(DestinasiLogin.route) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate(DestinasiRegister.route)
                    }
                )
            }

            composable(DestinasiRegister.route) {
                HalamanRegisterScreen(
                    onRegisterSuccess = { successMsg ->
                        loginBannerMessage = successMsg
                        navController.popBackStack()
                    },
                    onNavigateBackToLogin = {
                        navController.popBackStack()
                    }
                )
            }

            composable(DestinasiBeranda.route) {
                HalamanBerandaScreen(
                    session = currentSession,
                    onNavigateToDetail = { laporanId ->
                        navController.navigate(DestinasiDetailLaporan.createRoute(laporanId))
                    }
                )
            }

            composable(
                route = DestinasiDetailLaporan.routeWithArgs,
                arguments = listOf(
                    navArgument(DestinasiDetailLaporan.laporanIdArg) {
                        type = NavType.IntType
                    }
                )
            ) { backStackEntry ->
                val laporanId = backStackEntry.arguments?.getInt(DestinasiDetailLaporan.laporanIdArg) ?: 0
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    EmptyStateView(
                        title = "Detail Laporan #$laporanId",
                        subtitle = "Tampilan Detail Laporan & Diskusi akan dilengkapi pada tahap berikutnya.",
                        icon = Icons.Rounded.Description
                    )
                    Button(
                        onClick = { navController.navigateUp() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NavyPrimary,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null
                        )
                        Text(
                            text = stringResource(R.string.btn_kembali),
                            modifier = Modifier.padding(start = 6.dp)
                        )
                    }
                }
            }

            composable(DestinasiTambah.route) {
                TabPlaceholderScreen(
                    title = stringResource(R.string.tambah_laporan_title),
                    subtitle = "Formulir unggah foto bukti dan buat laporan khusus Warga.",
                    isPakDukuh = currentSession.isPakDukuh,
                    icon = Icons.Rounded.PostAdd
                )
            }

            composable(DestinasiLaporanSaya.route) {
                TabPlaceholderScreen(
                    title = stringResource(R.string.laporan_saya_title),
                    subtitle = "Daftar laporan pribadi beserta kontrol Edit & Hapus saat Menunggu.",
                    isPakDukuh = currentSession.isPakDukuh,
                    icon = Icons.AutoMirrored.Rounded.Assignment
                )
            }

            composable(DestinasiKelola.route) {
                TabPlaceholderScreen(
                    title = stringResource(R.string.kelola_title),
                    subtitle = "Antrean laporan dan pengelolaan tindak lanjut khusus Pak Dukuh.",
                    isPakDukuh = currentSession.isPakDukuh,
                    icon = Icons.Rounded.AdminPanelSettings
                )
            }

            composable(DestinasiAkun.route) {
                HalamanAkunScreen(
                    onLogoutSuccess = {
                        navController.navigate(DestinasiLogin.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun TabPlaceholderScreen(
    title: String,
    subtitle: String,
    isPakDukuh: Boolean,
    icon: ImageVector
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        PeranPillBadge(isPakDukuh = isPakDukuh)
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary,
            modifier = Modifier.padding(top = 12.dp)
        )
        EmptyStateView(
            title = subtitle,
            icon = icon
        )
    }
}
