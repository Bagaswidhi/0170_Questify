package com.gas.questify.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
val PREDIKAT_BOLEH_ULANG: Set<String> = setOf("BC", "C", "D", "E")

fun bolehMengulangChallenge(predikat: String?): Boolean {
    val clean = predikat?.trim()?.uppercase().orEmpty()
    return clean in PREDIKAT_BOLEH_ULANG
}
@Serializable
data class SoalChallenge(
    @SerialName("id_soal") val idSoal: Int,
    @SerialName("id_challenge") val idChallenge: Int = 0,
    @SerialName("nomor_soal") val nomorSoal: Int = 1,
    @SerialName("pertanyaan") val pertanyaan: String,
    @SerialName("opsi_a") val opsiA: String,
    @SerialName("opsi_b") val opsiB: String,
    @SerialName("opsi_c") val opsiC: String,
    @SerialName("opsi_d") val opsiD: String,
    // Selalu null pada respons MAHASISWA karena disembunyikan oleh v_soal_challenge_mahasiswa
    @SerialName("kunci_jawaban") val kunciJawaban: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
) {
    val daftarOpsi: List<Pair<String, String>>
        get() = listOf(
            "A" to opsiA,
            "B" to opsiB,
            "C" to opsiC,
            "D" to opsiD
        )
}

@Serializable
data class HasilChallengeSaya(
    @SerialName("id_hasil") val idHasil: Int,
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("skor_mentah") val skorMentah: Double = 0.0,
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("skor_akhir") val skorAkhir: Double = 0.0,
    @SerialName("jumlah_percobaan") val jumlahPercobaan: Int = 0,
    @SerialName("predikat") val predikat: String? = null,
    @SerialName("label_predikat") val labelPredikat: String? = null,
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("bobot_nilai") val bobotNilai: Double = 0.0,
    @SerialName("submitted_at") val submittedAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    @SerialName("bisa_mengulang") val bisaMengulang: Boolean? = null
) {
    val isFirstAttemptA: Boolean
        get() = jumlahPercobaan == 1 && predikat == "A"

    val bolehDikerjakanUlang: Boolean
        get() = bisaMengulang ?: bolehMengulangChallenge(predikat)
}

@Serializable
data class DataChallenge(
    @SerialName("id_challenge") val idChallenge: Int,
    @SerialName("id_modul") val idModul: Int,
    @SerialName("judul_modul") val judulModul: String? = null,
    @SerialName("nidn") val nidn: String,
    @SerialName("nama_dosen") val namaDosen: String? = null,
    @SerialName("judul_challenge") val judulChallenge: String,
    @SerialName("jumlah_soal") val jumlahSoal: Int = 0,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    // Terisi pada GET /api/challenges dan GET /api/challenges/:id khusus peran MAHASISWA
    @SerialName("hasil_saya") val hasilSaya: HasilChallengeSaya? = null,
    // Terisi pada GET /api/challenges/:id, POST, dan PUT
    @SerialName("soal") val soal: List<SoalChallenge> = emptyList()
)

@Serializable
data class SoalChallengeRequest(
    // Opsional; jika null backend otomatis menomori berurutan mulai 1
    @SerialName("nomor_soal") val nomorSoal: Int? = null,
    @SerialName("pertanyaan") val pertanyaan: String,
    @SerialName("opsi_a") val opsiA: String,
    @SerialName("opsi_b") val opsiB: String,
    @SerialName("opsi_c") val opsiC: String,
    @SerialName("opsi_d") val opsiD: String,
    @SerialName("kunci_jawaban") val kunciJawaban: String
)

/**
 * Dengan encodeDefaults = false pada Json builder, field null tidak ikut dikirim
 * sehingga aman dipakai baik untuk POST (lengkap) maupun PUT (parsial).
 */
@Serializable
data class ChallengeRequest(
    @SerialName("id_modul") val idModul: Int? = null,
    @SerialName("judul_challenge") val judulChallenge: String? = null,
    @SerialName("soal") val soal: List<SoalChallengeRequest>? = null
)

@Serializable
data class JawabanUser(
    @SerialName("id_soal") val idSoal: Int,
    @SerialName("jawaban") val jawaban: String
)

@Serializable
data class SubmitChallengeRequest(
    @SerialName("jawaban") val jawaban: List<JawabanUser>
)

@Serializable
data class HasilSubmitChallenge(
    @SerialName("id_hasil") val idHasil: Int? = null,
    @SerialName("id_challenge") val idChallenge: Int,
    @SerialName("judul_challenge") val judulChallenge: String,
    @SerialName("nim") val nim: String,
    @SerialName("total_soal") val totalSoal: Int = 0,
    @SerialName("jumlah_benar") val jumlahBenar: Int = 0,
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("skor_mentah") val skorMentah: Double = 0.0,
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("skor_akhir") val skorAkhir: Double = 0.0,
    @SerialName("jumlah_percobaan") val jumlahPercobaan: Int = 0,
    @SerialName("predikat") val predikat: String? = null,
    @SerialName("label_predikat") val labelPredikat: String? = null,
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("bobot_nilai") val bobotNilai: Double = 0.0,
    @SerialName("submitted_at") val submittedAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
    @SerialName("bisa_mengulang") val bisaMengulang: Boolean? = null
) {
    val isFirstAttemptA: Boolean
        get() = jumlahPercobaan == 1 && predikat == "A"

    val bolehDikerjakanUlang: Boolean
        get() = bisaMengulang ?: bolehMengulangChallenge(predikat)
}
@Serializable
data class DetailErrorImportSoal(
    @SerialName("baris") val baris: Int,
    @SerialName("nomor_soal") val nomorSoal: String? = null,
    @SerialName("pertanyaan") val pertanyaan: String? = null,
    @SerialName("pesan") val pesan: String
)

@Serializable
data class HasilImportChallengeCsv(
    @SerialName("challenge") val challenge: DataChallenge? = null,
    @SerialName("total_baris") val totalBaris: Int = 0,
    @SerialName("berhasil") val berhasil: Int = 0,
    @SerialName("gagal") val gagal: Int = 0,
    @SerialName("errors") val errors: List<DetailErrorImportSoal> = emptyList()
)