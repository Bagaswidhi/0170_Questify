package com.gas.questify.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DataModul(
    @SerialName("id_modul") val idModul: Int,
    @SerialName("id_dosen") val idDosen: Int,
    @SerialName("nama_dosen") val namaDosen: String? = null,
    @SerialName("judul_modul") val judulModul: String,
    @SerialName("deskripsi") val deskripsi: String,
    @SerialName("nama_file") val namaFile: String,
    @SerialName("file_path") val filePath: String,
    @Serializable(with = FlexibleLongSerializer::class)
    @SerialName("ukuran_file") val ukuranFile: Long = 0L,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)

data class DetailModul(
    val idModul: Int = 0,
    val judulModul: String = "",
    val deskripsi: String = "",
    val namaFile: String = ""
)

data class UIStateModul(
    val detailModul: DetailModul = DetailModul(),
    val isEntryValid: Boolean = false
)

fun DataModul.toDetailModul(): DetailModul = DetailModul(
    idModul = idModul,
    judulModul = judulModul,
    deskripsi = deskripsi,
    namaFile = namaFile
)