package com.gas.questify.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gas.questify.modeldata.DataModul
import com.gas.questify.repositori.RepositoryModul
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

sealed interface StatusDetailModul {
    data object Loading : StatusDetailModul
    data class Success(val modul: DataModul) : StatusDetailModul
    data class Error(val pesan: String) : StatusDetailModul
}

data class DetailModulUiState(
    val status: StatusDetailModul = StatusDetailModul.Loading,
    val isRefreshing: Boolean = false,
    val localFile: File? = null,
    val isDownloading: Boolean = false,
    val tampilkanDialogHapus: Boolean = false,
    val isDeleting: Boolean = false,
    val isHapusBerhasil: Boolean = false,
    val pesanFeedback: String? = null
) {
    val isTersimpanLuring: Boolean
        get() = localFile != null
}

class DetailModulViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryModul: RepositoryModul
) : ViewModel() {

    private val modulId: Int? = savedStateHandle.get<Int>(ARG_MODUL_ID)?.takeIf { it > 0 }

    private val _uiState = MutableStateFlow(DetailModulUiState())
    val uiState: StateFlow<DetailModulUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        muatDetail()
    }

    fun muatDetail(isRefresh: Boolean = false) {
        val targetId = modulId
        if (targetId == null) {
            _uiState.update {
                it.copy(
                    status = StatusDetailModul.Error("ID modul tidak valid."),
                    isRefreshing = false
                )
            }
            return
        }

        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val sedangTampilData = _uiState.value.status is StatusDetailModul.Success
            if (isRefresh && sedangTampilData) {
                _uiState.update { it.copy(isRefreshing = true) }
            } else {
                _uiState.update {
                    it.copy(status = StatusDetailModul.Loading, isRefreshing = false)
                }
            }

            try {
                val modul = repositoryModul.getModulById(targetId)
                val fileLokal = repositoryModul.getLocalModulFile(modul)
                _uiState.update {
                    it.copy(
                        status = StatusDetailModul.Success(modul),
                        localFile = fileLokal,
                        isRefreshing = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                val pesan = e.message ?: "Gagal memuat detail modul."
                if (isRefresh && sedangTampilData) {
                    _uiState.update {
                        it.copy(isRefreshing = false, pesanFeedback = pesan)
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            status = StatusDetailModul.Error(pesan),
                            isRefreshing = false
                        )
                    }
                }
            }
        }
    }

    fun segarkanStatusFileLokal() {
        val modul = (_uiState.value.status as? StatusDetailModul.Success)?.modul ?: return
        _uiState.update { it.copy(localFile = repositoryModul.getLocalModulFile(modul)) }
    }

    fun unduhModul() {
        val modul = (_uiState.value.status as? StatusDetailModul.Success)?.modul ?: return
        if (_uiState.value.isDownloading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isDownloading = true, pesanFeedback = null) }
            try {
                val file = repositoryModul.downloadModulToLocal(modul)
                _uiState.update {
                    it.copy(
                        isDownloading = false,
                        localFile = file,
                        pesanFeedback = "Modul berhasil diunduh untuk dibaca luring."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                _uiState.update {
                    it.copy(
                        isDownloading = false,
                        pesanFeedback = e.message ?: "Gagal mengunduh berkas PDF modul."
                    )
                }
            }
        }
    }

    fun hapusFileLokal() {
        val modul = (_uiState.value.status as? StatusDetailModul.Success)?.modul ?: return
        repositoryModul.deleteLocalModulFile(modul.idModul)
        _uiState.update {
            it.copy(
                localFile = null,
                pesanFeedback = "Salinan PDF luring berhasil dihapus."
            )
        }
    }

    fun konfirmasiHapus(nidnDosenAktif: String) {
        val modul = (_uiState.value.status as? StatusDetailModul.Success)?.modul ?: return
        if (nidnDosenAktif.isBlank() || modul.nidn != nidnDosenAktif) {
            _uiState.update { it.copy(pesanFeedback = PESAN_BLOKIR_BUKAN_PEMILIK) }
            return
        }
        _uiState.update { it.copy(tampilkanDialogHapus = true) }
    }

    fun batalHapus() {
        if (_uiState.value.isDeleting) return
        _uiState.update { it.copy(tampilkanDialogHapus = false) }
    }

    fun eksekusiHapus(nidnDosenAktif: String) {
        val targetId = modulId ?: return
        val modul = (_uiState.value.status as? StatusDetailModul.Success)?.modul ?: return
        if (_uiState.value.isDeleting) return

        if (nidnDosenAktif.isBlank() || modul.nidn != nidnDosenAktif) {
            _uiState.update {
                it.copy(
                    tampilkanDialogHapus = false,
                    pesanFeedback = PESAN_BLOKIR_BUKAN_PEMILIK
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true) }
            try {
                val pesan = repositoryModul.deleteModul(targetId)
                _uiState.update {
                    it.copy(
                        isDeleting = false,
                        tampilkanDialogHapus = false,
                        localFile = null,
                        isHapusBerhasil = true,
                        pesanFeedback = pesan.ifBlank { "Modul berhasil dihapus." }
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                _uiState.update {
                    it.copy(
                        isDeleting = false,
                        tampilkanDialogHapus = false,
                        pesanFeedback = e.message ?: "Gagal menghapus modul."
                    )
                }
            }
        }
    }

    fun bersihkanFeedback() {
        _uiState.update { it.copy(pesanFeedback = null) }
    }

    fun resetStatusHapus() {
        _uiState.update { it.copy(isHapusBerhasil = false, pesanFeedback = null) }
    }

    companion object {
        const val ARG_MODUL_ID = "modulId"
        private const val PESAN_BLOKIR_BUKAN_PEMILIK =
            "Anda hanya dapat menghapus modul milik Anda sendiri."
    }
}