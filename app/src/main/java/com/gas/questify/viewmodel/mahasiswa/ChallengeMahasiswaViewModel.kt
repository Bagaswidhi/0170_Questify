package com.gas.questify.viewmodel.mahasiswa

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gas.questify.modeldata.DataChallenge
import com.gas.questify.modeldata.DataModul
import com.gas.questify.modeldata.HasilSubmitChallenge
import com.gas.questify.modeldata.JawabanUser
import com.gas.questify.modeldata.SubmitChallengeRequest
import com.gas.questify.repositori.RepositoryChallenge
import com.gas.questify.repositori.RepositoryModul
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface StatusDaftarChallenge {
    data object Loading : StatusDaftarChallenge
    data class Success(val challenges: List<DataChallenge>) : StatusDaftarChallenge
    data object Empty : StatusDaftarChallenge
    data class Error(val pesan: String) : StatusDaftarChallenge
}

data class ChallengeMahasiswaUiState(
    // State daftar & filter
    val status: StatusDaftarChallenge = StatusDaftarChallenge.Loading,
    val isRefreshing: Boolean = false,
    val searchQuery: String = "",
    val selectedModulId: Int? = null,
    val modulsTersedia: List<DataModul> = emptyList(),

    // State mode pengerjaan kuis
    val isModePengerjaan: Boolean = false,
    val isLoadingSoal: Boolean = false,
    val errorSoal: String? = null,
    val challengeAktif: DataChallenge? = null,
    val indeksSoalAktif: Int = 0,
    val jawabanDipilih: Map<Int, String> = emptyMap(), // idSoal -> "A"/"B"/"C"/"D"
    val tampilkanDialogSubmit: Boolean = false,
    val isSubmitting: Boolean = false,

    // Hasil submit & feedback umum
    val hasilSubmitTerakhir: HasilSubmitChallenge? = null,
    val isSubmitBerhasil: Boolean = false,
    val pesanFeedback: String? = null
) {
    val totalSoalAktif: Int
        get() = challengeAktif?.soal?.size ?: 0

    val jumlahTerjawab: Int
        get() {
            val idSoalSet = challengeAktif?.soal?.map { it.idSoal }?.toSet() ?: return 0
            return jawabanDipilih.keys.count { it in idSoalSet }
        }

    val semuaSoalTerjawab: Boolean
        get() = totalSoalAktif > 0 && jumlahTerjawab == totalSoalAktif
}

class ChallengeMahasiswaViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryChallenge: RepositoryChallenge,
    private val repositoryModul: RepositoryModul
) : ViewModel() {

    private val initialModulId: Int? = savedStateHandle.get<Int>(ARG_MODUL_ID)?.takeIf { it > 0 }
    private val initialChallengeId: Int? =
        savedStateHandle.get<Int>(ARG_CHALLENGE_ID)?.takeIf { it > 0 }

    private val _uiState = MutableStateFlow(
        ChallengeMahasiswaUiState(selectedModulId = initialModulId)
    )
    val uiState: StateFlow<ChallengeMahasiswaUiState> = _uiState.asStateFlow()

    private var listLoadJob: Job? = null
    private var soalLoadJob: Job? = null

    init {
        muatDaftarModulFilter()
        muatDaftarChallenge()
        if (initialChallengeId != null) {
            mulaiChallenge(initialChallengeId)
        }
    }

    fun muatDaftarModulFilter() {
        viewModelScope.launch {
            try {
                val moduls = repositoryModul.getAllModuls()
                _uiState.update { it.copy(modulsTersedia = moduls) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Gagal memuat filter modul tidak memblokir daftar challenge
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        if (_uiState.value.searchQuery == query) return
        _uiState.update { it.copy(searchQuery = query) }
        val debounceMs = if (query.isEmpty()) 0L else DEBOUNCE_SEARCH_MS
        muatDaftarChallenge(debounceMs = debounceMs)
    }

    fun onModulFilterChange(idModul: Int?) {
        val normalized = idModul?.takeIf { it > 0 }
        if (_uiState.value.selectedModulId == normalized) return
        _uiState.update { it.copy(selectedModulId = normalized) }
        muatDaftarChallenge()
    }

    fun resetFilter() {
        val state = _uiState.value
        if (state.searchQuery.isEmpty() && state.selectedModulId == null) return
        _uiState.update { it.copy(searchQuery = "", selectedModulId = null) }
        muatDaftarChallenge()
    }

    fun muatDaftarChallenge(debounceMs: Long = 0L, isRefresh: Boolean = false) {
        listLoadJob?.cancel()
        listLoadJob = viewModelScope.launch {
            if (debounceMs > 0L) delay(debounceMs)

            val sedangTampilData = _uiState.value.status is StatusDaftarChallenge.Success
            if (isRefresh && sedangTampilData) {
                _uiState.update { it.copy(isRefreshing = true) }
            } else {
                _uiState.update {
                    it.copy(status = StatusDaftarChallenge.Loading, isRefreshing = false)
                }
            }

            try {
                val stateSaatIni = _uiState.value
                val hasil = repositoryChallenge.getAllChallenges(
                    idModul = stateSaatIni.selectedModulId,
                    search = stateSaatIni.searchQuery
                )
                _uiState.update {
                    it.copy(
                        status = if (hasil.isEmpty()) {
                            StatusDaftarChallenge.Empty
                        } else {
                            StatusDaftarChallenge.Success(hasil)
                        },
                        isRefreshing = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                val pesan = e.message ?: "Gagal memuat daftar challenge."
                if (isRefresh && sedangTampilData) {
                    _uiState.update {
                        it.copy(isRefreshing = false, pesanFeedback = pesan)
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            status = StatusDaftarChallenge.Error(pesan),
                            isRefreshing = false
                        )
                    }
                }
            }
        }
    }

    fun mulaiChallenge(idChallenge: Int) {
        if (idChallenge <= 0) {
            _uiState.update { it.copy(pesanFeedback = "ID challenge tidak valid.") }
            return
        }

        soalLoadJob?.cancel()
        _uiState.update {
            it.copy(
                isModePengerjaan = true,
                isLoadingSoal = true,
                errorSoal = null,
                challengeAktif = null,
                indeksSoalAktif = 0,
                jawabanDipilih = emptyMap(),
                tampilkanDialogSubmit = false,
                hasilSubmitTerakhir = null,
                isSubmitBerhasil = false
            )
        }

        soalLoadJob = viewModelScope.launch {
            try {
                val detail = repositoryChallenge.getChallengeById(idChallenge)
                val hasilSebelumnya = detail.hasilSaya
                if (hasilSebelumnya != null && !hasilSebelumnya.bolehDikerjakanUlang) {
                    val predikatText = hasilSebelumnya.predikat
                        ?.trim()
                        ?.uppercase()
                        ?.ifBlank { "-" } ?: "-"
                    val labelText = hasilSebelumnya.labelPredikat
                        ?.trim()
                        ?.takeIf { it.isNotEmpty() }
                    val predikatTampil = if (labelText != null) {
                        "$predikatText ($labelText)"
                    } else {
                        predikatText
                    }
                    _uiState.update {
                        it.copy(
                            isLoadingSoal = false,
                            challengeAktif = null,
                            errorSoal = "Challenge ini sudah selesai dengan predikat $predikatTampil dan tidak dapat dikerjakan ulang. Hanya predikat BC, C, D, dan E yang boleh mengulang."
                        )
                    }
                    return@launch
                }
                val soalUrut = detail.soal.sortedBy { it.nomorSoal }
                _uiState.update {
                    it.copy(
                        isLoadingSoal = false,
                        challengeAktif = detail.copy(soal = soalUrut),
                        errorSoal = if (soalUrut.isEmpty()) {
                            "Challenge ini belum memiliki soal."
                        } else {
                            null
                        }
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                _uiState.update {
                    it.copy(
                        isLoadingSoal = false,
                        errorSoal = e.message ?: "Gagal memuat soal challenge."
                    )
                }
            }
        }
    }

    fun pilihJawaban(idSoal: Int, pilihan: String) {
        val clean = pilihan.trim().uppercase()
        if (clean !in VALID_PILIHAN || _uiState.value.isSubmitting) return

        val soalValid = _uiState.value.challengeAktif?.soal?.any { it.idSoal == idSoal } ?: false
        if (!soalValid) return

        _uiState.update {
            it.copy(jawabanDipilih = it.jawabanDipilih + (idSoal to clean))
        }
    }

    fun keSoalBerikutnya() {
        val maxIndeks = (_uiState.value.totalSoalAktif - 1).coerceAtLeast(0)
        _uiState.update {
            it.copy(indeksSoalAktif = (it.indeksSoalAktif + 1).coerceAtMost(maxIndeks))
        }
    }

    fun keSoalSebelumnya() {
        _uiState.update {
            it.copy(indeksSoalAktif = (it.indeksSoalAktif - 1).coerceAtLeast(0))
        }
    }

    fun keIndeksSoal(indeks: Int) {
        val maxIndeks = (_uiState.value.totalSoalAktif - 1).coerceAtLeast(0)
        _uiState.update {
            it.copy(indeksSoalAktif = indeks.coerceIn(0, maxIndeks))
        }
    }

    fun konfirmasiSubmit() {
        val state = _uiState.value
        val challenge = state.challengeAktif ?: return
        if (state.isSubmitting) return

        val hasilSebelumnya = challenge.hasilSaya
        if (hasilSebelumnya != null && !hasilSebelumnya.bolehDikerjakanUlang) {
            _uiState.update {
                it.copy(
                    tampilkanDialogSubmit = false,
                    pesanFeedback = "Challenge ini tidak dapat dikerjakan ulang karena predikat Anda sudah memenuhi batas minimal B."
                )
            }
            return
        }

        if (challenge.soal.isEmpty()) {
            _uiState.update { it.copy(pesanFeedback = "Challenge ini belum memiliki soal.") }
            return
        }

        val belumTerjawabIdx = challenge.soal.indexOfFirst { it.idSoal !in state.jawabanDipilih }
        if (belumTerjawabIdx >= 0) {
            val sisa = challenge.soal.size - state.jumlahTerjawab
            _uiState.update {
                it.copy(
                    indeksSoalAktif = belumTerjawabIdx,
                    pesanFeedback = "Masih ada $sisa soal yang belum dijawab."
                )
            }
            return
        }

        _uiState.update { it.copy(tampilkanDialogSubmit = true) }
    }

    fun batalSubmit() {
        if (_uiState.value.isSubmitting) return
        _uiState.update { it.copy(tampilkanDialogSubmit = false) }
    }

    fun eksekusiSubmit() {
        val state = _uiState.value
        val challenge = state.challengeAktif ?: return
        if (state.isSubmitting) return

        val hasilSebelumnya = challenge.hasilSaya
        if (hasilSebelumnya != null && !hasilSebelumnya.bolehDikerjakanUlang) {
            _uiState.update {
                it.copy(
                    tampilkanDialogSubmit = false,
                    pesanFeedback = "Challenge ini tidak dapat dikerjakan ulang karena predikat Anda sudah memenuhi batas minimal B."
                )
            }
            return
        }

        if (!state.semuaSoalTerjawab) {
            _uiState.update {
                it.copy(
                    tampilkanDialogSubmit = false,
                    pesanFeedback = "Seluruh soal wajib dijawab sebelum dikirim."
                )
            }
            return
        }

        val daftarJawaban = challenge.soal.map { soal ->
            JawabanUser(
                idSoal = soal.idSoal,
                jawaban = state.jawabanDipilih[soal.idSoal].orEmpty()
            )
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, pesanFeedback = null) }
            try {
                val hasil = repositoryChallenge.submitChallenge(
                    id = challenge.idChallenge,
                    request = SubmitChallengeRequest(jawaban = daftarJawaban)
                )
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        tampilkanDialogSubmit = false,
                        hasilSubmitTerakhir = hasil,
                        isSubmitBerhasil = true,
                        pesanFeedback = "Jawaban berhasil dikirim dan dinilai."
                    )
                }
                // Segarkan daftar agar field hasilSaya langsung terbarui
                muatDaftarChallenge()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        tampilkanDialogSubmit = false,
                        pesanFeedback = e.message ?: "Gagal mengirim jawaban challenge."
                    )
                }
            }
        }
    }

    fun tutupModePengerjaan() {
        if (_uiState.value.isSubmitting) return
        soalLoadJob?.cancel()
        _uiState.update {
            it.copy(
                isModePengerjaan = false,
                isLoadingSoal = false,
                errorSoal = null,
                challengeAktif = null,
                indeksSoalAktif = 0,
                jawabanDipilih = emptyMap(),
                tampilkanDialogSubmit = false
            )
        }
    }

    fun resetStatusSubmit() {
        _uiState.update { it.copy(isSubmitBerhasil = false) }
    }

    fun bersihkanHasilSubmit() {
        _uiState.update { it.copy(hasilSubmitTerakhir = null, isSubmitBerhasil = false) }
    }

    fun bersihkanFeedback() {
        _uiState.update { it.copy(pesanFeedback = null) }
    }

    companion object {
        const val ARG_MODUL_ID = "modulId"
        const val ARG_CHALLENGE_ID = "challengeId"
        val VALID_PILIHAN = listOf("A", "B", "C", "D")
        private const val DEBOUNCE_SEARCH_MS = 350L
    }
}