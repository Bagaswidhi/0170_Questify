package com.gas.questify.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DataProgressKelas(
    @SerialName("summary") val summary: SummaryKelas = SummaryKelas(),
    @SerialName("chart_series") val chartSeries: List<ChartSeriesItem> = emptyList(),
    @SerialName("riwayat_detail") val riwayatDetail: List<RiwayatDetailItem> = emptyList()
)

@Serializable
data class SummaryKelas(
    @SerialName("total_pengerjaan") val totalPengerjaan: Int = 0,
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("rata_rata_skor_kelas") val rataRataSkorKelas: Double = 0.0,
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("rata_rata_percobaan") val rataRataPercobaan: Double = 0.0,
    @SerialName("distribusi_predikat") val distribusiPredikat: Map<String, Int> = emptyMap()
)

@Serializable
data class ChartSeriesItem(
    @SerialName("judul_challenge") val judulChallenge: String,
    @SerialName("judul_modul") val judulModul: String,
    @SerialName("total_peserta") val totalPeserta: Int = 0,
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("rata_rata_skor") val rataRataSkor: Double = 0.0,
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("rata_rata_percobaan") val rataRataPercobaan: Double = 0.0,
    @SerialName("total_predikat_a_pertama") val totalPredikatAPertama: Int = 0
)

@Serializable
data class RiwayatDetailItem(
    @SerialName("id_challenge") val idChallenge: Int,
    @SerialName("id_modul") val idModul: Int,
    @SerialName("judul_modul") val judulModul: String,
    @SerialName("judul_challenge") val judulChallenge: String,
    @SerialName("id_mhs") val idMhs: Int,
    @SerialName("nim") val nim: String,
    @SerialName("nama_mhs") val namaMhs: String,
    @SerialName("kelas") val kelas: String,
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("skor_mentah") val skorMentah: Double = 0.0,
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("skor_akhir") val skorAkhir: Double = 0.0,
    @SerialName("jumlah_percobaan") val jumlahPercobaan: Int = 0,
    @SerialName("predikat") val predikat: String? = null,
    @SerialName("is_first_attempt_a") val isFirstAttemptA: Boolean = false,
    @SerialName("submitted_at") val submittedAt: String? = null
)

@Serializable
data class DataProgressMahasiswa(
    @SerialName("mahasiswa") val mahasiswa: ProfilMahasiswaRingkas,
    @SerialName("summary") val summary: SummaryMahasiswa = SummaryMahasiswa(),
    @SerialName("riwayat") val riwayat: List<RiwayatSayaItem> = emptyList()
)

@Serializable
data class ProfilMahasiswaRingkas(
    @SerialName("id_mhs") val idMhs: Int,
    @SerialName("nim") val nim: String,
    @SerialName("nama_mhs") val namaMhs: String,
    @SerialName("kelas") val kelas: String
)

@Serializable
data class SummaryMahasiswa(
    @SerialName("total_challenge_selesai") val totalChallengeSelesai: Int = 0,
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("rata_rata_skor") val rataRataSkor: Double = 0.0,
    @SerialName("total_predikat_a_pertama") val totalPredikatAPertama: Int = 0
)

@Serializable
data class RiwayatSayaItem(
    @SerialName("id_challenge") val idChallenge: Int,
    @SerialName("id_modul") val idModul: Int,
    @SerialName("judul_modul") val judulModul: String,
    @SerialName("judul_challenge") val judulChallenge: String,
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("skor_mentah") val skorMentah: Double = 0.0,
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("skor_akhir") val skorAkhir: Double = 0.0,
    @SerialName("jumlah_percobaan") val jumlahPercobaan: Int = 0,
    @SerialName("predikat") val predikat: String? = null,
    @SerialName("is_first_attempt_a") val isFirstAttemptA: Boolean = false,
    @SerialName("submitted_at") val submittedAt: String? = null
)