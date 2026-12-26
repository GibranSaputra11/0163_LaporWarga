package com.example.laporwarga.uicontroller

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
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
import com.example.laporwarga.uicontroller.route.DestinasiAkun
import com.example.laporwarga.uicontroller.route.DestinasiBeranda
import com.example.laporwarga.uicontroller.route.DestinasiDetailKelola
import com.example.laporwarga.uicontroller.route.DestinasiDetailLaporan
import com.example.laporwarga.uicontroller.route.DestinasiEditLaporan
import com.example.laporwarga.uicontroller.route.DestinasiKelola
import com.example.laporwarga.uicontroller.route.DestinasiLaporanSaya
import com.example.laporwarga.uicontroller.route.DestinasiLogin
import com.example.laporwarga.uicontroller.route.DestinasiRegister
import com.example.laporwarga.uicontroller.route.DestinasiTambah
import com.example.laporwarga.view.HalamanAkunScreen
import com.example.laporwarga.view.HalamanBerandaScreen
import com.example.laporwarga.view.HalamanDetailKelolaScreen
import com.example.laporwarga.view.HalamanDetailLaporanScreen
import com.example.laporwarga.view.HalamanEditLaporanScreen
import com.example.laporwarga.view.HalamanKelolaScreen
import com.example.laporwarga.view.HalamanLaporanSayaScreen
import com.example.laporwarga.view.HalamanLoginScreen
import com.example.laporwarga.view.HalamanRegisterScreen
import com.example.laporwarga.view.HalamanTambahLaporanScreen
import com.example.laporwarga.view.components.BottomNavLaporWarga
import com.example.laporwarga.viewmodel.AkunViewModel
import com.example.laporwarga.viewmodel.BerandaViewModel
import com.example.laporwarga.viewmodel.KelolaViewModel
import com.example.laporwarga.viewmodel.LaporanSayaViewModel
import com.example.laporwarga.viewmodel.PenyediaViewModel
import com.example.laporwarga.viewmodel.TambahLaporanViewModel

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
    var sessionEpoch by remember { mutableIntStateOf(0) }
    var berandaRefreshKey by remember { mutableIntStateOf(0) }
    var laporanSayaBannerMessage by remember { mutableStateOf<String?>(null) }
    var laporanSayaRefreshKey by remember { mutableIntStateOf(0) }
    var kelolaBannerMessage by remember { mutableStateOf<String?>(null) }
    var kelolaRefreshKey by remember { mutableIntStateOf(0) }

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

    fun resetStateSemuaTab() {
        mainTabRoutes.forEach { route ->
            navController.clearBackStack(route)
        }
        berandaRefreshKey = 0
        laporanSayaBannerMessage = null
        laporanSayaRefreshKey = 0
        kelolaBannerMessage = null
        kelolaRefreshKey = 0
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
            resetStateSemuaTab()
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
                        resetStateSemuaTab()
                        sessionEpoch += 1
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
                val berandaViewModel: BerandaViewModel = viewModel(
                    key = "beranda_$sessionEpoch",
                    factory = PenyediaViewModel.Factory
                )
                HalamanBerandaScreen(
                    session = currentSession,
                    refreshTrigger = berandaRefreshKey,
                    onNavigateToDetail = { laporanId ->
                        navController.navigate(DestinasiDetailLaporan.createRoute(laporanId))
                    },
                    viewModel = berandaViewModel
                )
            }

            composable(
                route = DestinasiDetailLaporan.routeWithArgs,
                arguments = listOf(
                    navArgument(DestinasiDetailLaporan.laporanIdArg) {
                        type = NavType.IntType
                    }
                )
            ) {
                HalamanDetailLaporanScreen(
                    session = currentSession,
                    onNavigateBack = { navController.navigateUp() },
                    onVotingBerubah = { berandaRefreshKey += 1 }
                )
            }

            composable(DestinasiTambah.route) {
                val tambahViewModel: TambahLaporanViewModel = viewModel(
                    key = "tambah_$sessionEpoch",
                    factory = PenyediaViewModel.Factory
                )
                HalamanTambahLaporanScreen(
                    onLaporanBerhasilDikirim = { successMsg ->
                        laporanSayaBannerMessage = successMsg
                        laporanSayaRefreshKey += 1
                        berandaRefreshKey += 1
                        navController.navigate(DestinasiLaporanSaya.route) {
                            popUpTo(DestinasiBeranda.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    viewModel = tambahViewModel
                )
            }

            composable(DestinasiLaporanSaya.route) {
                val laporanSayaViewModel: LaporanSayaViewModel = viewModel(
                    key = "laporan_saya_$sessionEpoch",
                    factory = PenyediaViewModel.Factory
                )
                HalamanLaporanSayaScreen(
                    initialBannerMessage = laporanSayaBannerMessage,
                    refreshTrigger = laporanSayaRefreshKey,
                    onBannerMessageConsumed = { laporanSayaBannerMessage = null },
                    onLaporanTerhapus = { berandaRefreshKey += 1 },
                    onNavigateToDetail = { laporanId ->
                        navController.navigate(DestinasiDetailLaporan.createRoute(laporanId))
                    },
                    onNavigateToEdit = { laporanId ->
                        navController.navigate(DestinasiEditLaporan.createRoute(laporanId))
                    },
                    viewModel = laporanSayaViewModel
                )
            }

            composable(
                route = DestinasiEditLaporan.routeWithArgs,
                arguments = listOf(
                    navArgument(DestinasiEditLaporan.laporanIdArg) {
                        type = NavType.IntType
                    }
                )
            ) {
                HalamanEditLaporanScreen(
                    onNavigateBack = { navController.navigateUp() },
                    onEditSuccess = { successMsg ->
                        laporanSayaBannerMessage = successMsg
                        laporanSayaRefreshKey += 1
                        berandaRefreshKey += 1
                        navController.popBackStack()
                    }
                )
            }

            composable(DestinasiKelola.route) {
                val kelolaViewModel: KelolaViewModel = viewModel(
                    key = "kelola_$sessionEpoch",
                    factory = PenyediaViewModel.Factory
                )
                HalamanKelolaScreen(
                    initialBannerMessage = kelolaBannerMessage,
                    refreshTrigger = kelolaRefreshKey,
                    onBannerMessageConsumed = { kelolaBannerMessage = null },
                    onNavigateToDetailKelola = { laporanId ->
                        navController.navigate(DestinasiDetailKelola.createRoute(laporanId))
                    },
                    viewModel = kelolaViewModel
                )
            }

            composable(
                route = DestinasiDetailKelola.routeWithArgs,
                arguments = listOf(
                    navArgument(DestinasiDetailKelola.laporanIdArg) {
                        type = NavType.IntType
                    }
                )
            ) {
                HalamanDetailKelolaScreen(
                    onNavigateBack = { navController.navigateUp() },
                    onDataBerubah = {
                        kelolaRefreshKey += 1
                        berandaRefreshKey += 1
                    },
                    onLaporanDihapus = { successMsg ->
                        kelolaBannerMessage = successMsg
                        kelolaRefreshKey += 1
                        berandaRefreshKey += 1
                        navController.popBackStack()
                    }
                )
            }

            composable(DestinasiAkun.route) {
                val akunViewModel: AkunViewModel = viewModel(
                    key = "akun_$sessionEpoch",
                    factory = PenyediaViewModel.Factory
                )
                HalamanAkunScreen(
                    onLogoutSuccess = {
                        resetStateSemuaTab()
                        navController.navigate(DestinasiLogin.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    viewModel = akunViewModel
                )
            }
        }
    }
}
