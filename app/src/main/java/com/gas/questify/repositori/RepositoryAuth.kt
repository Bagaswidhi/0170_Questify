package com.gas.questify.repositori

import com.gas.questify.apiservice.ServiceApiQuestify
import com.gas.questify.modeldata.LoginData
import com.gas.questify.modeldata.LoginRequest
import com.gas.questify.modeldata.RefreshTokenRequest
import com.gas.questify.modeldata.UserAuthData
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

interface RepositoryAuth {
    val sessionFlow: Flow<UserSession>
    suspend fun login(email: String, password: String): LoginData
    suspend fun logout()
    suspend fun getMe(): UserAuthData
}

class JaringanRepositoryAuth(
    private val serviceApi: ServiceApiQuestify,
    private val tokenManager: TokenManager,
    private val json: Json
) : RepositoryAuth {

    override val sessionFlow: Flow<UserSession> = tokenManager.sessionFlow

    override suspend fun login(email: String, password: String): LoginData = safeApiCall(json) {
        val response = serviceApi.login(LoginRequest(email.trim(), password))
        val data = response.data ?: throw Exception(response.message.ifBlank { "Login gagal." })
        tokenManager.saveSession(data)
        data
    }

    override suspend fun logout() {
        try {
            val refreshToken = tokenManager.getRefreshToken()
            if (!refreshToken.isNullOrBlank()) {
                serviceApi.logout(RefreshTokenRequest(refreshToken))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Tetap hapus sesi lokal meskipun server sedang tidak terjangkau
        } finally {
            withContext(NonCancellable) {
                tokenManager.clearSession()
            }
        }
    }

    override suspend fun getMe(): UserAuthData = safeApiCall(json) {
        val response = serviceApi.getMe()
        response.data ?: throw Exception(response.message.ifBlank { "Gagal memuat profil." })
    }
}
