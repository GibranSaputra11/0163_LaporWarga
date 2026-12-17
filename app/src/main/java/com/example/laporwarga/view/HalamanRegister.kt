package com.example.laporwarga.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.laporwarga.R
import com.example.laporwarga.modeldata.FormRegisterState
import com.example.laporwarga.ui.theme.BgGray
import com.example.laporwarga.ui.theme.BorderLight
import com.example.laporwarga.ui.theme.InputBorder
import com.example.laporwarga.ui.theme.NavyPrimary
import com.example.laporwarga.ui.theme.SurfaceVariantLight
import com.example.laporwarga.ui.theme.SurfaceWhite
import com.example.laporwarga.ui.theme.TealAccent
import com.example.laporwarga.ui.theme.TealBorder
import com.example.laporwarga.ui.theme.TealSoftBg
import com.example.laporwarga.ui.theme.TealText
import com.example.laporwarga.ui.theme.TextMuted
import com.example.laporwarga.ui.theme.TextPrimary
import com.example.laporwarga.ui.theme.TextSecondary
import com.example.laporwarga.viewmodel.AuthViewModel
import com.example.laporwarga.viewmodel.PenyediaViewModel
import com.example.laporwarga.viewmodel.StatusUiAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanRegisterScreen(
    onRegisterSuccess: (String) -> Unit,
    onNavigateBackToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val statusUi = viewModel.statusUiAuth

    LaunchedEffect(statusUi) {
        when (statusUi) {
            is StatusUiAuth.Success -> {
                val successMsg = statusUi.message
                viewModel.resetStatus()
                onRegisterSuccess(successMsg)
            }
            is StatusUiAuth.Error -> {
                snackbarHostState.showSnackbar(statusUi.message)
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
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.register_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                },
                navigationIcon = {
                    Surface(
                        shape = CircleShape,
                        color = SurfaceVariantLight,
                        modifier = Modifier.padding(start = 12.dp, end = 4.dp)
                    ) {
                        IconButton(
                            onClick = onNavigateBackToLogin,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.btn_kembali),
                                tint = TextPrimary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SurfaceWhite
                )
            )
        }
    ) { innerPadding ->
        RegisterBody(
            formState = viewModel.formRegister,
            isLoading = statusUi is StatusUiAuth.Loading,
            onUsernameChange = viewModel::onRegisterUsernameChange,
            onEmailChange = viewModel::onRegisterEmailChange,
            onNoTeleponChange = viewModel::onRegisterNoTeleponChange,
            onAlamatChange = viewModel::onRegisterAlamatChange,
            onPasswordChange = viewModel::onRegisterPasswordChange,
            onRegisterClick = viewModel::register,
            onNavigateBackToLogin = onNavigateBackToLogin,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
        )
    }
}

@Composable
fun RegisterBody(
    formState: FormRegisterState,
    isLoading: Boolean,
    onUsernameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onNoTeleponChange: (String) -> Unit,
    onAlamatChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onRegisterClick: () -> Unit,
    onNavigateBackToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        RegisterNoticeBanner()

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            border = BorderStroke(1.dp, BorderLight),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                FormRegistrasiWarga(
                    formState = formState,
                    enabled = !isLoading,
                    onUsernameChange = onUsernameChange,
                    onEmailChange = onEmailChange,
                    onNoTeleponChange = onNoTeleponChange,
                    onAlamatChange = onAlamatChange,
                    onPasswordChange = onPasswordChange,
                    onSubmitDone = onRegisterClick
                )

                Button(
                    onClick = onRegisterClick,
                    enabled = !isLoading,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TealAccent,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.register_btn),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.register_has_account),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(
                text = stringResource(R.string.register_login_link),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = TealText,
                modifier = Modifier.clickable(enabled = !isLoading) {
                    onNavigateBackToLogin()
                }
            )
        }
    }
}

@Composable
fun RegisterNoticeBanner(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = TealSoftBg,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, TealBorder)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = TealText,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stringResource(R.string.register_notice_banner),
                style = MaterialTheme.typography.bodySmall,
                color = TealText
            )
        }
    }
}

@Composable
fun FormRegistrasiWarga(
    formState: FormRegisterState,
    enabled: Boolean,
    onUsernameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onNoTeleponChange: (String) -> Unit,
    onAlamatChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmitDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = formState.username,
            onValueChange = onUsernameChange,
            label = { Text(stringResource(R.string.label_username)) },
            placeholder = { Text(stringResource(R.string.hint_username), color = TextMuted) },
            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = TextMuted) },
            isError = formState.usernameError != null,
            supportingText = formState.usernameError?.let { err -> { Text(err) } },
            singleLine = true,
            enabled = enabled,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next
            ),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NavyPrimary,
                unfocusedBorderColor = InputBorder
            ),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = formState.email,
            onValueChange = onEmailChange,
            label = { Text(stringResource(R.string.label_email)) },
            placeholder = { Text(stringResource(R.string.hint_email), color = TextMuted) },
            leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null, tint = TextMuted) },
            isError = formState.emailError != null,
            supportingText = formState.emailError?.let { err -> { Text(err) } },
            singleLine = true,
            enabled = enabled,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NavyPrimary,
                unfocusedBorderColor = InputBorder
            ),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = formState.noTelepon,
            onValueChange = onNoTeleponChange,
            label = { Text(stringResource(R.string.label_no_telepon)) },
            placeholder = { Text(stringResource(R.string.hint_no_telepon), color = TextMuted) },
            leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null, tint = TextMuted) },
            isError = formState.noTeleponError != null,
            supportingText = formState.noTeleponError?.let { err -> { Text(err) } },
            singleLine = true,
            enabled = enabled,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next
            ),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NavyPrimary,
                unfocusedBorderColor = InputBorder
            ),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = formState.alamat,
            onValueChange = onAlamatChange,
            label = { Text(stringResource(R.string.label_alamat)) },
            placeholder = { Text(stringResource(R.string.hint_alamat), color = TextMuted) },
            leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = TextMuted) },
            isError = formState.alamatError != null,
            supportingText = formState.alamatError?.let { err -> { Text(err) } },
            singleLine = false,
            maxLines = 2,
            enabled = enabled,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next
            ),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NavyPrimary,
                unfocusedBorderColor = InputBorder
            ),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = formState.password,
            onValueChange = onPasswordChange,
            label = { Text(stringResource(R.string.label_password)) },
            placeholder = { Text(stringResource(R.string.hint_password), color = TextMuted) },
            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = TextMuted) },
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) {
                            Icons.Rounded.VisibilityOff
                        } else {
                            Icons.Rounded.Visibility
                        },
                        contentDescription = null,
                        tint = TextMuted
                    )
                }
            },
            visualTransformation = if (passwordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            isError = formState.passwordError != null,
            supportingText = formState.passwordError?.let { err -> { Text(err) } },
            singleLine = true,
            enabled = enabled,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { onSubmitDone() }),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NavyPrimary,
                unfocusedBorderColor = InputBorder
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
