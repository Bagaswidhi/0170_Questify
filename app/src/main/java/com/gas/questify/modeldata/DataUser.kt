package com.gas.questify.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DataUser(
    @SerialName("id_akun") val idAkun: Int,
    @SerialName("nip_tu") val nipTu: String? = null,
    @SerialName("email") val email: String,
    @SerialName("role") val role: String,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    @SerialName("nama_lengkap") val namaLengkap: String? = null,
    @SerialName("nomor_induk") val nomorInduk: String? = null,
    @SerialName("kelas") val kelas: String? = null
)

/**
 * Dengan encodeDefaults = false pada Json builder, properti null otomatis
 * tidak dikirim ke backend sehingga payload tetap ramping per role.
 */
@Serializable
data class UserRequest(
    @SerialName("email") val email: String? = null,
    @SerialName("password") val password: String? = null,
    @SerialName("role") val role: String? = null,
    @SerialName("nip") val nip: String? = null,
    @SerialName("nama_tu") val namaTu: String? = null,
    @SerialName("nidn") val nidn: String? = null,
    @SerialName("nama_dosen") val namaDosen: String? = null,
    @SerialName("nim") val nim: String? = null,
    @SerialName("nama_mhs") val namaMhs: String? = null,
    @SerialName("kelas") val kelas: String? = null
)
@Serializable
data class DetailErrorImportUser(
    @SerialName("baris") val baris: Int,
    @SerialName("email") val email: String? = null,
    @SerialName("nomor_induk") val nomorInduk: String? = null,
    @SerialName("pesan") val pesan: String
)

@Serializable
data class HasilImportUserCsv(
    @SerialName("total_baris") val totalBaris: Int = 0,
    @SerialName("berhasil") val berhasil: Int = 0,
    @SerialName("gagal") val gagal: Int = 0,
    @SerialName("errors") val errors: List<DetailErrorImportUser> = emptyList()
)