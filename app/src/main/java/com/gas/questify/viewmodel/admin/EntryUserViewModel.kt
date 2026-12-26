package com.gas.questify.viewmodel.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gas.questify.modeldata.UserRequest
import com.gas.questify.repositori.RepositoryUser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EntryUserError(
    val email: String? = null,
    val password: String? = null,
    val role: String? = null,
    val nip: String? = null,
    val namaTu: String? = null,
    val nidn: String? = null,
    val namaDosen: String? = null,
    val nim: String? = null,
    val namaMhs: String? = null,
    val kelas: String? = null
) {
    val adaError: Boolean
        get() = listOf(
            email, password, role,
            nip, namaTu, nidn, namaDosen, nim, namaMhs, kelas
        ).any { it != null }
}

data class EntryUserUiState(
    val email: String = "",
    val password: String = "",
    val role: String = "MAHASISWA",

    val nip: String = "",
    val namaTu: String = "",
    val nidn: String = "",
    val namaDosen: String = "",
    val nim: String = "",
    val namaMhs: String = "",
    val kelas: String = "",

    val fieldError: EntryUserError = EntryUserError(),
    val isSubmitting: Boolean = false,
    val pesanErrorApi: String? = null,
    val pesanSukses: String? = null,
    val isSimpanBerhasil: Boolean = false
)

