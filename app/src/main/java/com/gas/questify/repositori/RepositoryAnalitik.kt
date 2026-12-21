package com.gas.questify.repositori

import com.gas.questify.apiservice.ServiceApiQuestify
import com.gas.questify.modeldata.DataProgressKelas
import com.gas.questify.modeldata.DataProgressMahasiswa
import kotlinx.serialization.json.Json

interface RepositoryAnalitik {
    suspend fun getClassProgress(idMhs: Int? = null, idModul: Int? = null): DataProgressKelas
    suspend fun getMyProgress(): DataProgressMahasiswa
}

class JaringanRepositoryAnalitik(
    private val serviceApi: ServiceApiQuestify,
    private val json: Json
) : RepositoryAnalitik {

    override suspend fun getClassProgress(idMhs: Int?, idModul: Int?): DataProgressKelas {
        return try {
            val response = serviceApi.getClassProgress(idMhs = idMhs, idModul = idModul)
            response.data ?: DataProgressKelas()
        } catch (e: Exception) {
            throw Exception(parseApiError(e, json))
        }
    }

    override suspend fun getMyProgress(): DataProgressMahasiswa {
        return try {
            val response = serviceApi.getMyProgress()
            response.data ?: throw Exception("Gagal memuat riwayat nilai mahasiswa.")
        } catch (e: Exception) {
            throw Exception(parseApiError(e, json))
        }
    }
}