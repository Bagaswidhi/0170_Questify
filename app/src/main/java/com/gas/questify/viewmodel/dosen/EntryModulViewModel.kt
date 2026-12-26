package com.gas.questify.viewmodel.dosen

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gas.questify.repositori.RepositoryModul
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EntryModulError(
    val judulModul: String? = null,
    val deskripsi: String? = null,
    val filePdf: String? = null
) {
    val adaError: Boolean
        get() = listOf(judulModul, deskripsi, filePdf).any { it != null }
}

data class EntryModulUiState(
    val judulModul: String = "",
    val deskripsi: String = "",
    val fileUri: Uri? = null,
    val namaFileDipilih: String = "",
    val ukuranFileDipilihBytes: Long? = null,
    val fieldError: EntryModulError = EntryModulError(),
    val isSubmitting: Boolean = false,
    val pesanErrorApi: String? = null,
    val pesanSukses: String? = null,
    val isSimpanBerhasil: Boolean = false
)

class EntryModulViewModel(
    private val repositoryModul: RepositoryModul
) : ViewModel() {

    private val _uiState = MutableStateFlow(EntryModulUiState())
    val uiState: StateFlow<EntryModulUiState> = _uiState.asStateFlow()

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

    fun onFilePdfDipilih(
        uri: Uri,
        namaFile: String,
        mimeType: String? = null,
        ukuranBytes: Long? = null
    ) {
        val cleanName = namaFile.trim().ifEmpty { "modul.pdf" }
        val errorFile = validasiMetadataPdf(cleanName, mimeType, ukuranBytes)
        if (errorFile != null) {
            _uiState.update {
                it.copy(
                    fileUri = null,
                    namaFileDipilih = "",
                    ukuranFileDipilihBytes = null,
                    fieldError = it.fieldError.copy(filePdf = errorFile),
                    pesanErrorApi = null
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                fileUri = uri,
                namaFileDipilih = cleanName,
                ukuranFileDipilihBytes = ukuranBytes?.takeIf { size -> size >= 0L },
                fieldError = it.fieldError.copy(filePdf = null),
                pesanErrorApi = null
            )
        }
    }

    fun hapusFileDipilih() {
        _uiState.update {
            it.copy(
                fileUri = null,
                namaFileDipilih = "",
                ukuranFileDipilihBytes = null,
                fieldError = it.fieldError.copy(filePdf = null),
                pesanErrorApi = null
            )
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

        val targetUri = state.fileUri ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, pesanErrorApi = null) }
            try {
                repositoryModul.createModul(
                    judulModul = state.judulModul.trim(),
                    deskripsi = state.deskripsi.trim(),
                    fileUri = targetUri
                )
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        pesanSukses = "Modul berhasil ditambahkan.",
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
                        pesanErrorApi = e.message ?: "Gagal menambahkan modul."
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

    private fun validasiForm(state: EntryModulUiState): EntryModulError {
        val judulTrim = state.judulModul.trim()
        val judulErr = when {
            judulTrim.isEmpty() -> "Judul modul wajib diisi."
            judulTrim.length > MAX_JUDUL_LENGTH -> "Judul modul maksimal $MAX_JUDUL_LENGTH karakter."
            else -> null
        }

        val deskripsiErr = if (state.deskripsi.trim().isEmpty()) {
            "Deskripsi modul wajib diisi."
        } else {
            null
        }

        val fileErr = when {
            state.fileUri == null -> state.fieldError.filePdf ?: "File PDF modul wajib dipilih."
            state.ukuranFileDipilihBytes != null && state.ukuranFileDipilihBytes == 0L ->
                "Berkas PDF yang dipilih kosong."
            state.ukuranFileDipilihBytes != null && state.ukuranFileDipilihBytes > MAX_PDF_SIZE_BYTES ->
                "Ukuran file PDF maksimal 10 MB."
            else -> null
        }

        return EntryModulError(
            judulModul = judulErr,
            deskripsi = deskripsiErr,
            filePdf = fileErr
        )
    }

    companion object {
        const val MAX_JUDUL_LENGTH = 100
        const val MAX_PDF_SIZE_BYTES = 10L * 1024L * 1024L

        internal fun validasiMetadataPdf(
            namaFile: String,
            mimeType: String?,
            ukuranBytes: Long?
        ): String? {
            val isPdfExt = namaFile.lowercase().endsWith(".pdf")
            val isPdfMime = mimeType == null ||
                    mimeType.equals("application/pdf", ignoreCase = true) ||
                    mimeType.equals("application/octet-stream", ignoreCase = true)

            if (!isPdfMime || (!isPdfExt && !mimeType.equals("application/pdf", ignoreCase = true))) {
                return "Hanya file PDF (.pdf) yang diperbolehkan."
            }

            if (ukuranBytes != null && ukuranBytes >= 0L) {
                if (ukuranBytes == 0L) return "Berkas PDF yang dipilih kosong."
                if (ukuranBytes > MAX_PDF_SIZE_BYTES) return "Ukuran file PDF maksimal 10 MB."
            }
            return null
        }
    }
}