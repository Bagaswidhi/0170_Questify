package com.gas.questify.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SoalChallenge(
    @SerialName("id_soal") val idSoal: Int,
    @SerialName("pertanyaan") val pertanyaan: String,
    @SerialName("opsi_jawaban") val opsiJawaban: List<String> = emptyList(),
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("bobot") val bobot: Double = 1.0
)

@Serializable
data class KunciJawaban(
    @SerialName("id_soal") val idSoal: Int,
    @SerialName("jawaban_benar") val jawabanBenar: String
)