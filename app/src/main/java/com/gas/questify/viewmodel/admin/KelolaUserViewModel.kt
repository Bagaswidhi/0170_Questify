package com.gas.questify.viewmodel.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gas.questify.modeldata.DataUser
import com.gas.questify.modeldata.HasilImportUserCsv
import com.gas.questify.repositori.RepositoryUser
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
import okhttp3.MultipartBody

sealed interface StatusKelolaUser {
    data object Loading : StatusKelolaUser
    data class Success(val users: List<DataUser>) : StatusKelolaUser
    data object Empty : StatusKelolaUser
    data class Error(val pesan: String) : StatusKelolaUser
}

data class KelolaUserUiState(
    val status: StatusKelolaUser = StatusKelolaUser.Loading,
    val searchQuery: String = "",
    val selectedRole: String? = null, // null = Semua, atau "ADMIN", "DOSEN", "MAHASISWA"
    val userUntukDihapus: DataUser? = null,
    val isDeleting: Boolean = false,
    val isImportingCsv: Boolean = false,
    val hasilImportCsv: HasilImportUserCsv? = null,
    val pesanHasilImportCsv: String? = null,
    val pesanFeedback: String? = null
)

class KelolaUserViewModel(
    private val repositoryUser: RepositoryUser
) : ViewModel() {

    private val _uiState = MutableStateFlow(KelolaUserUiState())
    val uiState: StateFlow<KelolaUserUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        muatDaftarUser()
    }

    fun onSearchQueryChange(query: String) {
        if (_uiState.value.searchQuery == query) return
        _uiState.update { it.copy(searchQuery = query) }
        val debounceMs = if (query.isEmpty()) 0L else DEBOUNCE_SEARCH_MS
        muatDaftarUser(debounceMs = debounceMs)
    }

    fun onRoleFilterChange(role: String?) {
        val normalized = role?.uppercase()?.takeIf { it in LIST_ROLE_VALID }
        if (_uiState.value.selectedRole == normalized) return
        _uiState.update { it.copy(selectedRole = normalized) }
        muatDaftarUser()
    }

    fun resetFilter() {
        if (_uiState.value.searchQuery.isEmpty() && _uiState.value.selectedRole == null) return
        _uiState.update { it.copy(searchQuery = "", selectedRole = null) }
        muatDaftarUser()
    }

    fun muatDaftarUser(debounceMs: Long = 0L) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            if (debounceMs > 0L) delay(debounceMs)
            _uiState.update { it.copy(status = StatusKelolaUser.Loading) }
            try {
                val stateSaatIni = _uiState.value
                val hasil = repositoryUser.getAllUsers(
                    search = stateSaatIni.searchQuery,
                    role = stateSaatIni.selectedRole
                )
                _uiState.update {
                    it.copy(
                        status = if (hasil.isEmpty()) {
                            StatusKelolaUser.Empty
                        } else {
                            StatusKelolaUser.Success(hasil)
                        }
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                _uiState.update {
                    it.copy(
                        status = StatusKelolaUser.Error(
                            e.message ?: "Gagal memuat daftar pengguna."
                        )
                    )
                }
            }
        }
    }

    fun importUsersCsv(filePart: MultipartBody.Part) {
        if (_uiState.value.isImportingCsv) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isImportingCsv = true,
                    hasilImportCsv = null,
                    pesanHasilImportCsv = null
                )
            }
            try {
                val response = repositoryUser.importUsersCsv(filePart)
                val hasil = response.data
                    ?: throw Exception(
                        response.message.ifBlank { "Respons hasil impor CSV tidak valid." }
                    )

                _uiState.update {
                    it.copy(
                        isImportingCsv = false,
                        hasilImportCsv = hasil,
                        pesanHasilImportCsv = response.message.takeIf { msg -> msg.isNotBlank() }
                    )
                }

                if (hasil.berhasil > 0) {
                    muatDaftarUser()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                _uiState.update {
                    it.copy(
                        isImportingCsv = false,
                        pesanFeedback = e.message ?: "Gagal mengimpor file CSV."
                    )
                }
            }
        }
    }

    fun tutupHasilImportCsv() {
        _uiState.update {
            it.copy(hasilImportCsv = null, pesanHasilImportCsv = null)
        }
    }

    fun tampilkanFeedback(pesan: String) {
        _uiState.update { it.copy(pesanFeedback = pesan) }
    }

    fun konfirmasiHapusUser(user: DataUser, idAkunAktif: Int) {
        if (user.idAkun == idAkunAktif) {
            _uiState.update {
                it.copy(pesanFeedback = PESAN_BLOKIR_HAPUS_SENDIRI)
            }
            return
        }
        _uiState.update { it.copy(userUntukDihapus = user) }
    }

    fun batalHapusUser() {
        if (_uiState.value.isDeleting) return
        _uiState.update { it.copy(userUntukDihapus = null) }
    }

    fun eksekusiHapusUser(idAkunAktif: Int) {
        val target = _uiState.value.userUntukDihapus ?: return
        if (_uiState.value.isDeleting) return

        if (target.idAkun == idAkunAktif) {
            _uiState.update {
                it.copy(
                    userUntukDihapus = null,
                    pesanFeedback = PESAN_BLOKIR_HAPUS_SENDIRI
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true) }
            try {
                val pesan = repositoryUser.deleteUser(target.idAkun)
                _uiState.update {
                    it.copy(
                        isDeleting = false,
                        userUntukDihapus = null,
                        pesanFeedback = pesan.ifBlank { "Data pengguna berhasil dihapus." }
                    )
                }
                muatDaftarUser()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                _uiState.update {
                    it.copy(
                        isDeleting = false,
                        userUntukDihapus = null,
                        pesanFeedback = e.message ?: "Gagal menghapus data pengguna."
                    )
                }
            }
        }
    }

    fun bersihkanFeedback() {
        _uiState.update { it.copy(pesanFeedback = null) }
    }

    companion object {
        val LIST_ROLE_VALID = listOf("ADMIN", "DOSEN", "MAHASISWA")
        private const val DEBOUNCE_SEARCH_MS = 350L
        private const val PESAN_BLOKIR_HAPUS_SENDIRI =
            "Anda tidak dapat menghapus akun Anda sendiri yang sedang aktif digunakan."
    }
}