package com.example.laporwarga.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.laporwarga.modeldata.FormLoginState
import com.example.laporwarga.modeldata.FormRegisterState
import com.example.laporwarga.modeldata.LoginRequest
import com.example.laporwarga.modeldata.RegisterRequest
import com.example.laporwarga.modeldata.toUserSession
import com.example.laporwarga.repositori.RepositoryLaporWarga
import com.example.laporwarga.util.InputValidator
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface StatusUiAuth {
    data object Idle : StatusUiAuth
    data object Loading : StatusUiAuth
    data class Success(val message: String) : StatusUiAuth
    data class Error(val message: String) : StatusUiAuth
}

class AuthViewModel(
    private val repository: RepositoryLaporWarga
) : ViewModel() {

    var statusUiAuth: StatusUiAuth by mutableStateOf(StatusUiAuth.Idle)
        private set

    var formLogin by mutableStateOf(FormLoginState())
        private set

    var formRegister by mutableStateOf(FormRegisterState())
        private set

    fun onLoginEmailChange(value: String) {
        formLogin = formLogin.copy(
            email = value,
            emailError = if (value.isBlank()) null else InputValidator.validateEmail(value)
        )
    }

    fun onLoginPasswordChange(value: String) {
        formLogin = formLogin.copy(
            password = value,
            passwordError = if (value.isBlank()) null else InputValidator.validateLoginPassword(value)
        )
    }

    fun onRegisterUsernameChange(value: String) {
        if (value.length <= 30) {
            formRegister = formRegister.copy(
                username = value,
                usernameError = if (value.isBlank()) null else InputValidator.validateUsername(value)
            )
        }
    }

    fun onRegisterEmailChange(value: String) {
        formRegister = formRegister.copy(
            email = value,
            emailError = if (value.isBlank()) null else InputValidator.validateEmail(value)
        )
    }

    fun onRegisterNoTeleponChange(value: String) {
        if (value.all { it.isDigit() } && value.length <= 15) {
            formRegister = formRegister.copy(
                noTelepon = value,
                noTeleponError = if (value.isBlank()) null else InputValidator.validateNoTelepon(value)
            )
        }
    }

    fun onRegisterAlamatChange(value: String) {
        if (value.length <= 100) {
            formRegister = formRegister.copy(
                alamat = value,
                alamatError = if (value.isBlank()) null else InputValidator.validateAlamat(value)
            )
        }
    }

    fun onRegisterPasswordChange(value: String) {
        if (value.length <= 64) {
            formRegister = formRegister.copy(
                password = value,
                passwordError = if (value.isBlank()) null else InputValidator.validatePassword(value)
            )
        }
    }

    fun login() {
        if (statusUiAuth is StatusUiAuth.Loading) return

        val emailErr = InputValidator.validateEmail(formLogin.email)
        val passErr = InputValidator.validateLoginPassword(formLogin.password)
        formLogin = formLogin.copy(emailError = emailErr, passwordError = passErr)

        if (emailErr != null || passErr != null) {
            return
        }

        viewModelScope.launch {
            statusUiAuth = StatusUiAuth.Loading
            statusUiAuth = try {
                val response = repository.login(
                    LoginRequest(
                        email = formLogin.email.trim().lowercase(),
                        password = formLogin.password
                    )
                )
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null && body.accessToken.isNotBlank() && body.refreshToken.isNotBlank()) {
                        repository.saveSession(body.toUserSession())
                        StatusUiAuth.Success(body.message.ifBlank { "Login berhasil." })
                    } else {
                        StatusUiAuth.Error("Respon token tidak lengkap dari server.")
                    }
                } else {
                    val errMsg = repository.extractErrorMessage(
                        response,
                        "Email atau kata sandi salah (${response.code()})."
                    )
                    StatusUiAuth.Error(errMsg)
                }
            } catch (_: IOException) {
                StatusUiAuth.Error("Gagal terhubung ke server. Periksa koneksi jaringan Anda.")
            } catch (e: Exception) {
                StatusUiAuth.Error(e.message ?: "Terjadi kesalahan saat masuk.")
            }
        }
    }

    fun register() {
        if (statusUiAuth is StatusUiAuth.Loading) return

        val usernameErr = InputValidator.validateUsername(formRegister.username)
        val emailErr = InputValidator.validateEmail(formRegister.email)
        val telpErr = InputValidator.validateNoTelepon(formRegister.noTelepon)
        val alamatErr = InputValidator.validateAlamat(formRegister.alamat)
        val passErr = InputValidator.validatePassword(formRegister.password)

        formRegister = formRegister.copy(
            usernameError = usernameErr,
            emailError = emailErr,
            noTeleponError = telpErr,
            alamatError = alamatErr,
            passwordError = passErr
        )

        if (listOf(usernameErr, emailErr, telpErr, alamatErr, passErr).any { it != null }) {
            return
        }

        viewModelScope.launch {
            statusUiAuth = StatusUiAuth.Loading
            statusUiAuth = try {
                val response = repository.register(
                    RegisterRequest(
                        username = formRegister.username.trim(),
                        email = formRegister.email.trim().lowercase(),
                        noTelepon = formRegister.noTelepon.trim(),
                        alamat = formRegister.alamat.trim(),
                        password = formRegister.password
                    )
                )
                if (response.isSuccessful) {
                    val msg = response.body()?.message?.ifBlank {
                        "Registrasi berhasil. Silakan masuk menggunakan akun Anda."
                    } ?: "Registrasi berhasil. Silakan masuk menggunakan akun Anda."
                    formRegister = FormRegisterState()
                    StatusUiAuth.Success(msg)
                } else {
                    val errMsg = repository.extractErrorMessage(
                        response,
                        "Registrasi gagal (${response.code()})."
                    )
                    StatusUiAuth.Error(errMsg)
                }
            } catch (_: IOException) {
                StatusUiAuth.Error("Gagal terhubung ke server. Periksa koneksi jaringan Anda.")
            } catch (e: Exception) {
                StatusUiAuth.Error(e.message ?: "Terjadi kesalahan saat mendaftar.")
            }
        }
    }

    fun resetStatus() {
        statusUiAuth = StatusUiAuth.Idle
    }
}
