package com.gas.questify.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    @SerialName("email") val email: String,
    @SerialName("password") val password: String
)

@Serializable
data class RefreshTokenRequest(
    @SerialName("refreshToken") val refreshToken: String
)

@Serializable
data class RefreshTokenData(
    @SerialName("accessToken") val accessToken: String
)

@Serializable
data class LoginData(
    @SerialName("accessToken") val accessToken: String,
    @SerialName("refreshToken") val refreshToken: String,
    @SerialName("user") val user: UserAuthData
)

@Serializable
data class UserAuthData(
    @SerialName("id_akun") val idAkun: Int,
    @SerialName("email") val email: String,
    @SerialName("role") val role: String,
    @SerialName("profile") val profile: ProfilPengguna? = null
)

@Serializable
data class ProfilPengguna(
    @SerialName("id_tu") val idTu: Int? = null,
    @SerialName("id_dosen") val idDosen: Int? = null,
    @SerialName("id_mhs") val idMhs: Int? = null,
    @SerialName("nip") val nip: String? = null,
    @SerialName("nidn") val nidn: String? = null,
    @SerialName("nim") val nim: String? = null,
    @SerialName("nama_tu") val namaTu: String? = null,
    @SerialName("nama_dosen") val namaDosen: String? = null,
    @SerialName("nama_mhs") val namaMhs: String? = null,
    @SerialName("kelas") val kelas: String? = null
) {
    val namaLengkap: String
        get() = namaTu ?: namaDosen ?: namaMhs ?: ""

    val nomorInduk: String
        get() = nip ?: nidn ?: nim ?: ""

    val profileId: Int
        get() = idTu ?: idDosen ?: idMhs ?: 0
}

/** UI State untuk form Login */
data class DetailLogin(
    val email: String = "",
    val password: String = ""
)

data class UIStateLogin(
    val detailLogin: DetailLogin = DetailLogin(),
    val isEntryValid: Boolean = false
)