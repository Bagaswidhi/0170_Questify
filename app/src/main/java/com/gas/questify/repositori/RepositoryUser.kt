package com.gas.questify.repositori

import com.gas.questify.apiservice.ServiceApiQuestify
import com.gas.questify.modeldata.CreateUserData
import com.gas.questify.modeldata.DataUser
import com.gas.questify.modeldata.UserRequest
import kotlinx.serialization.json.Json

interface RepositoryUser {
    suspend fun getAllUsers(search: String? = null, role: String? = null): List<DataUser>
    suspend fun getUserById(id: Int): DataUser
    suspend fun createUser(request: UserRequest): CreateUserData
    suspend fun updateUser(id: Int, request: UserRequest): String
    suspend fun deleteUser(id: Int): String
}