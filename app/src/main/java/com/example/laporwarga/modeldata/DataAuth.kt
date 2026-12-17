package com.example.laporwarga.modeldata

import com.example.laporwarga.repositori.UserSession
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    val username: String,
    val email: String,
    @SerialName("no_telepon")
    val noTelepon: String,
    val alamat: String,
    val password: String
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class RefreshTokenRequest(
    @SerialName("refresh_token")
    val refreshToken: String
)

@Serializable
data class UserDto(
    @SerialName("user_id")
    val userId: Int = 0,
    val username: String = "",
    val email: String = "",
    @SerialName("no_telepon")
    val noTelepon: String = "",
    val alamat: String = "",
    val peran: String = "WARGA"
)

@Serializable
data class RegisterResponse(
    val message: String = "",
    val data: UserDto? = null
)

@Serializable
data class LoginResponse(
    val message: String = "",
    @SerialName("access_token")
    val accessToken: String = "",
    @SerialName("refresh_token")
    val refreshToken: String = "",
    val user: UserDto? = null
)

@Serializable
data class ProfilResponse(
    val message: String = "",
    val data: UserDto? = null
)

@Serializable
data class ApiMessageResponse(
    val message: String = ""
)

fun LoginResponse.toUserSession(): UserSession {
    val u = user ?: UserDto()
    return UserSession(
        accessToken = accessToken,
        refreshToken = refreshToken,
        userId = u.userId,
        username = u.username,
        email = u.email,
        noTelepon = u.noTelepon,
        alamat = u.alamat,
        peran = u.peran
    )
}

data class FormLoginState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null
) {
    val isValid: Boolean
        get() = email.isNotBlank() && password.isNotBlank() &&
            emailError == null && passwordError == null
}

data class FormRegisterState(
    val username: String = "",
    val email: String = "",
    val noTelepon: String = "",
    val alamat: String = "",
    val password: String = "",
    val usernameError: String? = null,
    val emailError: String? = null,
    val noTeleponError: String? = null,
    val alamatError: String? = null,
    val passwordError: String? = null
) {
    val isValid: Boolean
        get() = username.isNotBlank() &&
            email.isNotBlank() &&
            noTelepon.isNotBlank() &&
            alamat.isNotBlank() &&
            password.isNotBlank() &&
            usernameError == null &&
            emailError == null &&
            noTeleponError == null &&
            alamatError == null &&
            passwordError == null
}
