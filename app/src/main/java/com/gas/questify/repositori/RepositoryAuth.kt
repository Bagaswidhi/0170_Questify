package com.gas.questify.repositori

import com.gas.questify.modeldata.LoginData
import com.gas.questify.modeldata.UserAuthData
import kotlinx.coroutines.flow.Flow

interface RepositoryAuth {
    val sessionFlow: Flow<UserSession>
    suspend fun login(email: String, password: String): LoginData
    suspend fun logout()
    suspend fun getMe(): UserAuthData
}