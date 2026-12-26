package com.gas.questify.viewmodel.dosen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gas.questify.modeldata.DataModul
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

sealed interface StatusKelolaModul {
    data object Loading : StatusKelolaModul
    data class Success(val moduls: List<DataModul>) : StatusKelolaModul
    data object Empty : StatusKelolaModul
    data class Error(val pesan: String) : StatusKelolaModul
}

data class KelolaModulUiState(
    val status: StatusKelolaModul = StatusKelolaModul.Loading,
    val isRefreshing: Boolean = false,
    val searchQuery: String = "",
    val hanyaModulSaya: Boolean = false,
    val downloadedModulIds: Set<Int> = emptySet(),
    val modulUntukDihapus: DataModul? = null,
    val isDeleting: Boolean = false,
    val pesanFeedback: String? = null
)

class KelolaModulViewModel(
    private val repositoryModul: RepositoryModul
) : ViewModel() {

    private val _uiState = MutableStateFlow(KelolaModulUiState())
    val uiState: StateFlow<KelolaModulUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var nidnFilterAktif: String? = null

    init {
        muatDaftarModul()
    }

    fun onSearchQueryChange(query: String) {
        if (_uiState.value.searchQuery == query) return
        _uiState.update { it.copy(searchQuery = query) }
        val debounceMs = if (query.isEmpty()) 0L else DEBOUNCE_SEARCH_MS
        muatDaftarModul(debounceMs = debounceMs)
    }

    fun onFilterModulSayaChange(aktif: Boolean, nidnDosenAktif: String) {
        if (aktif && nidnDosenAktif.isBlank()) {
            _uiState.update {
                it.copy(pesanFeedback = "NIDN dosen tidak ditemukan pada sesi aktif.")
            }
            return
        }
        val nidnBaru = if (aktif) nidnDosenAktif.trim() else null
        if (_uiState.value.hanyaModulSaya == aktif && nidnFilterAktif == nidnBaru) return

        nidnFilterAktif = nidnBaru
        _uiState.update { it.copy(hanyaModulSaya = aktif) }
        muatDaftarModul()
    }

    fun resetFilter() {
        if (_uiState.value.searchQuery.isEmpty() && !_uiState.value.hanyaModulSaya) return
        nidnFilterAktif = null
        _uiState.update { it.copy(searchQuery = "", hanyaModulSaya = false) }
        muatDaftarModul()
    }

    fun muatDaftarModul(debounceMs: Long = 0L, isRefresh: Boolean = false) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            if (debounceMs > 0L) delay(debounceMs)

            val sedangTampilData = _uiState.value.status is StatusKelolaModul.Success
            if (isRefresh && sedangTampilData) {
                _uiState.update { it.copy(isRefreshing = true) }
            } else {
                _uiState.update {
                    it.copy(status = StatusKelolaModul.Loading, isRefreshing = false)
                }
            }

            try {
                val stateSaatIni = _uiState.value
                val hasil = repositoryModul.getAllModuls(
                    search = stateSaatIni.searchQuery,
                    nidn = if (stateSaatIni.hanyaModulSaya) nidnFilterAktif else null
                )
                val downloadedIds = hitungStatusUnduhan(hasil)

                _uiState.update {
                    it.copy(
                        status = if (hasil.isEmpty()) {
                            StatusKelolaModul.Empty
                        } else {
                            StatusKelolaModul.Success(hasil)
                        },
                        downloadedModulIds = downloadedIds,
                        isRefreshing = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                val pesan = e.message ?: "Gagal memuat daftar modul."
                if (isRefresh && sedangTampilData) {
                    _uiState.update {
                        it.copy(isRefreshing = false, pesanFeedback = pesan)
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            status = StatusKelolaModul.Error(pesan),
                            isRefreshing = false
                        )
                    }
                }
            }
        }
    }

    fun segarkanStatusUnduhan() {
        val listSaatIni = (_uiState.value.status as? StatusKelolaModul.Success)?.moduls ?: return
        _uiState.update { it.copy(downloadedModulIds = hitungStatusUnduhan(listSaatIni)) }
    }

    fun konfirmasiHapusModul(modul: DataModul, nidnDosenAktif: String) {
        if (nidnDosenAktif.isBlank() || modul.nidn != nidnDosenAktif) {
            _uiState.update { it.copy(pesanFeedback = PESAN_BLOKIR_BUKAN_PEMILIK) }
            return
        }
        _uiState.update { it.copy(modulUntukDihapus = modul) }
    }

    fun batalHapusModul() {
        if (_uiState.value.isDeleting) return
        _uiState.update { it.copy(modulUntukDihapus = null) }
    }

    fun eksekusiHapusModul(nidnDosenAktif: String) {
        val target = _uiState.value.modulUntukDihapus ?: return
        if (_uiState.value.isDeleting) return

        if (nidnDosenAktif.isBlank() || target.nidn != nidnDosenAktif) {
            _uiState.update {
                it.copy(
                    modulUntukDihapus = null,
                    pesanFeedback = PESAN_BLOKIR_BUKAN_PEMILIK
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true) }
            try {
                val pesan = repositoryModul.deleteModul(target.idModul)
                _uiState.update {
                    it.copy(
                        isDeleting = false,
                        modulUntukDihapus = null,
                        pesanFeedback = pesan.ifBlank { "Modul berhasil dihapus." }
                    )
                }
                muatDaftarModul()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                _uiState.update {
                    it.copy(
                        isDeleting = false,
                        modulUntukDihapus = null,
                        pesanFeedback = e.message ?: "Gagal menghapus modul."
                    )
                }
            }
        }
    }

    fun bersihkanFeedback() {
        _uiState.update { it.copy(pesanFeedback = null) }
    }

    private fun hitungStatusUnduhan(moduls: List<DataModul>): Set<Int> =
        moduls
            .filter { repositoryModul.isModulDownloaded(it) }
            .map { it.idModul }
            .toSet()

    companion object {
        private const val DEBOUNCE_SEARCH_MS = 350L
        private const val PESAN_BLOKIR_BUKAN_PEMILIK =
            "Anda hanya dapat menghapus modul milik Anda sendiri."
    }
}