class EntryUserViewModel(
    private val repositoryUser: RepositoryUser
) : ViewModel() {

    private val _uiState = MutableStateFlow(EntryUserUiState())
    val uiState: StateFlow<EntryUserUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update {
            it.copy(
                email = value,
                fieldError = it.fieldError.copy(email = null),
                pesanErrorApi = null
            )
        }
    }

    fun onPasswordChange(value: String) {
        _uiState.update {
            it.copy(
                password = value,
                fieldError = it.fieldError.copy(password = null),
                pesanErrorApi = null
            )
        }
    }

    fun onRoleChange(roleBaru: String) {
        val normalized = roleBaru.uppercase()
        _uiState.update {
            it.copy(
                role = normalized,
                fieldError = it.fieldError.copy(
                    role = null,
                    nip = null,
                    namaTu = null,
                    nidn = null,
                    namaDosen = null,
                    nim = null,
                    namaMhs = null,
                    kelas = null
                ),
                pesanErrorApi = null
            )
        }
    }

    fun onNipChange(value: String) {
        _uiState.update {
            it.copy(nip = value, fieldError = it.fieldError.copy(nip = null), pesanErrorApi = null)
        }
    }

    fun onNamaTuChange(value: String) {
        _uiState.update {
            it.copy(namaTu = value, fieldError = it.fieldError.copy(namaTu = null), pesanErrorApi = null)
        }
    }

    fun onNidnChange(value: String) {
        _uiState.update {
            it.copy(nidn = value, fieldError = it.fieldError.copy(nidn = null), pesanErrorApi = null)
        }
    }

    fun onNamaDosenChange(value: String) {
        _uiState.update {
            it.copy(namaDosen = value, fieldError = it.fieldError.copy(namaDosen = null), pesanErrorApi = null)
        }
    }

    fun onNimChange(value: String) {
        _uiState.update {
            it.copy(nim = value, fieldError = it.fieldError.copy(nim = null), pesanErrorApi = null)
        }
    }

    fun onNamaMhsChange(value: String) {
        _uiState.update {
            it.copy(namaMhs = value, fieldError = it.fieldError.copy(namaMhs = null), pesanErrorApi = null)
        }
    }

    fun onKelasChange(value: String) {
        _uiState.update {
            it.copy(kelas = value, fieldError = it.fieldError.copy(kelas = null), pesanErrorApi = null)
        }
    }

    fun simpan() {
        val state = _uiState.value
        if (state.isSubmitting) return

        val hasilValidasi = validasiForm(state)
        if (hasilValidasi.adaError) {
            _uiState.update { it.copy(fieldError = hasilValidasi) }
            return
        }

        val request = buatRequest(state)

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, pesanErrorApi = null) }
            try {
                repositoryUser.createUser(request)
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        pesanSukses = "Data pengguna berhasil ditambahkan.",
                        isSimpanBerhasil = true
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        pesanErrorApi = e.message ?: "Gagal menambahkan data pengguna."
                    )
                }
            }
        }
    }

    fun bersihkanPesanErrorApi() {
        _uiState.update { it.copy(pesanErrorApi = null) }
    }

    fun resetStatusSimpan() {
        _uiState.update { it.copy(isSimpanBerhasil = false, pesanSukses = null) }
    }

    private fun validasiForm(state: EntryUserUiState): EntryUserError {
        val emailTrim = state.email.trim().lowercase()
        val emailErr = when {
            emailTrim.isEmpty() -> "Email wajib diisi."
            emailTrim.length > MAX_EMAIL_LENGTH -> "Email maksimal $MAX_EMAIL_LENGTH karakter."
            !EMAIL_REGEX.matches(emailTrim) -> "Format email tidak valid."
            else -> null
        }

        val passwordErr = when {
            state.password.isEmpty() -> "Password wajib diisi."
            state.password.isBlank() -> "Password tidak boleh hanya spasi."
            state.password.length < MIN_PASSWORD_LENGTH ->
                "Password minimal $MIN_PASSWORD_LENGTH karakter."
            else -> null
        }

        val roleErr = if (state.role !in KelolaUserViewModel.LIST_ROLE_VALID) {
            "Pilih peran yang valid (ADMIN, DOSEN, atau MAHASISWA)."
        } else {
            null
        }

        return when (state.role) {
            "ADMIN" -> EntryUserError(
                email = emailErr,
                password = passwordErr,
                role = roleErr,
                nip = validasiNomorInduk(state.nip, "NIP", MAX_NIP_LENGTH),
                namaTu = validasiNama(state.namaTu, "Nama TU / Admin")
            )
            "DOSEN" -> EntryUserError(
                email = emailErr,
                password = passwordErr,
                role = roleErr,
                nidn = validasiNomorInduk(state.nidn, "NIDN", MAX_NIDN_LENGTH),
                namaDosen = validasiNama(state.namaDosen, "Nama dosen")
            )
            "MAHASISWA" -> EntryUserError(
                email = emailErr,
                password = passwordErr,
                role = roleErr,
                nim = validasiNomorInduk(state.nim, "NIM", MAX_NIM_LENGTH),
                namaMhs = validasiNama(state.namaMhs, "Nama mahasiswa"),
                kelas = validasiKelas(state.kelas)
            )
            else -> EntryUserError(email = emailErr, password = passwordErr, role = roleErr)
        }
    }

    private fun validasiNomorInduk(raw: String, label: String, maxDigit: Int): String? {
        val clean = raw.trim()
        return when {
            clean.isEmpty() -> "$label wajib diisi."
            !ANGKA_REGEX.matches(clean) -> "$label hanya boleh berisi angka."
            clean.length > maxDigit -> "$label maksimal $maxDigit digit."
            else -> null
        }
    }

    private fun validasiNama(raw: String, label: String): String? {
        val clean = raw.trim()
        return when {
            clean.isEmpty() -> "$label wajib diisi."
            clean.length > MAX_NAMA_LENGTH -> "$label maksimal $MAX_NAMA_LENGTH karakter."
            !NAMA_REGEX.matches(clean) ->
                "$label hanya boleh berisi huruf dan spasi tunggal (tanpa angka/simbol)."
            else -> null
        }
    }

    private fun validasiKelas(raw: String): String? {
        val clean = raw.trim().uppercase()
        return when {
            clean.isEmpty() -> "Kelas wajib diisi."
            !KELAS_REGEX.matches(clean) -> "Kelas hanya boleh berupa 1 huruf abjad (A-Z)."
            else -> null
        }
    }

    private fun buatRequest(state: EntryUserUiState): UserRequest {
        val emailTrim = state.email.trim().lowercase()
        return when (state.role) {
            "ADMIN" -> UserRequest(
                email = emailTrim,
                password = state.password,
                role = "ADMIN",
                nip = state.nip.trim(),
                namaTu = state.namaTu.trim()
            )
            "DOSEN" -> UserRequest(
                email = emailTrim,
                password = state.password,
                role = "DOSEN",
                nidn = state.nidn.trim(),
                namaDosen = state.namaDosen.trim()
            )
            else -> UserRequest(
                email = emailTrim,
                password = state.password,
                role = "MAHASISWA",
                nim = state.nim.trim(),
                namaMhs = state.namaMhs.trim(),
                kelas = state.kelas.trim().uppercase()
            )
        }
    }

    companion object {
        private const val MIN_PASSWORD_LENGTH = 6
        private const val MAX_EMAIL_LENGTH = 100
        private const val MAX_NAMA_LENGTH = 100
        private const val MAX_NIP_LENGTH = 18
        private const val MAX_NIDN_LENGTH = 10
        private const val MAX_NIM_LENGTH = 15

        private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        private val NAMA_REGEX = Regex("^[A-Za-z]+( [A-Za-z]+)*$")
        private val ANGKA_REGEX = Regex("^[0-9]+$")
        private val KELAS_REGEX = Regex("^[A-Z]$")
    }
}