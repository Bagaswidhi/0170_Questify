package com.gas.questify.viewmodel.mahasiswa

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gas.questify.modeldata.DataModul
import com.gas.questify.modeldata.DataProgressMahasiswa
import com.gas.questify.modeldata.ItemProgresChallenge
import com.gas.questify.repositori.RepositoryAnalitik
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

sealed interface StatusHasilChallenge {
    data object Loading : StatusHasilChallenge
    data class Success(val data: DataProgressMahasiswa) : StatusHasilChallenge
    data class Error(val pesan: String) : StatusHasilChallenge
}

data class HasilChallengeUiState(
    val status: StatusHasilChallenge = StatusHasilChallenge.Loading,
    val isRefreshing: Boolean = false,
    val searchQuery: String = "",
    val selectedModulId: Int? = null,
    val modulsTersedia: List<DataModul> = emptyList(),
    val hasilTerpilih: ItemProgresChallenge? = null,
    val predikatTerpilih: String? = null,
    val pesanFeedback: String? = null
)

class HasilChallengeViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryAnalitik: RepositoryAnalitik,
    private val repositoryModul: RepositoryModul
) : ViewModel() {

    private val initialChallengeId: Int? =
        savedStateHandle.get<Int>(ARG_CHALLENGE_ID)?.takeIf { it > 0 }

    private val _uiState = MutableStateFlow(HasilChallengeUiState())
    val uiState: StateFlow<HasilChallengeUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var sudahSorotAwal = false

    init {
        muatDaftarModulFilter()
        muatProgres()
    }

    fun muatDaftarModulFilter() {
        viewModelScope.launch {
            try {
                val moduls = repositoryModul.getAllModuls()
                _uiState.update { it.copy(modulsTersedia = moduls) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Filter modul bersifat opsional; jangan blokir tampilan progres
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        if (_uiState.value.searchQuery == query) return
        _uiState.update { it.copy(searchQuery = query) }
        val debounceMs = if (query.isEmpty()) 0L else DEBOUNCE_SEARCH_MS
        muatProgres(debounceMs = debounceMs)
    }

    fun onModulFilterChange(idModul: Int?) {
        val normalized = idModul?.takeIf { it > 0 }
        if (_uiState.value.selectedModulId == normalized) return
        _uiState.update { it.copy(selectedModulId = normalized) }
        muatProgres()
    }

    fun resetFilter() {
        val state = _uiState.value
        if (state.searchQuery.isEmpty() && state.selectedModulId == null) return
        _uiState.update { it.copy(searchQuery = "", selectedModulId = null) }
        muatProgres()
    }

    fun muatProgres(debounceMs: Long = 0L, isRefresh: Boolean = false) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            if (debounceMs > 0L) delay(debounceMs)

            val sedangTampilData = _uiState.value.status is StatusHasilChallenge.Success
            if (isRefresh && sedangTampilData) {
                _uiState.update { it.copy(isRefreshing = true) }
            } else {
                _uiState.update {
                    it.copy(status = StatusHasilChallenge.Loading, isRefreshing = false)
                }
            }

            try {
                val stateSaatIni = _uiState.value
                val data = repositoryAnalitik.getMyProgress(
                    idModul = stateSaatIni.selectedModulId,
                    search = stateSaatIni.searchQuery
                )

                val sorotanBaru = if (!sudahSorotAwal && initialChallengeId != null) {
                    sudahSorotAwal = true
                    data.riwayat.firstOrNull { it.idChallenge == initialChallengeId }
                } else {
                    stateSaatIni.hasilTerpilih
                }

                _uiState.update {
                    it.copy(
                        status = StatusHasilChallenge.Success(data),
                        hasilTerpilih = sorotanBaru,
                        isRefreshing = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                val pesan = e.message ?: "Gagal memuat riwayat nilai pribadi."
                if (isRefresh && sedangTampilData) {
                    _uiState.update {
                        it.copy(isRefreshing = false, pesanFeedback = pesan)
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            status = StatusHasilChallenge.Error(pesan),
                            isRefreshing = false
                        )
                    }
                }
            }
        }
    }

    fun pilihHasil(item: ItemProgresChallenge?) {
        _uiState.update { it.copy(hasilTerpilih = item) }
    }

    fun tutupDetailHasil() {
        _uiState.update { it.copy(hasilTerpilih = null) }
    }

    fun pilihPredikat(predikat: String) {
        val normalized = predikat.trim().uppercase()
        if (normalized !in URUTAN_PREDIKAT) return
        _uiState.update { it.copy(predikatTerpilih = normalized) }
    }

    fun tutupDialogPredikat() {
        _uiState.update { it.copy(predikatTerpilih = null) }
    }

    fun bukaDetailDariPredikat(item: ItemProgresChallenge) {
        _uiState.update {
            it.copy(
                predikatTerpilih = null,
                hasilTerpilih = item
            )
        }
    }

    fun bersihkanFeedback() {
        _uiState.update { it.copy(pesanFeedback = null) }
    }

    companion object {
        const val ARG_CHALLENGE_ID = "challengeId"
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
        private const val DEBOUNCE_SEARCH_MS = 350L
    }
}