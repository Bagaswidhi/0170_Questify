package com.gas.questify.viewmodel.admin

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

data class StatistikUserAdmin(
    val totalUser: Int = 0,
    val totalAdmin: Int = 0,
    val totalDosen: Int = 0,
    val totalMahasiswa: Int = 0
)

sealed interface StatusHomeAdmin {
    data object Loading : StatusHomeAdmin
    data class Success(
        val statistik: StatistikUserAdmin,
        val userTerbaru: List<DataUser>
    ) : StatusHomeAdmin
    data class Error(val pesan: String) : StatusHomeAdmin
}

data class HomeAdminUiState(
    val status: StatusHomeAdmin = StatusHomeAdmin.Loading,
    val isRefreshing: Boolean = false,
    val pesanErrorRefresh: String? = null
)

class HomeAdminViewModel(
    private val repositoryUser: RepositoryUser
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeAdminUiState())
    val uiState: StateFlow<HomeAdminUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        muatRingkasan()
    }

    fun muatRingkasan(isRefresh: Boolean = false) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val sedangTampilData = _uiState.value.status is StatusHomeAdmin.Success
            if (isRefresh && sedangTampilData) {
                _uiState.update { it.copy(isRefreshing = true, pesanErrorRefresh = null) }
            } else {
                _uiState.update {
                    it.copy(
                        status = StatusHomeAdmin.Loading,
                        isRefreshing = false,
                        pesanErrorRefresh = null
                    )
                }
            }

            try {
                val semuaUser = repositoryUser.getAllUsers()
                val statistik = StatistikUserAdmin(
                    totalUser = semuaUser.size,
                    totalAdmin = semuaUser.count { it.role.equals("ADMIN", ignoreCase = true) },
                    totalDosen = semuaUser.count { it.role.equals("DOSEN", ignoreCase = true) },
                    totalMahasiswa = semuaUser.count { it.role.equals("MAHASISWA", ignoreCase = true) }
                )
                val userTerbaru = semuaUser
                    .sortedByDescending { it.idAkun }
                    .take(JUMLAH_USER_TERBARU)

                _uiState.update {
                    it.copy(
                        status = StatusHomeAdmin.Success(
                            statistik = statistik,
                            userTerbaru = userTerbaru
                        ),
                        isRefreshing = false,
                        pesanErrorRefresh = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                val pesan = e.message ?: "Gagal memuat ringkasan pengguna."
                if (isRefresh && sedangTampilData) {
                    _uiState.update {
                        it.copy(isRefreshing = false, pesanErrorRefresh = pesan)
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            status = StatusHomeAdmin.Error(pesan),
                            isRefreshing = false
                        )
                    }
                }
            }
        }
    }

    fun bersihkanErrorRefresh() {
        _uiState.update { it.copy(pesanErrorRefresh = null) }
    }

    companion object {
        private const val JUMLAH_USER_TERBARU = 5
    }
}