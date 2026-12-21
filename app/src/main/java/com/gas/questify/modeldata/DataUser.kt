package com.gas.questify.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DataUser(
    @SerialName("id_akun") val idAkun: Int,
    @SerialName("created_by_tu") val createdByTu: Int? = null,
    @SerialName("email") val email: String,
    @SerialName("role") val role: String,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    @SerialName("nama_lengkap") val namaLengkap: String? = null,
    @SerialName("nomor_induk") val nomorInduk: String? = null,
    @SerialName("id_tu") val idTu: Int? = null,
    @SerialName("id_dosen") val idDosen: Int? = null,
    @SerialName("id_mhs") val idMhs: Int? = null,
    @SerialName("kelas") val kelas: String? = null
)