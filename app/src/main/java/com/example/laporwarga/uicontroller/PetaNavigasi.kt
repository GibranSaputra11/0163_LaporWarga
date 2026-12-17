package com.example.laporwarga.uicontroller

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.laporwarga.R
import com.example.laporwarga.repositori.AplikasiLaporWarga
import com.example.laporwarga.repositori.UserSession
import com.example.laporwarga.ui.theme.BgGray
import com.example.laporwarga.ui.theme.NavyPrimary
import com.example.laporwarga.ui.theme.TextSecondary
import com.example.laporwarga.uicontroller.route.DestinasiBeranda
import com.example.laporwarga.uicontroller.route.DestinasiLogin
import com.example.laporwarga.uicontroller.route.DestinasiRegister
import com.example.laporwarga.view.HalamanLoginScreen
import com.example.laporwarga.view.HalamanRegisterScreen
import kotlinx.coroutines.launch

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
    val coroutineScope = rememberCoroutineScope()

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

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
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
            BerandaSementaraScreen(
                session = currentSession,
                onLogout = {
                    coroutineScope.launch {
                        repository.logout()
                        navController.navigate(DestinasiLogin.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun BerandaSementaraScreen(
    session: UserSession,
    onLogout: () -> Unit
) {
    Scaffold(containerColor = BgGray) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Halo, ${session.username.ifBlank { "Pengguna" }}",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "Peran aktif: ${session.peran.ifBlank { "-" }}",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                modifier = Modifier.padding(top = 6.dp, bottom = 20.dp)
            )
            Button(
                onClick = onLogout,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NavyPrimary,
                    contentColor = Color.White
                )
            ) {
                Text(stringResource(R.string.btn_keluar))
            }
        }
    }
}
