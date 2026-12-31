package com.gas.questify.viewmodel.dosen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gas.questify.modeldata.DataChallenge
import com.gas.questify.modeldata.DataModul
import com.gas.questify.modeldata.DataProgressKelas
import com.gas.questify.repositori.RepositoryAnalitik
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

sealed interface StatusAnalitikDosen {
    data object Loading : StatusAnalitikDosen
    data class Success(val data: DataProgressKelas) : StatusAnalitikDosen
    data class Error(val pesan: String) : StatusAnalitikDosen
}

data class AnalitikDosenUiState(
    val status: StatusAnalitikDosen = StatusAnalitikDosen.Loading,
    val isRefreshing: Boolean = false,
    val searchQuery: String = "",
    val selectedModulId: Int? = null,
    val selectedChallengeId: Int? = null,
    val selectedKelas: String? = null,
    val selectedPredikat: String? = null,
    val kelasError: String? = null,
    val modulsTersedia: List<DataModul> = emptyList(),
    val challengesTersedia: List<DataChallenge> = emptyList(),
    val pesanFeedback: String? = null
) {
    val challengesTersaring: List<DataChallenge>
        get() = if (selectedModulId != null) {
            challengesTersedia.filter { it.idModul == selectedModulId }
        } else {
            challengesTersedia
        }

    val totalFilterAktif: Int
        get() = listOfNotNull(
            selectedModulId,
            selectedChallengeId,
            selectedKelas,
            selectedPredikat
        ).size + if (searchQuery.isNotBlank()) 1 else 0
}

