package com.gas.questify.repositori

import com.gas.questify.apiservice.ServiceApiQuestify
import com.gas.questify.modeldata.ApiResponse
import com.gas.questify.modeldata.DataUser
import com.gas.questify.modeldata.HasilImportUserCsv
import com.gas.questify.modeldata.UserRequest
import kotlinx.serialization.json.Json
import okhttp3.MultipartBody

interface RepositoryUser {
    suspend fun getAllUsers(search: String? = null, role: String? = null): List<DataUser>
    suspend fun getUserById(id: Int): DataUser
    suspend fun createUser(request: UserRequest): DataUser
    suspend fun updateUser(id: Int, request: UserRequest): String
    suspend fun deleteUser(id: Int): String
    suspend fun importUsersCsv(file: MultipartBody.Part): ApiResponse<HasilImportUserCsv>
}

class JaringanRepositoryUser(
    private val serviceApi: ServiceApiQuestify,
    private val json: Json
) : RepositoryUser {

    override suspend fun getAllUsers(search: String?, role: String?): List<DataUser> =
        safeApiCall(json) {
            val cleanSearch = search?.trim()?.takeIf { it.isNotEmpty() }
            val cleanRole = role?.uppercase()?.takeIf { it in VALID_ROLES }
            serviceApi.getAllUsers(search = cleanSearch, role = cleanRole).data
        }

    override suspend fun getUserById(id: Int): DataUser = safeApiCall(json) {
        val response = serviceApi.getUserById(id)
        response.data ?: throw Exception("Data pengguna tidak ditemukan.")
    }

    override suspend fun createUser(request: UserRequest): DataUser = safeApiCall(json) {
        val response = serviceApi.createUser(request)
        response.data ?: throw Exception(response.message.ifBlank { "Gagal menambahkan pengguna." })
    }

    override suspend fun updateUser(id: Int, request: UserRequest): String = safeApiCall(json) {
        serviceApi.updateUser(id, request).message
    }

    override suspend fun deleteUser(id: Int): String = safeApiCall(json) {
        serviceApi.deleteUser(id).message
    }

    override suspend fun importUsersCsv(file: MultipartBody.Part): ApiResponse<HasilImportUserCsv> =
        safeApiCall(json) {
            serviceApi.importUsersCsv(file)
        }

    companion object {
        private val VALID_ROLES = setOf("ADMIN", "DOSEN", "MAHASISWA")
    }
}
