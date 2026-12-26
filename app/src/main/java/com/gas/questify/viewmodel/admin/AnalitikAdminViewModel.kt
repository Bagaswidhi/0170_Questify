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

data class RingkasanStatistikUser(
    val totalPengguna: Int = 0,
    val totalAdmin: Int = 0,
    val totalDosen: Int = 0,
    val totalMahasiswa: Int = 0,
    val distribusiRole: Map<String, Int> = emptyMap(),
    val distribusiKelasMahasiswa: Map<String, Int> = emptyMap(),
    val penggunaTerbaru: List<DataUser> = emptyList()
)

sealed interface StatusAnalitikAdmin {
    data object Loading : StatusAnalitikAdmin
    data class Success(
        val ringkasan: RingkasanStatistikUser,
        val penggunaTersaring: List<DataUser>,
        val kelasTersedia: List<String>
    ) : StatusAnalitikAdmin
    data object Empty : StatusAnalitikAdmin
    data class Error(val pesan: String) : StatusAnalitikAdmin
}

data class AnalitikAdminUiState(
    val status: StatusAnalitikAdmin = StatusAnalitikAdmin.Loading,
    val isRefreshing: Boolean = false,
    val searchQuery: String = "",
    val selectedRole: String? = null,
    val selectedKelas: String? = null,
    val pesanFeedback: String? = null
)

class AnalitikAdminViewModel(
    private val repositoryUser: RepositoryUser
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnalitikAdminUiState())
    val uiState: StateFlow<AnalitikAdminUiState> = _uiState.asStateFlow()

    private var semuaUsers: List<DataUser> = emptyList()
    private var loadJob: Job? = null

    init {
        muatAnalitik()
    }

    fun muatAnalitik(isRefresh: Boolean = false) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val sedangTampilData = _uiState.value.status is StatusAnalitikAdmin.Success
            if (isRefresh && sedangTampilData) {
                _uiState.update { it.copy(isRefreshing = true) }
            } else {
                _uiState.update {
                    it.copy(status = StatusAnalitikAdmin.Loading, isRefreshing = false)
                }
            }

            try {
                semuaUsers = repositoryUser.getAllUsers()
                _uiState.update { it.copy(isRefreshing = false) }
                perbaruiStatusDariCache()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                val pesan = e.message ?: "Gagal memuat statistik pengguna."
                if (isRefresh && sedangTampilData) {
                    _uiState.update {
                        it.copy(isRefreshing = false, pesanFeedback = pesan)
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            status = StatusAnalitikAdmin.Error(pesan),
                            isRefreshing = false
                        )
                    }
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        if (_uiState.value.searchQuery == query) return
        _uiState.update { it.copy(searchQuery = query) }
        if (_uiState.value.status is StatusAnalitikAdmin.Success) {
            perbaruiStatusDariCache()
        }
    }

    fun onRoleFilterChange(role: String?) {
        val normalized = role?.uppercase()?.takeIf { it in KelolaUserViewModel.LIST_ROLE_VALID }
        if (_uiState.value.selectedRole == normalized) return
        // Filter kelas hanya relevan untuk MAHASISWA atau semua role
        val resetKelas = normalized != null && normalized != "MAHASISWA"
        _uiState.update {
            it.copy(
                selectedRole = normalized,
                selectedKelas = if (resetKelas) null else it.selectedKelas
            )
        }
        if (_uiState.value.status is StatusAnalitikAdmin.Success) {
            perbaruiStatusDariCache()
        }
    }

    fun onKelasFilterChange(kelas: String?) {
        val normalized = kelas?.trim()?.uppercase()?.takeIf { it.length == 1 && it[0] in 'A'..'Z' }
        if (_uiState.value.selectedKelas == normalized) return
        _uiState.update { it.copy(selectedKelas = normalized) }
        if (_uiState.value.status is StatusAnalitikAdmin.Success) {
            perbaruiStatusDariCache()
        }
    }

    fun resetFilter() {
        val state = _uiState.value
        if (state.searchQuery.isEmpty() && state.selectedRole == null && state.selectedKelas == null) {
            return
        }
        _uiState.update {
            it.copy(searchQuery = "", selectedRole = null, selectedKelas = null)
        }
        if (_uiState.value.status is StatusAnalitikAdmin.Success) {
            perbaruiStatusDariCache()
        }
    }

    fun bersihkanFeedback() {
        _uiState.update { it.copy(pesanFeedback = null) }
    }

    private fun perbaruiStatusDariCache() {
        if (semuaUsers.isEmpty()) {
            _uiState.update { it.copy(status = StatusAnalitikAdmin.Empty) }
            return
        }

        val state = _uiState.value
        val ringkasan = hitungRingkasan(semuaUsers)
        val kelasTersedia = ringkasan.distribusiKelasMahasiswa.keys.toList()
        val hasilFilter = terapkanFilter(
            users = semuaUsers,
            role = state.selectedRole,
            kelas = state.selectedKelas,
            searchQuery = state.searchQuery
        )

        _uiState.update {
            it.copy(
                status = StatusAnalitikAdmin.Success(
                    ringkasan = ringkasan,
                    penggunaTersaring = hasilFilter,
                    kelasTersedia = kelasTersedia
                )
            )
        }
    }

    private fun hitungRingkasan(users: List<DataUser>): RingkasanStatistikUser {
        val totalAdmin = users.count { it.role.equals("ADMIN", ignoreCase = true) }
        val totalDosen = users.count { it.role.equals("DOSEN", ignoreCase = true) }
        val totalMahasiswa = users.count { it.role.equals("MAHASISWA", ignoreCase = true) }

        val distribusiKelas = users
            .filter { it.role.equals("MAHASISWA", ignoreCase = true) && !it.kelas.isNullOrBlank() }
            .groupingBy { it.kelas!!.trim().uppercase() }
            .eachCount()
            .toSortedMap()

        return RingkasanStatistikUser(
            totalPengguna = users.size,
            totalAdmin = totalAdmin,
            totalDosen = totalDosen,
            totalMahasiswa = totalMahasiswa,
            distribusiRole = mapOf(
                "ADMIN" to totalAdmin,
                "DOSEN" to totalDosen,
                "MAHASISWA" to totalMahasiswa
            ),
            distribusiKelasMahasiswa = distribusiKelas,
            penggunaTerbaru = users.sortedByDescending { it.idAkun }.take(JUMLAH_TERBARU)
        )
    }

    private fun terapkanFilter(
        users: List<DataUser>,
        role: String?,
        kelas: String?,
        searchQuery: String
    ): List<DataUser> {
        val query = searchQuery.trim().lowercase()
        return users.filter { user ->
            val cocokRole = role == null || user.role.equals(role, ignoreCase = true)
            val cocokKelas = kelas == null ||
                    (user.role.equals("MAHASISWA", ignoreCase = true) &&
                            user.kelas?.trim()?.equals(kelas, ignoreCase = true) == true)
            val cocokSearch = query.isEmpty() ||
                    user.email.lowercase().contains(query) ||
                    user.namaLengkap.orEmpty().lowercase().contains(query) ||
                    user.nomorInduk.orEmpty().lowercase().contains(query)

            cocokRole && cocokKelas && cocokSearch
        }
    }

    companion object {
        private const val JUMLAH_TERBARU = 5
    }
}