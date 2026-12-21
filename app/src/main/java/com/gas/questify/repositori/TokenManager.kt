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

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "questify_session")

data class UserSession(
    val accessToken: String = "",
    val refreshToken: String = "",
    val idAkun: Int = 0,
    val profileId: Int = 0,
    val email: String = "",
    val role: String = "",
    val namaLengkap: String = ""
) {
    val isLoggedIn: Boolean
        get() = accessToken.isNotBlank() && role.isNotBlank()
}

class TokenManager(private val context: Context) {

    companion object {
        private val ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        private val ID_AKUN = intPreferencesKey("id_akun")
        private val PROFILE_ID = intPreferencesKey("profile_id")
        private val EMAIL = stringPreferencesKey("email")
        private val ROLE = stringPreferencesKey("role")
        private val NAMA_LENGKAP = stringPreferencesKey("nama_lengkap")
    }

    val sessionFlow: Flow<UserSession> = context.dataStore.data.map { prefs ->
        UserSession(
            accessToken = prefs[ACCESS_TOKEN].orEmpty(),
            refreshToken = prefs[REFRESH_TOKEN].orEmpty(),
            idAkun = prefs[ID_AKUN] ?: 0,
            profileId = prefs[PROFILE_ID] ?: 0,
            email = prefs[EMAIL].orEmpty(),
            role = prefs[ROLE].orEmpty(),
            namaLengkap = prefs[NAMA_LENGKAP].orEmpty()
        )
    }

    suspend fun getAccessToken(): String? =
        context.dataStore.data.first()[ACCESS_TOKEN]

    suspend fun getRefreshToken(): String? =
        context.dataStore.data.first()[REFRESH_TOKEN]

    suspend fun saveSession(data: LoginData) {
        context.dataStore.edit { prefs ->
            prefs[ACCESS_TOKEN] = data.accessToken
            prefs[REFRESH_TOKEN] = data.refreshToken
            prefs[ID_AKUN] = data.user.idAkun
            prefs[PROFILE_ID] = data.user.profile?.profileId ?: 0
            prefs[EMAIL] = data.user.email
            prefs[ROLE] = data.user.role.uppercase()
            prefs[NAMA_LENGKAP] = data.user.profile?.namaLengkap.orEmpty()
        }
    }

    suspend fun updateAccessToken(newAccessToken: String) {
        context.dataStore.edit { prefs ->
            prefs[ACCESS_TOKEN] = newAccessToken
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.clear()
        }
    }
}