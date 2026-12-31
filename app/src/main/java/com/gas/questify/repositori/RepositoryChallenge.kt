package com.gas.questify.repositori

import com.gas.questify.apiservice.ServiceApiQuestify
import com.gas.questify.modeldata.ApiResponse
import com.gas.questify.modeldata.ChallengeRequest
import com.gas.questify.modeldata.DataChallenge
import com.gas.questify.modeldata.HasilImportChallengeCsv
import com.gas.questify.modeldata.HasilSubmitChallenge
import com.gas.questify.modeldata.SubmitChallengeRequest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

interface RepositoryChallenge {
    suspend fun getAllChallenges(
        idModul: Int? = null,
        search: String? = null,
        nidn: String? = null
    ): List<DataChallenge>

    suspend fun importChallengeCsv(
        idModul: Int,
        judulChallenge: String,
        file: MultipartBody.Part
    ): ApiResponse<HasilImportChallengeCsv>

    suspend fun getChallengeById(id: Int): DataChallenge
    suspend fun createChallenge(request: ChallengeRequest): DataChallenge
    suspend fun updateChallenge(id: Int, request: ChallengeRequest): DataChallenge
    suspend fun deleteChallenge(id: Int): String
    suspend fun submitChallenge(id: Int, request: SubmitChallengeRequest): HasilSubmitChallenge
}

class JaringanRepositoryChallenge(
    private val serviceApi: ServiceApiQuestify,
    private val json: Json
) : RepositoryChallenge {

    override suspend fun getAllChallenges(
        idModul: Int?,
        search: String?,
        nidn: String?
    ): List<DataChallenge> {
        return try {
            val cleanSearch = search?.trim()?.takeIf { it.isNotEmpty() }
            val cleanNidn = nidn?.trim()?.takeIf { it.isNotEmpty() }
            serviceApi.getAllChallenges(
                idModul = idModul,
                search = cleanSearch,
                nidn = cleanNidn
            ).data
        } catch (e: Exception) {
            throw Exception(parseApiError(e, json))
        }
    }

    override suspend fun getChallengeById(id: Int): DataChallenge {
        return try {
            val response = serviceApi.getChallengeById(id)
            response.data ?: throw Exception("Challenge tidak ditemukan.")
        } catch (e: Exception) {
            throw Exception(parseApiError(e, json))
        }
    }

    override suspend fun createChallenge(request: ChallengeRequest): DataChallenge {
        return try {
            val response = serviceApi.createChallenge(request)
            response.data ?: throw Exception(response.message.ifBlank { "Gagal membuat challenge." })
        } catch (e: Exception) {
            throw Exception(parseApiError(e, json))
        }
    }

    override suspend fun updateChallenge(id: Int, request: ChallengeRequest): DataChallenge {
        return try {
            val response = serviceApi.updateChallenge(id, request)
            response.data ?: throw Exception(response.message.ifBlank { "Gagal memperbarui challenge." })
        } catch (e: Exception) {
            throw Exception(parseApiError(e, json))
        }
    }

    override suspend fun deleteChallenge(id: Int): String {
        return try {
            serviceApi.deleteChallenge(id).message
        } catch (e: Exception) {
            throw Exception(parseApiError(e, json))
        }
    }

    override suspend fun submitChallenge(
        id: Int,
        request: SubmitChallengeRequest
    ): HasilSubmitChallenge {
        return try {
            val response = serviceApi.submitChallenge(id, request)
            response.data ?: throw Exception(response.message.ifBlank { "Gagal mengirim jawaban challenge." })
        } catch (e: Exception) {
            throw Exception(parseApiError(e, json))
        }
    }
    override suspend fun importChallengeCsv(
        idModul: Int,
        judulChallenge: String,
        file: MultipartBody.Part
    ): ApiResponse<HasilImportChallengeCsv> {
        return try {
            val idModulBody = idModul.toString().toRequestBody("text/plain".toMediaType())
            val judulBody = judulChallenge.trim().toRequestBody("text/plain".toMediaType())
            serviceApi.importChallengeCsv(
                idModul = idModulBody,
                judulChallenge = judulBody,
                file = file
            )
        } catch (e: Exception) {
            throw Exception(parseApiError(e, json))
        }
    }
}