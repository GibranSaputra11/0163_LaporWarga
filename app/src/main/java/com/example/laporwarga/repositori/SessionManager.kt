package com.example.laporwarga.repositori

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "laporwarga_session"
)

data class UserSession(
    val accessToken: String = "",
    val refreshToken: String = "",
    val userId: Int = 0,
    val username: String = "",
    val email: String = "",
    val noTelepon: String = "",
    val alamat: String = "",
    val peran: String = ""
) {
    val isLoggedIn: Boolean
        get() = accessToken.isNotBlank() && refreshToken.isNotBlank() && peran.isNotBlank()

    val isPakDukuh: Boolean
        get() = peran.equals("PAK_DUKUH", ignoreCase = true)

    val isWarga: Boolean
        get() = peran.equals("WARGA", ignoreCase = true)
}

class SessionManager(private val context: Context) {

    private val dataStore = context.sessionDataStore

    private val _sessionExpired = MutableStateFlow(false)
    val sessionExpired: StateFlow<Boolean> = _sessionExpired.asStateFlow()

    companion object {
        private val KEY_ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val KEY_REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        private val KEY_USER_ID = intPreferencesKey("user_id")
        private val KEY_USERNAME = stringPreferencesKey("username")
        private val KEY_EMAIL = stringPreferencesKey("email")
        private val KEY_NO_TELEPON = stringPreferencesKey("no_telepon")
        private val KEY_ALAMAT = stringPreferencesKey("alamat")
        private val KEY_PERAN = stringPreferencesKey("peran")
    }

    val sessionFlow: Flow<UserSession> = dataStore.data.map { prefs ->
        UserSession(
            accessToken = prefs[KEY_ACCESS_TOKEN].orEmpty(),
            refreshToken = prefs[KEY_REFRESH_TOKEN].orEmpty(),
            userId = prefs[KEY_USER_ID] ?: 0,
            username = prefs[KEY_USERNAME].orEmpty(),
            email = prefs[KEY_EMAIL].orEmpty(),
            noTelepon = prefs[KEY_NO_TELEPON].orEmpty(),
            alamat = prefs[KEY_ALAMAT].orEmpty(),
            peran = prefs[KEY_PERAN].orEmpty()
        )
    }

    suspend fun saveSession(session: UserSession) {
        _sessionExpired.value = false
        dataStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN] = session.accessToken
            prefs[KEY_REFRESH_TOKEN] = session.refreshToken
            prefs[KEY_USER_ID] = session.userId
            prefs[KEY_USERNAME] = session.username
            prefs[KEY_EMAIL] = session.email
            prefs[KEY_NO_TELEPON] = session.noTelepon
            prefs[KEY_ALAMAT] = session.alamat
            prefs[KEY_PERAN] = session.peran
        }
    }

    suspend fun updateTokens(accessToken: String, refreshToken: String) {
        dataStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN] = accessToken
            prefs[KEY_REFRESH_TOKEN] = refreshToken
        }
    }

    suspend fun clearSession(expired: Boolean = false) {
        dataStore.edit { prefs ->
            prefs.clear()
        }
        if (expired) {
            _sessionExpired.value = true
        }
    }

    fun consumeSessionExpiredFlag() {
        _sessionExpired.value = false
    }

    suspend fun getSessionSnapshot(): UserSession = sessionFlow.first()

    suspend fun getAccessToken(): String = getSessionSnapshot().accessToken

    suspend fun getRefreshToken(): String = getSessionSnapshot().refreshToken
}
