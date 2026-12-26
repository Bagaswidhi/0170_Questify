package com.gas.questify.repositori

import com.gas.questify.apiservice.ServiceApiQuestify
import com.gas.questify.modeldata.DataProgressKelas
import com.gas.questify.modeldata.DataProgressMahasiswa
import kotlinx.serialization.json.Json

interface RepositoryAnalitik {
    suspend fun getClassProgress(
        idChallenge: Int? = null,
        idModul: Int? = null,
        kelas: String? = null,
        predikat: String? = null,
        search: String? = null
    ): DataProgressKelas

    suspend fun getMyProgress(
        idChallenge: Int? = null,
        idModul: Int? = null,
        search: String? = null
    ): DataProgressMahasiswa
}

class JaringanRepositoryAnalitik(
    private val serviceApi: ServiceApiQuestify,
    private val json: Json
) : RepositoryAnalitik {

    override suspend fun getClassProgress(
        idChallenge: Int?,
        idModul: Int?,
        kelas: String?,
        predikat: String?,
        search: String?
    ): DataProgressKelas {
        return try {
            val cleanKelas = kelas?.trim()?.uppercase()?.takeIf { KELAS_REGEX.matches(it) }
            val cleanPredikat = predikat?.trim()?.uppercase()?.takeIf { it in VALID_PREDIKAT }
            val cleanSearch = search?.trim()?.takeIf { it.isNotEmpty() }

            val response = serviceApi.getClassProgress(
                idChallenge = idChallenge,
                idModul = idModul,
                kelas = cleanKelas,
                predikat = cleanPredikat,
                search = cleanSearch
            )
            response.data ?: DataProgressKelas()
        } catch (e: Exception) {
            throw Exception(parseApiError(e, json))
        }
    }

    override suspend fun getMyProgress(
        idChallenge: Int?,
        idModul: Int?,
        search: String?
    ): DataProgressMahasiswa {
        return try {
            val cleanSearch = search?.trim()?.takeIf { it.isNotEmpty() }
            val response = serviceApi.getMyProgress(
                idChallenge = idChallenge,
                idModul = idModul,
                search = cleanSearch
            )
            response.data ?: throw Exception("Gagal memuat riwayat nilai mahasiswa.")
        } catch (e: Exception) {
            throw Exception(parseApiError(e, json))
        }
    }

    companion object {
        private val VALID_PREDIKAT = setOf("A", "AB", "B", "BC", "C", "D", "E")
        private val KELAS_REGEX = Regex("^[A-Z]$")
    }
}