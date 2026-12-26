package com.gas.questify.viewmodel.mahasiswa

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

sealed interface StatusModulMahasiswa {
    data object Loading : StatusModulMahasiswa
    data class Success(val moduls: List<DataModul>) : StatusModulMahasiswa
    data object Empty : StatusModulMahasiswa
    data class Error(val pesan: String) : StatusModulMahasiswa
}

data class ModulMahasiswaUiState(
    val status: StatusModulMahasiswa = StatusModulMahasiswa.Loading,
    val isRefreshing: Boolean = false,
    val searchQuery: String = "",
    val downloadedModulIds: Set<Int> = emptySet(),
    val pesanFeedback: String? = null
)

class ModulMahasiswaViewModel(
    private val repositoryModul: RepositoryModul
) : ViewModel() {

    private val _uiState = MutableStateFlow(ModulMahasiswaUiState())
    val uiState: StateFlow<ModulMahasiswaUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        muatDaftarModul()
    }

    fun onSearchQueryChange(query: String) {
        if (_uiState.value.searchQuery == query) return
        _uiState.update { it.copy(searchQuery = query) }
        val debounceMs = if (query.isEmpty()) 0L else DEBOUNCE_SEARCH_MS
        muatDaftarModul(debounceMs = debounceMs)
    }

    fun resetPencarian() {
        if (_uiState.value.searchQuery.isEmpty()) return
        _uiState.update { it.copy(searchQuery = "") }
        muatDaftarModul()
    }

    fun muatDaftarModul(debounceMs: Long = 0L, isRefresh: Boolean = false) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            if (debounceMs > 0L) delay(debounceMs)

            val sedangTampilData = _uiState.value.status is StatusModulMahasiswa.Success
            if (isRefresh && sedangTampilData) {
                _uiState.update { it.copy(isRefreshing = true) }
            } else {
                _uiState.update {
                    it.copy(status = StatusModulMahasiswa.Loading, isRefreshing = false)
                }
            }

            try {
                val hasil = repositoryModul.getAllModuls(search = _uiState.value.searchQuery)
                val downloadedIds = hitungStatusUnduhan(hasil)

                _uiState.update {
                    it.copy(
                        status = if (hasil.isEmpty()) {
                            StatusModulMahasiswa.Empty
                        } else {
                            StatusModulMahasiswa.Success(hasil)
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
                            status = StatusModulMahasiswa.Error(pesan),
                            isRefreshing = false
                        )
                    }
                }
            }
        }
    }

    fun segarkanStatusUnduhan() {
        val listSaatIni = (_uiState.value.status as? StatusModulMahasiswa.Success)?.moduls ?: return
        _uiState.update { it.copy(downloadedModulIds = hitungStatusUnduhan(listSaatIni)) }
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
    }
}