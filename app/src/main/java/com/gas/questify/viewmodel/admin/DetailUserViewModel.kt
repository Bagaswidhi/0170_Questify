package com.gas.questify.viewmodel.admin

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gas.questify.modeldata.DataUser
import com.gas.questify.repositori.RepositoryUser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface StatusDetailUser {
    data object Loading : StatusDetailUser
    data class Success(val user: DataUser) : StatusDetailUser
    data class Error(val pesan: String) : StatusDetailUser
}

data class DetailUserUiState(
    val status: StatusDetailUser = StatusDetailUser.Loading,
    val isRefreshing: Boolean = false,
    val tampilkanDialogHapus: Boolean = false,
    val isDeleting: Boolean = false,
    val isHapusBerhasil: Boolean = false,
    val pesanFeedback: String? = null
)

class DetailUserViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryUser: RepositoryUser
) : ViewModel() {

    private val userId: Int? = savedStateHandle.get<Int>(ARG_USER_ID)?.takeIf { it > 0 }

    private val _uiState = MutableStateFlow(DetailUserUiState())
    val uiState: StateFlow<DetailUserUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        muatDetail()
    }

    fun muatDetail(isRefresh: Boolean = false) {
        val targetId = userId
        if (targetId == null) {
            _uiState.update {
                it.copy(
                    status = StatusDetailUser.Error("ID pengguna tidak valid."),
                    isRefreshing = false
                )
            }
            return
        }

        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val sedangTampilData = _uiState.value.status is StatusDetailUser.Success
            if (isRefresh && sedangTampilData) {
                _uiState.update { it.copy(isRefreshing = true) }
            } else {
                _uiState.update {
                    it.copy(status = StatusDetailUser.Loading, isRefreshing = false)
                }
            }

            try {
                val user = repositoryUser.getUserById(targetId)
                _uiState.update {
                    it.copy(
                        status = StatusDetailUser.Success(user),
                        isRefreshing = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                val pesan = e.message ?: "Gagal memuat detail pengguna."
                if (isRefresh && sedangTampilData) {
                    _uiState.update {
                        it.copy(isRefreshing = false, pesanFeedback = pesan)
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            status = StatusDetailUser.Error(pesan),
                            isRefreshing = false
                        )
                    }
                }
            }
        }
    }

    fun konfirmasiHapus(idAkunAktif: Int) {
        val userSaatIni = (_uiState.value.status as? StatusDetailUser.Success)?.user ?: return
        if (userSaatIni.idAkun == idAkunAktif) {
            _uiState.update { it.copy(pesanFeedback = PESAN_BLOKIR_HAPUS_SENDIRI) }
            return
        }
        _uiState.update { it.copy(tampilkanDialogHapus = true) }
    }

    fun batalHapus() {
        if (_uiState.value.isDeleting) return
        _uiState.update { it.copy(tampilkanDialogHapus = false) }
    }

    fun eksekusiHapus(idAkunAktif: Int) {
        val targetId = userId ?: return
        if (_uiState.value.isDeleting) return

        if (targetId == idAkunAktif) {
            _uiState.update {
                it.copy(
                    tampilkanDialogHapus = false,
                    pesanFeedback = PESAN_BLOKIR_HAPUS_SENDIRI
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true) }
            try {
                val pesan = repositoryUser.deleteUser(targetId)
                _uiState.update {
                    it.copy(
                        isDeleting = false,
                        tampilkanDialogHapus = false,
                        isHapusBerhasil = true,
                        pesanFeedback = pesan.ifBlank { "Data pengguna berhasil dihapus." }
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
                        pesanFeedback = e.message ?: "Gagal menghapus data pengguna."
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
        const val ARG_USER_ID = "userId"
        private const val PESAN_BLOKIR_HAPUS_SENDIRI =
            "Anda tidak dapat menghapus akun Anda sendiri yang sedang aktif digunakan."
    }
}