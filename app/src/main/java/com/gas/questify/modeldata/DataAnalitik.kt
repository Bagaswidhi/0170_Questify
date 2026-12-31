package com.gas.questify.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DataProgressKelas(
    @SerialName("ringkasan_keseluruhan")
    val ringkasanKeseluruhan: RingkasanKeseluruhanKelas = RingkasanKeseluruhanKelas(),
    @SerialName("ringkasan_per_challenge")
    val ringkasanPerChallenge: List<RingkasanPerChallenge> = emptyList(),
    @SerialName("detail_progres")
    val detailProgres: List<ItemProgresChallenge> = emptyList()
)

@Serializable
data class RingkasanKeseluruhanKelas(
    @SerialName("total_pengumpulan") val totalPengumpulan: Int = 0,
    @SerialName("total_mahasiswa_unik") val totalMahasiswaUnik: Int = 0,
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("rata_rata_skor_akhir") val rataRataSkorAkhir: Double = 0.0,
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("rata_rata_bobot") val rataRataBobot: Double = 0.0,
    @SerialName("distribusi_predikat") val distribusiPredikat: Map<String, Int> = emptyMap()
)

@Serializable
data class RingkasanPerChallenge(
    @SerialName("id_challenge") val idChallenge: Int,
    @SerialName("judul_challenge") val judulChallenge: String,
    @SerialName("id_modul") val idModul: Int,
    @SerialName("judul_modul") val judulModul: String,
    @SerialName("jumlah_peserta") val jumlahPeserta: Int = 0,
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("rata_rata_skor_akhir") val rataRataSkorAkhir: Double = 0.0,
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("skor_tertinggi") val skorTertinggi: Double = 0.0,
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("skor_terendah") val skorTerendah: Double = 0.0,
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("rata_rata_percobaan") val rataRataPercobaan: Double = 0.0
)

/**
 * Dipakai bersama oleh detail_progres (Dosen) dan riwayat (Mahasiswa)
 * karena keduanya mengembalikan baris v_progres_challenge yang identik.
 */
@Serializable
data class ItemProgresChallenge(
    @SerialName("id_hasil") val idHasil: Int,
    @SerialName("id_challenge") val idChallenge: Int,
    @SerialName("judul_challenge") val judulChallenge: String,
    @SerialName("id_modul") val idModul: Int,
    @SerialName("judul_modul") val judulModul: String,
    @SerialName("nidn") val nidn: String,
    @SerialName("nama_dosen") val namaDosen: String,
    @SerialName("nim") val nim: String,
    @SerialName("nama_mhs") val namaMhs: String,
    @SerialName("kelas") val kelas: String,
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
    @SerialName("updated_at") val updatedAt: String? = null
) {
    val isFirstAttemptA: Boolean
        get() = jumlahPercobaan == 1 && predikat == "A"
}

@Serializable
data class DataProgressMahasiswa(
    @SerialName("ringkasan") val ringkasan: RingkasanMahasiswa = RingkasanMahasiswa(),
    @SerialName("riwayat") val riwayat: List<ItemProgresChallenge> = emptyList()

){
    fun riwayatByPredikat(predikat: String): List<ItemProgresChallenge> {
        val target = predikat.trim().uppercase()
        return riwayat.filter { it.predikat?.trim()?.uppercase() == target }
    }
}

@Serializable
data class RingkasanMahasiswa(
    @SerialName("total_challenge_tersedia") val totalChallengeTersedia: Int = 0,
    @SerialName("total_challenge_dikerjakan") val totalChallengeDikerjakan: Int = 0,
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("rata_rata_skor_akhir") val rataRataSkorAkhir: Double = 0.0,
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("rata_rata_bobot") val rataRataBobot: Double = 0.0,
    @Serializable(with = FlexibleDoubleSerializer::class)
    @SerialName("skor_tertinggi") val skorTertinggi: Double = 0.0,
    @SerialName("distribusi_predikat") val distribusiPredikat: Map<String, Int> = emptyMap()
)