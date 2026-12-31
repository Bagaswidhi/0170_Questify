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

    override suspend fun getAllUsers(search: String?, role: String?): List<DataUser> {
        return try {
            val cleanSearch = search?.trim()?.takeIf { it.isNotEmpty() }
            val cleanRole = role?.uppercase()?.takeIf { it in listOf("ADMIN", "DOSEN", "MAHASISWA") }
            serviceApi.getAllUsers(search = cleanSearch, role = cleanRole).data
        } catch (e: Exception) {
            throw Exception(parseApiError(e, json))
        }
    }

    override suspend fun getUserById(id: Int): DataUser {
        return try {
            val response = serviceApi.getUserById(id)
            response.data ?: throw Exception("Data pengguna tidak ditemukan.")
        } catch (e: Exception) {
            throw Exception(parseApiError(e, json))
        }
    }

    override suspend fun createUser(request: UserRequest): DataUser {
        return try {
            val response = serviceApi.createUser(request)
            response.data ?: throw Exception(response.message.ifBlank { "Gagal menambahkan pengguna." })
        } catch (e: Exception) {
            throw Exception(parseApiError(e, json))
        }
    }

    override suspend fun updateUser(id: Int, request: UserRequest): String {
        return try {
            serviceApi.updateUser(id, request).message
        } catch (e: Exception) {
            throw Exception(parseApiError(e, json))
        }
    }

    override suspend fun deleteUser(id: Int): String {
        return try {
            serviceApi.deleteUser(id).message
        } catch (e: Exception) {
            throw Exception(parseApiError(e, json))
        }
    }

    override suspend fun importUsersCsv(file: MultipartBody.Part): ApiResponse<HasilImportUserCsv> {
        return try {
            serviceApi.importUsersCsv(file)
        } catch (e: Exception) {
            throw Exception(parseApiError(e, json))
        }
    }
}