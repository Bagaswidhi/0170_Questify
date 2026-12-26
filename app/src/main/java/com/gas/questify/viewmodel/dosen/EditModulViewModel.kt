package com.gas.questify.viewmodel.dosen

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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

data class EditModulError(
    val judulModul: String? = null,
    val deskripsi: String? = null,
    val filePdf: String? = null
) {
    val adaError: Boolean
        get() = listOf(judulModul, deskripsi, filePdf).any { it != null }
}

data class EditModulUiState(
    val isLoadingData: Boolean = true,
    val loadError: String? = null,
    val nidnPemilik: String = "",
    val judulModul: String = "",
    val deskripsi: String = "",
    val namaFileLama: String = "",
    val fileUriBaru: Uri? = null,
    val namaFileBaru: String = "",
    val ukuranFileBaruBytes: Long? = null,
    val fieldError: EditModulError = EditModulError(),
    val isSubmitting: Boolean = false,
    val pesanErrorApi: String? = null,
    val pesanSukses: String? = null,
    val isSimpanBerhasil: Boolean = false
)

class EditModulViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryModul: RepositoryModul
) : ViewModel() {

    private val modulId: Int? = savedStateHandle.get<Int>(ARG_MODUL_ID)?.takeIf { it > 0 }

    private val _uiState = MutableStateFlow(EditModulUiState())
    val uiState: StateFlow<EditModulUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        muatDetailModul()
    }

    fun muatDetailModul() {
        val targetId = modulId
        if (targetId == null) {
            _uiState.update {
                it.copy(isLoadingData = false, loadError = "ID modul tidak valid.")
            }
            return
        }

        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoadingData = true, loadError = null) }
            try {
                val modul = repositoryModul.getModulById(targetId)
                _uiState.update {
                    it.copy(
                        isLoadingData = false,
                        nidnPemilik = modul.nidn,
                        judulModul = modul.judulModul,
                        deskripsi = modul.deskripsi,
                        namaFileLama = modul.namaFile
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                _uiState.update {
                    it.copy(
                        isLoadingData = false,
                        loadError = e.message ?: "Gagal memuat detail modul."
                    )
                }
            }
        }
    }

    fun onJudulModulChange(value: String) {
        _uiState.update {
            it.copy(
                judulModul = value,
                fieldError = it.fieldError.copy(judulModul = null),
                pesanErrorApi = null
            )
        }
    }

    fun onDeskripsiChange(value: String) {
        _uiState.update {
            it.copy(
                deskripsi = value,
                fieldError = it.fieldError.copy(deskripsi = null),
                pesanErrorApi = null
            )
        }
    }

    fun onFilePdfBaruDipilih(
        uri: Uri,
        namaFile: String,
        mimeType: String? = null,
        ukuranBytes: Long? = null
    ) {
        val cleanName = namaFile.trim().ifEmpty { "modul.pdf" }
        val errorFile = EntryModulViewModel.validasiMetadataPdf(cleanName, mimeType, ukuranBytes)
        if (errorFile != null) {
            _uiState.update {
                it.copy(
                    fileUriBaru = null,
                    namaFileBaru = "",
                    ukuranFileBaruBytes = null,
                    fieldError = it.fieldError.copy(filePdf = errorFile),
                    pesanErrorApi = null
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                fileUriBaru = uri,
                namaFileBaru = cleanName,
                ukuranFileBaruBytes = ukuranBytes?.takeIf { size -> size >= 0L },
                fieldError = it.fieldError.copy(filePdf = null),
                pesanErrorApi = null
            )
        }
    }

    fun batalGantiFilePdf() {
        _uiState.update {
            it.copy(
                fileUriBaru = null,
                namaFileBaru = "",
                ukuranFileBaruBytes = null,
                fieldError = it.fieldError.copy(filePdf = null),
                pesanErrorApi = null
            )
        }
    }

    fun simpan(nidnDosenAktif: String? = null) {
        val targetId = modulId ?: return
        val state = _uiState.value
        if (state.isSubmitting || state.isLoadingData || state.loadError != null) return

        if (
            !nidnDosenAktif.isNullOrBlank() &&
            state.nidnPemilik.isNotBlank() &&
            state.nidnPemilik != nidnDosenAktif
        ) {
            _uiState.update {
                it.copy(pesanErrorApi = "Anda hanya dapat mengubah modul milik Anda sendiri.")
            }
            return
        }

        val hasilValidasi = validasiForm(state)
        if (hasilValidasi.adaError) {
            _uiState.update { it.copy(fieldError = hasilValidasi) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, pesanErrorApi = null) }
            try {
                repositoryModul.updateModul(
                    id = targetId,
                    judulModul = state.judulModul.trim(),
                    deskripsi = state.deskripsi.trim(),
                    fileUri = state.fileUriBaru
                )
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        pesanSukses = "Modul berhasil diperbarui.",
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
                        pesanErrorApi = e.message ?: "Gagal memperbarui modul."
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

    private fun validasiForm(state: EditModulUiState): EditModulError {
        val judulTrim = state.judulModul.trim()
        val judulErr = when {
            judulTrim.isEmpty() -> "Judul modul wajib diisi."
            judulTrim.length > EntryModulViewModel.MAX_JUDUL_LENGTH ->
                "Judul modul maksimal ${EntryModulViewModel.MAX_JUDUL_LENGTH} karakter."
            else -> null
        }

        val deskripsiErr = if (state.deskripsi.trim().isEmpty()) {
            "Deskripsi modul wajib diisi."
        } else {
            null
        }

        // File pengganti opsional; jika batal/ditolak (null), file PDF lama tetap dipakai
        val fileErr = when {
            state.fileUriBaru == null -> null
            state.ukuranFileBaruBytes != null && state.ukuranFileBaruBytes == 0L ->
                "Berkas PDF yang dipilih kosong."
            state.ukuranFileBaruBytes != null && state.ukuranFileBaruBytes > EntryModulViewModel.MAX_PDF_SIZE_BYTES ->
                "Ukuran file PDF maksimal 10 MB."
            else -> null
        }

        return EditModulError(
            judulModul = judulErr,
            deskripsi = deskripsiErr,
            filePdf = fileErr
        )
    }

    companion object {
        const val ARG_MODUL_ID = "modulId"
    }
}