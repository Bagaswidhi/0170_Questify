package com.gas.questify.repositori

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.gas.questify.modeldata.LoginData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "questify_session")

data class UserSession(
    val accessToken: String = "",
    val refreshToken: String = "",
    val idAkun: Int = 0,
    val nomorInduk: String = "",
    val email: String = "",
    val role: String = "",
    val namaLengkap: String = "",
    val kelas: String = ""
) {
    val isLoggedIn: Boolean
        get() = accessToken.isNotBlank() && role.isNotBlank()
}

class TokenManager(private val context: Context) {

    companion object {
        private val ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        private val ID_AKUN = intPreferencesKey("id_akun")
        private val NOMOR_INDUK = stringPreferencesKey("nomor_induk")
        private val EMAIL = stringPreferencesKey("email")
        private val ROLE = stringPreferencesKey("role")
        private val NAMA_LENGKAP = stringPreferencesKey("nama_lengkap")
        private val KELAS = stringPreferencesKey("kelas")
        private val LEGACY_PROFILE_ID = intPreferencesKey("profile_id")
    }

    @Volatile
    private var cachedAccessToken: String? = null

    @Volatile
    private var cachedRefreshToken: String? = null

    @Volatile
    private var isCacheInitialized: Boolean = false

    private val cacheMutex = Mutex()

    val sessionFlow: Flow<UserSession> = context.dataStore.data.map { prefs ->
        val accessToken = prefs[ACCESS_TOKEN].orEmpty()
        val refreshToken = prefs[REFRESH_TOKEN].orEmpty()

        // Hidrasi cache satu kali saat emisi pertama (cold start) tanpa menimpa mutasi terbaru
        if (!isCacheInitialized) {
            cacheMutex.withLock {
                if (!isCacheInitialized) {
                    cachedAccessToken = accessToken.takeIf { it.isNotBlank() }
                    cachedRefreshToken = refreshToken.takeIf { it.isNotBlank() }
                    isCacheInitialized = true
                }
            }
        }

        UserSession(
            accessToken = accessToken,
            refreshToken = refreshToken,
            idAkun = prefs[ID_AKUN] ?: 0,
            nomorInduk = prefs[NOMOR_INDUK].orEmpty(),
            email = prefs[EMAIL].orEmpty(),
            role = prefs[ROLE].orEmpty(),
            namaLengkap = prefs[NAMA_LENGKAP].orEmpty(),
            kelas = prefs[KELAS].orEmpty()
        )
    }

    suspend fun getAccessToken(): String? {
        if (isCacheInitialized) return cachedAccessToken
        return cacheMutex.withLock {
            if (!isCacheInitialized) hydrateCacheLocked()
            cachedAccessToken
        }
    }

    suspend fun getRefreshToken(): String? {
        if (isCacheInitialized) return cachedRefreshToken
        return cacheMutex.withLock {
            if (!isCacheInitialized) hydrateCacheLocked()
            cachedRefreshToken
        }
    }

    /**
     * Pembacaan cepat untuk OkHttp Interceptor / Authenticator tanpa runBlocking
     * setelah cache memori terhidrasi.
     */
    fun readAccessToken(): String? =
        if (isCacheInitialized) cachedAccessToken else runBlocking { getAccessToken() }

    fun readRefreshToken(): String? =
        if (isCacheInitialized) cachedRefreshToken else runBlocking { getRefreshToken() }

    suspend fun saveSession(data: LoginData) {
        cacheMutex.withLock {
            context.dataStore.edit { prefs ->
                prefs[ACCESS_TOKEN] = data.accessToken
                prefs[REFRESH_TOKEN] = data.refreshToken
                prefs[ID_AKUN] = data.user.idAkun
                prefs[NOMOR_INDUK] = data.user.profile?.nomorInduk.orEmpty()
                prefs[EMAIL] = data.user.email
                prefs[ROLE] = data.user.role.uppercase()
                prefs[NAMA_LENGKAP] = data.user.profile?.namaLengkap.orEmpty()
                prefs[KELAS] = data.user.profile?.kelas.orEmpty()
                prefs.remove(LEGACY_PROFILE_ID)
            }
            cachedAccessToken = data.accessToken.takeIf { it.isNotBlank() }
            cachedRefreshToken = data.refreshToken.takeIf { it.isNotBlank() }
            isCacheInitialized = true
        }
    }

    suspend fun updateTokens(newAccessToken: String, newRefreshToken: String) {
        cacheMutex.withLock {
            context.dataStore.edit { prefs ->
                prefs[ACCESS_TOKEN] = newAccessToken
                prefs[REFRESH_TOKEN] = newRefreshToken
            }
            cachedAccessToken = newAccessToken.takeIf { it.isNotBlank() }
            cachedRefreshToken = newRefreshToken.takeIf { it.isNotBlank() }
            isCacheInitialized = true
        }
    }

    suspend fun clearSession() {
        cacheMutex.withLock {
            context.dataStore.edit { prefs ->
                prefs.clear()
            }
            cachedAccessToken = null
            cachedRefreshToken = null
            isCacheInitialized = true
        }
    }

    private suspend fun hydrateCacheLocked() {
        val prefs = context.dataStore.data.first()
        cachedAccessToken = prefs[ACCESS_TOKEN]?.takeIf { it.isNotBlank() }
        cachedRefreshToken = prefs[REFRESH_TOKEN]?.takeIf { it.isNotBlank() }
        isCacheInitialized = true
    }
}