class AnalitikDosenViewModel(
    private val repositoryAnalitik: RepositoryAnalitik,
    private val repositoryModul: RepositoryModul,
    private val repositoryChallenge: RepositoryChallenge
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnalitikDosenUiState())
    val uiState: StateFlow<AnalitikDosenUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var opsiDimuatUntukNidn: String? = null

    init {
        muatAnalitik()
    }

    /**
     * Panggil dari UI (mis. LaunchedEffect(session.nomorInduk)) agar dropdown
     * challenge hanya memuat challenge milik dosen yang sedang login.
     */
    fun muatOpsiFilter(nidnDosenAktif: String) {
        val cleanNidn = nidnDosenAktif.trim()
        if (cleanNidn.isEmpty() || opsiDimuatUntukNidn == cleanNidn) return
        opsiDimuatUntukNidn = cleanNidn

        viewModelScope.launch {
            try {
                // Modul tidak difilter NIDN agar challenge yang dibuat pada modul mana pun tetap muncul
                val moduls = repositoryModul.getAllModuls()
                val challenges = repositoryChallenge.getAllChallenges(nidn = cleanNidn)
                _uiState.update {
                    it.copy(
                        modulsTersedia = moduls,
                        challengesTersedia = challenges
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                opsiDimuatUntukNidn = null
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        if (_uiState.value.searchQuery == query) return
        _uiState.update { it.copy(searchQuery = query) }
        val debounceMs = if (query.isEmpty()) 0L else DEBOUNCE_SEARCH_MS
        muatAnalitik(debounceMs = debounceMs)
    }

    fun onModulFilterChange(idModul: Int?) {
        val normalized = idModul?.takeIf { it > 0 }
        val state = _uiState.value
        if (state.selectedModulId == normalized) return

        // Kosongkan filter challenge jika tidak lagi cocok dengan modul terpilih
        val challengeMasihCocok = state.selectedChallengeId?.let { idCh ->
            normalized == null ||
                    state.challengesTersedia.firstOrNull { it.idChallenge == idCh }?.idModul == normalized
        } ?: true

        _uiState.update {
            it.copy(
                selectedModulId = normalized,
                selectedChallengeId = if (challengeMasihCocok) it.selectedChallengeId else null
            )
        }
        muatAnalitik()
    }

    fun onChallengeFilterChange(idChallenge: Int?) {
        val normalized = idChallenge?.takeIf { it > 0 }
        if (_uiState.value.selectedChallengeId == normalized) return
        _uiState.update { it.copy(selectedChallengeId = normalized) }
        muatAnalitik()
    }

    fun onKelasFilterChange(rawKelas: String?) {
        if (rawKelas.isNullOrBlank()) {
            if (_uiState.value.selectedKelas == null && _uiState.value.kelasError == null) return
            _uiState.update { it.copy(selectedKelas = null, kelasError = null) }
            muatAnalitik()
            return
        }

        val clean = rawKelas.trim().uppercase()
        if (!KELAS_REGEX.matches(clean)) {
            _uiState.update {
                it.copy(kelasError = "Filter kelas hanya boleh berupa 1 huruf abjad (A-Z).")
            }
            return
        }

        if (_uiState.value.selectedKelas == clean && _uiState.value.kelasError == null) return
        _uiState.update { it.copy(selectedKelas = clean, kelasError = null) }
        muatAnalitik()
    }

    fun onPredikatFilterChange(predikat: String?) {
        val normalized = predikat?.trim()?.uppercase()?.takeIf { it in URUTAN_PREDIKAT }
        if (_uiState.value.selectedPredikat == normalized) return
        _uiState.update { it.copy(selectedPredikat = normalized) }
        muatAnalitik()
    }

    fun resetFilter() {
        val state = _uiState.value
        if (state.totalFilterAktif == 0 && state.kelasError == null) return
        _uiState.update {
            it.copy(
                searchQuery = "",
                selectedModulId = null,
                selectedChallengeId = null,
                selectedKelas = null,
                selectedPredikat = null,
                kelasError = null
            )
        }
        muatAnalitik()
    }

    fun muatAnalitik(debounceMs: Long = 0L, isRefresh: Boolean = false) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            if (debounceMs > 0L) delay(debounceMs)

            val sedangTampilData = _uiState.value.status is StatusAnalitikDosen.Success
            if (isRefresh && sedangTampilData) {
                _uiState.update { it.copy(isRefreshing = true) }
            } else {
                _uiState.update {
                    it.copy(status = StatusAnalitikDosen.Loading, isRefreshing = false)
                }
            }

            try {
                val stateSaatIni = _uiState.value
                val data = repositoryAnalitik.getClassProgress(
                    idChallenge = stateSaatIni.selectedChallengeId,
                    idModul = stateSaatIni.selectedModulId,
                    kelas = stateSaatIni.selectedKelas,
                    predikat = stateSaatIni.selectedPredikat,
                    search = stateSaatIni.searchQuery
                )
                _uiState.update {
                    it.copy(
                        status = StatusAnalitikDosen.Success(data),
                        isRefreshing = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                val pesan = e.message ?: "Gagal memuat dashboard progres mahasiswa.."
                if (isRefresh && sedangTampilData) {
                    _uiState.update {
                        it.copy(isRefreshing = false, pesanFeedback = pesan)
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            status = StatusAnalitikDosen.Error(pesan),
                            isRefreshing = false
                        )
                    }
                }
            }
        }
    }

    fun bersihkanFeedback() {
        _uiState.update { it.copy(pesanFeedback = null) }
    }

    companion object {
        val URUTAN_PREDIKAT = listOf("A", "AB", "B", "BC", "C", "D", "E")
        val LABEL_PREDIKAT = mapOf(
            "A" to "Excellent",
            "AB" to "Very good",
            "B" to "Good",
            "BC" to "Fair",
            "C" to "Satisfactory",
            "D" to "Passing",
            "E" to "Poor"
        )
        val RENTANG_PREDIKAT = mapOf(
            "A" to "≥ 80",
            "AB" to "75–80",
            "B" to "66–75",
            "BC" to "61–65",
            "C" to "50–60",
            "D" to "35–50",
            "E" to "< 35"
        )
        val DAFTAR_KELAS = ('A'..'F').map { it.toString() }
        private val KELAS_REGEX = Regex("^[A-F]$")
        private const val DEBOUNCE_SEARCH_MS = 350L
    }
}