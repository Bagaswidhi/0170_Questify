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

@Serializable
data class RiwayatChallengeMahasiswa(
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("skor_mentah") val skorMentah: Double = 0.0,
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("skor_akhir") val skorAkhir: Double = 0.0,
    @SerialName("jumlah_percobaan") val jumlahPercobaan: Int = 0,
    @SerialName("predikat") val predikat: String? = null,
    @SerialName("submitted_at") val submittedAt: String? = null
)

@Serializable
data class DataChallenge(
    @SerialName("id_challenge") val idChallenge: Int,
    @SerialName("id_modul") val idModul: Int,
    @SerialName("judul_modul") val judulModul: String? = null,
    @SerialName("id_dosen") val idDosen: Int,
    @SerialName("nama_dosen") val namaDosen: String? = null,
    @SerialName("judul_challenge") val judulChallenge: String,
    @SerialName("daftar_soal") val daftarSoal: List<SoalChallenge> = emptyList(),
    @SerialName("kunci_jawaban") val kunciJawaban: List<KunciJawaban>? = null,
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("batas_skor_a") val batasSkorA: Double = 80.0,
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("batas_skor_b") val batasSkorB: Double = 66.0,
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("batas_skor_c") val batasSkorC: Double = 50.0,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    // Field tambahan pada GET /api/challenges khusus peran MAHASISWA
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("skor_mentah_mhs") val skorMentahMhs: Double = 0.0,
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("skor_akhir_mhs") val skorAkhirMhs: Double = 0.0,
    @SerialName("jumlah_percobaan_mhs") val jumlahPercobaanMhs: Int = 0,
    @SerialName("predikat_mhs") val predikatMhs: String? = null,
    @SerialName("submitted_at_mhs") val submittedAtMhs: String? = null,
    // Field tambahan pada GET /api/challenges/:id khusus peran MAHASISWA
    @SerialName("riwayat_mahasiswa") val riwayatMahasiswa: RiwayatChallengeMahasiswa? = null
)

@Serializable
data class ChallengeRequest(
    @SerialName("id_modul") val idModul: Int,
    @SerialName("judul_challenge") val judulChallenge: String,
    @SerialName("daftar_soal") val daftarSoal: List<SoalChallenge>,
    @SerialName("kunci_jawaban") val kunciJawaban: List<KunciJawaban>,
    @SerialName("batas_skor_a") val batasSkorA: Double = 80.0,
    @SerialName("batas_skor_b") val batasSkorB: Double = 66.0,
    @SerialName("batas_skor_c") val batasSkorC: Double = 50.0
)

@Serializable
data class JawabanUser(
    @SerialName("id_soal") val idSoal: Int,
    @SerialName("jawaban_user") val jawabanUser: String
)

@Serializable
data class SubmitChallengeRequest(
    @SerialName("jawaban") val jawaban: List<JawabanUser>
)

@Serializable
data class HasilSubmitChallenge(
    @SerialName("id_challenge") val idChallenge: Int,
    @SerialName("id_modul") val idModul: Int,
    @SerialName("id_mhs") val idMhs: Int,
    @SerialName("judul_challenge") val judulChallenge: String,
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("skor_mentah") val skorMentah: Double = 0.0,
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("skor_akhir") val skorAkhir: Double = 0.0,
    @SerialName("jumlah_percobaan") val jumlahPercobaan: Int = 0,
    @SerialName("predikat") val predikat: String? = null,
    @SerialName("submitted_at") val submittedAt: String? = null,
    @SerialName("is_first_attempt_a") val isFirstAttemptA: Boolean = false
)