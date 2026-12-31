package com.gas.questify.viewmodel.dosen

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gas.questify.modeldata.ChallengeRequest
import com.gas.questify.modeldata.DataChallenge
import com.gas.questify.modeldata.DataModul
import com.gas.questify.modeldata.HasilImportChallengeCsv
import com.gas.questify.modeldata.SoalChallengeRequest
import com.gas.questify.repositori.RepositoryChallenge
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
import okhttp3.MultipartBody

sealed interface StatusKelolaChallenge {
    data object Loading : StatusKelolaChallenge
    data class Success(val challenges: List<DataChallenge>) : StatusKelolaChallenge
    data object Empty : StatusKelolaChallenge
    data class Error(val pesan: String) : StatusKelolaChallenge
}

data class DraftSoalChallenge(
    val localKey: Long,
    val pertanyaan: String = "",
    val opsiA: String = "",
    val opsiB: String = "",
    val opsiC: String = "",
    val opsiD: String = "",
    val kunciJawaban: String = "A"
)

data class DraftSoalError(
    val pertanyaan: String? = null,
    val opsiA: String? = null,
    val opsiB: String? = null,
    val opsiC: String? = null,
    val opsiD: String? = null,
    val opsiDuplikat: String? = null,
    val kunciJawaban: String? = null
) {
    val adaError: Boolean
        get() = listOf(
            pertanyaan, opsiA, opsiB, opsiC, opsiD, opsiDuplikat, kunciJawaban
        ).any { it != null }
}

data class FormChallengeError(
    val idModul: String? = null,
    val judulChallenge: String? = null,
    val soalUmum: String? = null,
    val soalErrors: Map<Long, DraftSoalError> = emptyMap()
) {
    val adaError: Boolean
        get() = idModul != null ||
                judulChallenge != null ||
                soalUmum != null ||
                soalErrors.values.any { it.adaError }
}

data class FormChallengeState(
    val isTerbuka: Boolean = false,
    val editingChallengeId: Int? = null,
    val nidnPemilikForm: String = "",
    val isLoadingDetail: Boolean = false,
    val idModulTerpilih: Int? = null,
    val judulChallenge: String = "",
    val daftarSoal: List<DraftSoalChallenge> = emptyList(),
    val fieldError: FormChallengeError = FormChallengeError(),
    val isSubmitting: Boolean = false,
    val pesanErrorApi: String? = null
) {
    val isModeEdit: Boolean
        get() = editingChallengeId != null
}

data class ImportCsvChallengeState(
    val isDialogPilihTerbuka: Boolean = false,
    val isDialogCsvTerbuka: Boolean = false,
    val idModulTerpilih: Int? = null,
    val judulChallenge: String = "",
    val idModulError: String? = null,
    val judulError: String? = null,
    val fileError: String? = null,
    val isImporting: Boolean = false,
    val hasilImport: HasilImportChallengeCsv? = null,
    val pesanHasilImport: String? = null
)

data class KelolaChallengeUiState(
    val status: StatusKelolaChallenge = StatusKelolaChallenge.Loading,
    val isRefreshing: Boolean = false,
    val searchQuery: String = "",
    val selectedModulId: Int? = null,
    val hanyaChallengeSaya: Boolean = false,
    val modulsTersedia: List<DataModul> = emptyList(),

    // Pratinjau detail soal & kunci jawaban
    val challengePreview: DataChallenge? = null,
    val isLoadingPreview: Boolean = false,

    // Form tambah / edit challenge
    val form: FormChallengeState = FormChallengeState(),

    // Hapus challenge
    val challengeUntukDihapus: DataChallenge? = null,
    val isDeleting: Boolean = false,

    val pesanFeedback: String? = null,

    // Import CSV
    val importCsv: ImportCsvChallengeState = ImportCsvChallengeState(),
)

class KelolaChallengeViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryChallenge: RepositoryChallenge,
    private val repositoryModul: RepositoryModul
) : ViewModel() {

    private val initialModulId: Int? = savedStateHandle.get<Int>(ARG_MODUL_ID)?.takeIf { it > 0 }

    private val _uiState = MutableStateFlow(
        KelolaChallengeUiState(selectedModulId = initialModulId)
    )
    val uiState: StateFlow<KelolaChallengeUiState> = _uiState.asStateFlow()

    private var listLoadJob: Job? = null
    private var previewLoadJob: Job? = null
    private var formLoadJob: Job? = null
    private var nidnFilterAktif: String? = null
    private var nextSoalKey = 1L

    init {
        muatDaftarModul()
        muatDaftarChallenge()
    }

    fun muatDaftarModul() {
        viewModelScope.launch {
            try {
                val moduls = repositoryModul.getAllModuls()
                _uiState.update { it.copy(modulsTersedia = moduls) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Opsi modul bisa dimuat ulang saat form dibuka
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        if (_uiState.value.searchQuery == query) return
        _uiState.update { it.copy(searchQuery = query) }
        val debounceMs = if (query.isEmpty()) 0L else DEBOUNCE_SEARCH_MS
        muatDaftarChallenge(debounceMs = debounceMs)
    }

    fun onModulFilterChange(idModul: Int?) {
        val normalized = idModul?.takeIf { it > 0 }
        if (_uiState.value.selectedModulId == normalized) return
        _uiState.update { it.copy(selectedModulId = normalized) }
        muatDaftarChallenge()
    }

    fun onFilterChallengeSayaChange(aktif: Boolean, nidnDosenAktif: String) {
        if (aktif && nidnDosenAktif.isBlank()) {
            _uiState.update {
                it.copy(pesanFeedback = "NIDN dosen tidak ditemukan pada sesi aktif.")
            }
            return
        }
        val nidnBaru = if (aktif) nidnDosenAktif.trim() else null
        if (_uiState.value.hanyaChallengeSaya == aktif && nidnFilterAktif == nidnBaru) return

        nidnFilterAktif = nidnBaru
        _uiState.update { it.copy(hanyaChallengeSaya = aktif) }
        muatDaftarChallenge()
    }

    fun resetFilter() {
        val state = _uiState.value
        if (state.searchQuery.isEmpty() && state.selectedModulId == null && !state.hanyaChallengeSaya) {
            return
        }
        nidnFilterAktif = null
        _uiState.update {
            it.copy(
                searchQuery = "",
                selectedModulId = null,
                hanyaChallengeSaya = false
            )
        }
        muatDaftarChallenge()
    }

    fun muatDaftarChallenge(debounceMs: Long = 0L, isRefresh: Boolean = false) {
        listLoadJob?.cancel()
        listLoadJob = viewModelScope.launch {
            if (debounceMs > 0L) delay(debounceMs)

            val sedangTampilData = _uiState.value.status is StatusKelolaChallenge.Success
            if (isRefresh && sedangTampilData) {
                _uiState.update { it.copy(isRefreshing = true) }
            } else {
                _uiState.update {
                    it.copy(status = StatusKelolaChallenge.Loading, isRefreshing = false)
                }
            }

            try {
                val stateSaatIni = _uiState.value
                val hasil = repositoryChallenge.getAllChallenges(
                    idModul = stateSaatIni.selectedModulId,
                    search = stateSaatIni.searchQuery,
                    nidn = if (stateSaatIni.hanyaChallengeSaya) nidnFilterAktif else null
                )
                _uiState.update {
                    it.copy(
                        status = if (hasil.isEmpty()) {
                            StatusKelolaChallenge.Empty
                        } else {
                            StatusKelolaChallenge.Success(hasil)
                        },
                        isRefreshing = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                val pesan = e.message ?: "Gagal memuat daftar challenge."
                if (isRefresh && sedangTampilData) {
                    _uiState.update {
                        it.copy(isRefreshing = false, pesanFeedback = pesan)
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            status = StatusKelolaChallenge.Error(pesan),
                            isRefreshing = false
                        )
                    }
                }
            }
        }
    }

    // ================= PRATINJAU DETAIL SOAL & KUNCI =================
    fun lihatDetailChallenge(idChallenge: Int) {
        previewLoadJob?.cancel()
        _uiState.update { it.copy(isLoadingPreview = true, challengePreview = null) }

        previewLoadJob = viewModelScope.launch {
            try {
                val detail = repositoryChallenge.getChallengeById(idChallenge)
                _uiState.update {
                    it.copy(
                        isLoadingPreview = false,
                        challengePreview = detail.copy(soal = detail.soal.sortedBy { s -> s.nomorSoal })
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                _uiState.update {
                    it.copy(
                        isLoadingPreview = false,
                        pesanFeedback = e.message ?: "Gagal memuat detail challenge."
                    )
                }
            }
        }
    }

    fun tutupDetailChallenge() {
        previewLoadJob?.cancel()
        _uiState.update { it.copy(isLoadingPreview = false, challengePreview = null) }
    }

    // ================= FORM TAMBAH / EDIT CHALLENGE =================
    fun bukaFormTambah(idModulAwal: Int? = null) {
        formLoadJob?.cancel()
        if (_uiState.value.modulsTersedia.isEmpty()) {
            muatDaftarModul()
        }
        val modulDefault = idModulAwal?.takeIf { it > 0 } ?: _uiState.value.selectedModulId
        _uiState.update {
            it.copy(
                challengePreview = null,
                isLoadingPreview = false,
                form = FormChallengeState(
                    isTerbuka = true,
                    idModulTerpilih = modulDefault,
                    daftarSoal = listOf(DraftSoalChallenge(localKey = nextSoalKey++))
                )
            )
        }
    }

    fun bukaFormEdit(challenge: DataChallenge, nidnDosenAktif: String) {
        if (nidnDosenAktif.isBlank() || challenge.nidn != nidnDosenAktif) {
            _uiState.update { it.copy(pesanFeedback = PESAN_BLOKIR_BUKAN_PEMILIK_EDIT) }
            return
        }

        if (_uiState.value.modulsTersedia.isEmpty()) {
            muatDaftarModul()
        }

        formLoadJob?.cancel()
        _uiState.update {
            it.copy(
                challengePreview = null,
                isLoadingPreview = false,
                form = FormChallengeState(
                    isTerbuka = true,
                    editingChallengeId = challenge.idChallenge,
                    nidnPemilikForm = challenge.nidn,
                    isLoadingDetail = true
                )
            )
        }

        formLoadJob = viewModelScope.launch {
            try {
                val detail = repositoryChallenge.getChallengeById(challenge.idChallenge)
                val soalDraft = detail.soal
                    .sortedBy { it.nomorSoal }
                    .map { soal ->
                        DraftSoalChallenge(
                            localKey = nextSoalKey++,
                            pertanyaan = soal.pertanyaan,
                            opsiA = soal.opsiA,
                            opsiB = soal.opsiB,
                            opsiC = soal.opsiC,
                            opsiD = soal.opsiD,
                            kunciJawaban = soal.kunciJawaban?.uppercase()
                                ?.takeIf { it in VALID_KUNCI } ?: "A"
                        )
                    }
                    .ifEmpty { listOf(DraftSoalChallenge(localKey = nextSoalKey++)) }

                _uiState.update {
                    it.copy(
                        form = it.form.copy(
                            isLoadingDetail = false,
                            nidnPemilikForm = detail.nidn,
                            idModulTerpilih = detail.idModul,
                            judulChallenge = detail.judulChallenge,
                            daftarSoal = soalDraft
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                _uiState.update {
                    it.copy(
                        form = it.form.copy(
                            isLoadingDetail = false,
                            pesanErrorApi = e.message ?: "Gagal memuat soal challenge untuk diedit."
                        )
                    )
                }
            }
        }
    }

    fun tutupForm() {
        if (_uiState.value.form.isSubmitting) return
        formLoadJob?.cancel()
        _uiState.update { it.copy(form = FormChallengeState()) }
    }

    fun onFormModulChange(idModul: Int) {
        _uiState.update {
            it.copy(
                form = it.form.copy(
                    idModulTerpilih = idModul,
                    fieldError = it.form.fieldError.copy(idModul = null),
                    pesanErrorApi = null
                )
            )
        }
    }

    fun onFormJudulChange(value: String) {
        _uiState.update {
            it.copy(
                form = it.form.copy(
                    judulChallenge = value,
                    fieldError = it.form.fieldError.copy(judulChallenge = null),
                    pesanErrorApi = null
                )
            )
        }
    }

    fun tambahSoal() {
        _uiState.update {
            it.copy(
                form = it.form.copy(
                    daftarSoal = it.form.daftarSoal + DraftSoalChallenge(localKey = nextSoalKey++),
                    fieldError = it.form.fieldError.copy(soalUmum = null),
                    pesanErrorApi = null
                )
            )
        }
    }

    fun hapusSoal(localKey: Long) {
        val currentList = _uiState.value.form.daftarSoal
        if (currentList.size <= 1) {
            _uiState.update {
                it.copy(
                    form = it.form.copy(
                        fieldError = it.form.fieldError.copy(
                            soalUmum = "Challenge minimal harus berisi 1 soal."
                        )
                    )
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                form = it.form.copy(
                    daftarSoal = it.form.daftarSoal.filterNot { s -> s.localKey == localKey },
                    fieldError = it.form.fieldError.copy(
                        soalUmum = null,
                        soalErrors = it.form.fieldError.soalErrors - localKey
                    ),
                    pesanErrorApi = null
                )
            )
        }
    }

    fun onPertanyaanChange(localKey: Long, value: String) {
        updateDraftSoal(localKey, { it.copy(pertanyaan = value) }) { err ->
            err.copy(pertanyaan = null)
        }
    }

    fun onOpsiAChange(localKey: Long, value: String) {
        updateDraftSoal(localKey, { it.copy(opsiA = value) }) { err ->
            err.copy(opsiA = null, opsiDuplikat = null)
        }
    }

    fun onOpsiBChange(localKey: Long, value: String) {
        updateDraftSoal(localKey, { it.copy(opsiB = value) }) { err ->
            err.copy(opsiB = null, opsiDuplikat = null)
        }
    }

    fun onOpsiCChange(localKey: Long, value: String) {
        updateDraftSoal(localKey, { it.copy(opsiC = value) }) { err ->
            err.copy(opsiC = null, opsiDuplikat = null)
        }
    }

    fun onOpsiDChange(localKey: Long, value: String) {
        updateDraftSoal(localKey, { it.copy(opsiD = value) }) { err ->
            err.copy(opsiD = null, opsiDuplikat = null)
        }
    }

    fun onKunciJawabanChange(localKey: Long, kunci: String) {
        val clean = kunci.trim().uppercase()
        updateDraftSoal(localKey, { it.copy(kunciJawaban = clean) }) { err ->
            err.copy(kunciJawaban = null)
        }
    }

    fun simpanForm(nidnDosenAktif: String) {
        val formState = _uiState.value.form
        if (!formState.isTerbuka || formState.isSubmitting || formState.isLoadingDetail) return

        if (
            formState.isModeEdit &&
            (nidnDosenAktif.isBlank() || formState.nidnPemilikForm != nidnDosenAktif)
        ) {
            _uiState.update {
                it.copy(
                    form = it.form.copy(pesanErrorApi = PESAN_BLOKIR_BUKAN_PEMILIK_EDIT)
                )
            }
            return
        }

        val hasilValidasi = validasiForm(formState)
        if (hasilValidasi.adaError) {
            _uiState.update { it.copy(form = it.form.copy(fieldError = hasilValidasi)) }
            return
        }

        val request = ChallengeRequest(
            idModul = formState.idModulTerpilih,
            judulChallenge = formState.judulChallenge.trim(),
            soal = formState.daftarSoal.mapIndexed { index, draft ->
                SoalChallengeRequest(
                    nomorSoal = index + 1,
                    pertanyaan = draft.pertanyaan.trim(),
                    opsiA = draft.opsiA.trim(),
                    opsiB = draft.opsiB.trim(),
                    opsiC = draft.opsiC.trim(),
                    opsiD = draft.opsiD.trim(),
                    kunciJawaban = draft.kunciJawaban.trim().uppercase()
                )
            }
        )

        viewModelScope.launch {
            _uiState.update {
                it.copy(form = it.form.copy(isSubmitting = true, pesanErrorApi = null))
            }
            try {
                val editingId = formState.editingChallengeId
                val pesan = if (editingId == null) {
                    repositoryChallenge.createChallenge(request)
                    "Challenge beserta daftar soal berhasil dibuat."
                } else {
                    repositoryChallenge.updateChallenge(editingId, request)
                    "Challenge berhasil diperbarui."
                }

                _uiState.update {
                    it.copy(
                        form = FormChallengeState(),
                        pesanFeedback = pesan
                    )
                }
                muatDaftarChallenge()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                _uiState.update {
                    it.copy(
                        form = it.form.copy(
                            isSubmitting = false,
                            pesanErrorApi = e.message ?: "Gagal menyimpan challenge."
                        )
                    )
                }
            }
        }
    }

    fun bersihkanErrorForm() {
        _uiState.update { it.copy(form = it.form.copy(pesanErrorApi = null)) }
    }

    // ================= HAPUS CHALLENGE =================
    fun konfirmasiHapusChallenge(challenge: DataChallenge, nidnDosenAktif: String) {
        if (nidnDosenAktif.isBlank() || challenge.nidn != nidnDosenAktif) {
            _uiState.update { it.copy(pesanFeedback = PESAN_BLOKIR_BUKAN_PEMILIK_HAPUS) }
            return
        }
        _uiState.update { it.copy(challengeUntukDihapus = challenge) }
    }

    fun batalHapusChallenge() {
        if (_uiState.value.isDeleting) return
        _uiState.update { it.copy(challengeUntukDihapus = null) }
    }

    fun eksekusiHapusChallenge(nidnDosenAktif: String) {
        val target = _uiState.value.challengeUntukDihapus ?: return
        if (_uiState.value.isDeleting) return

        if (nidnDosenAktif.isBlank() || target.nidn != nidnDosenAktif) {
            _uiState.update {
                it.copy(
                    challengeUntukDihapus = null,
                    pesanFeedback = PESAN_BLOKIR_BUKAN_PEMILIK_HAPUS
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true) }
            try {
                val pesan = repositoryChallenge.deleteChallenge(target.idChallenge)
                _uiState.update {
                    it.copy(
                        isDeleting = false,
                        challengeUntukDihapus = null,
                        pesanFeedback = pesan.ifBlank { "Challenge berhasil dihapus." }
                    )
                }
                muatDaftarChallenge()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                _uiState.update {
                    it.copy(
                        isDeleting = false,
                        challengeUntukDihapus = null,
                        pesanFeedback = e.message ?: "Gagal menghapus challenge."
                    )
                }
            }
        }
    }

    fun bersihkanFeedback() {
        _uiState.update { it.copy(pesanFeedback = null) }
    }

    private fun updateDraftSoal(
        localKey: Long,
        transform: (DraftSoalChallenge) -> DraftSoalChallenge,
        clearError: (DraftSoalError) -> DraftSoalError
    ) {
        _uiState.update { state ->
            val updatedSoal = state.form.daftarSoal.map { soal ->
                if (soal.localKey == localKey) transform(soal) else soal
            }
            val currentErr = state.form.fieldError.soalErrors[localKey]
            val updatedErrMap = if (currentErr != null) {
                val newErr = clearError(currentErr)
                if (newErr.adaError) {
                    state.form.fieldError.soalErrors + (localKey to newErr)
                } else {
                    state.form.fieldError.soalErrors - localKey
                }
            } else {
                state.form.fieldError.soalErrors
            }

            state.copy(
                form = state.form.copy(
                    daftarSoal = updatedSoal,
                    fieldError = state.form.fieldError.copy(soalErrors = updatedErrMap),
                    pesanErrorApi = null
                )
            )
        }
    }

    // ================= IMPORT CSV CHALLENGE =================
    fun bukaDialogPilihanTambah() {
        if (_uiState.value.importCsv.isImporting) return
        _uiState.update {
            it.copy(
                importCsv = it.importCsv.copy(isDialogPilihTerbuka = true)
            )
        }
    }

    fun tutupDialogPilihanTambah() {
        _uiState.update {
            it.copy(
                importCsv = it.importCsv.copy(isDialogPilihTerbuka = false)
            )
        }
    }

    fun pilihTambahManual() {
        _uiState.update {
            it.copy(
                importCsv = it.importCsv.copy(isDialogPilihTerbuka = false)
            )
        }
        bukaFormTambah()
    }

    fun bukaDialogImportCsv() {
        if (_uiState.value.importCsv.isImporting) return
        if (_uiState.value.modulsTersedia.isEmpty()) {
            muatDaftarModul()
        }
        val modulDefault = _uiState.value.selectedModulId
        _uiState.update {
            it.copy(
                importCsv = ImportCsvChallengeState(
                    isDialogCsvTerbuka = true,
                    idModulTerpilih = modulDefault
                )
            )
        }
    }

    fun tutupDialogImportCsv() {
        if (_uiState.value.importCsv.isImporting) return
        _uiState.update { it.copy(importCsv = ImportCsvChallengeState()) }
    }

    fun onImportModulChange(idModul: Int) {
        _uiState.update {
            it.copy(
                importCsv = it.importCsv.copy(
                    idModulTerpilih = idModul,
                    idModulError = null,
                    fileError = null
                )
            )
        }
    }

    fun onImportJudulChange(value: String) {
        _uiState.update {
            it.copy(
                importCsv = it.importCsv.copy(
                    judulChallenge = value,
                    judulError = null,
                    fileError = null
                )
            )
        }
    }

    /**
     * Dipanggil sebelum membuka file picker.
     * Mengembalikan true jika Modul & Judul Challenge sudah valid.
     */
    fun siapkanPilihFileCsv(): Boolean {
        val state = _uiState.value.importCsv
        val (idModulErr, judulErr) = validasiHeaderImport(state.idModulTerpilih, state.judulChallenge)
        if (idModulErr != null || judulErr != null) {
            _uiState.update {
                it.copy(
                    importCsv = it.importCsv.copy(
                        idModulError = idModulErr,
                        judulError = judulErr
                    )
                )
            }
            return false
        }
        _uiState.update {
            it.copy(
                importCsv = it.importCsv.copy(
                    idModulError = null,
                    judulError = null,
                    fileError = null
                )
            )
        }
        return true
    }

    fun setErrorFileCsv(pesan: String) {
        _uiState.update {
            it.copy(
                importCsv = it.importCsv.copy(fileError = pesan)
            )
        }
    }

    fun importChallengeCsv(filePart: MultipartBody.Part) {
        val importState = _uiState.value.importCsv
        if (importState.isImporting) return

        val (idModulErr, judulErr) = validasiHeaderImport(
            importState.idModulTerpilih,
            importState.judulChallenge
        )
        val idModul = importState.idModulTerpilih
        if (idModulErr != null || judulErr != null || idModul == null) {
            _uiState.update {
                it.copy(
                    importCsv = it.importCsv.copy(
                        isDialogCsvTerbuka = true,
                        idModulError = idModulErr,
                        judulError = judulErr
                    )
                )
            }
            return
        }

        val judulBersih = importState.judulChallenge.trim()

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    importCsv = it.importCsv.copy(
                        isDialogCsvTerbuka = false,
                        isImporting = true,
                        fileError = null,
                        hasilImport = null,
                        pesanHasilImport = null
                    )
                )
            }
            try {
                val response = repositoryChallenge.importChallengeCsv(
                    idModul = idModul,
                    judulChallenge = judulBersih,
                    file = filePart
                )
                val hasil = response.data
                    ?: throw Exception(response.message.ifBlank { "Respons import CSV kosong." })

                _uiState.update {
                    it.copy(
                        importCsv = it.importCsv.copy(
                            isImporting = false,
                            hasilImport = hasil,
                            pesanHasilImport = response.message.takeIf { msg -> msg.isNotBlank() }
                        )
                    )
                }

                if (hasil.berhasil > 0) {
                    muatDaftarChallenge()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                // Buka kembali dialog agar dosen tidak perlu mengetik ulang modul & judul
                _uiState.update {
                    it.copy(
                        importCsv = it.importCsv.copy(
                            isImporting = false,
                            isDialogCsvTerbuka = true,
                            fileError = e.message ?: "Gagal mengimpor file CSV challenge."
                        )
                    )
                }
            }
        }
    }

    fun tutupHasilImportCsv() {
        _uiState.update { it.copy(importCsv = ImportCsvChallengeState()) }
    }

    fun editChallengeDariHasilImport(challenge: DataChallenge, nidnDosenAktif: String) {
        _uiState.update { it.copy(importCsv = ImportCsvChallengeState()) }
        bukaFormEdit(challenge, nidnDosenAktif)
    }

    private fun validasiHeaderImport(idModul: Int?, rawJudul: String): Pair<String?, String?> {
        val idModulErr = if (idModul == null || idModul <= 0) {
            "Modul pembelajaran wajib dipilih."
        } else {
            null
        }
        val judulTrim = rawJudul.trim()
        val judulErr = when {
            judulTrim.isEmpty() -> "Judul challenge wajib diisi."
            judulTrim.length > MAX_JUDUL_LENGTH -> "Judul challenge maksimal $MAX_JUDUL_LENGTH karakter."
            !JUDUL_CHALLENGE_REGEX.matches(judulTrim) ->
                "Judul challenge hanya boleh berisi huruf, angka, dan spasi tunggal (tanpa simbol)."
            else -> null
        }
        return idModulErr to judulErr
    }

    private fun validasiForm(form: FormChallengeState): FormChallengeError {
        val idModulErr = if (form.idModulTerpilih == null || form.idModulTerpilih <= 0) {
            "Modul pembelajaran wajib dipilih."
        } else {
            null
        }

        val judulTrim = form.judulChallenge.trim()
        val judulErr = when {
            judulTrim.isEmpty() -> "Judul challenge wajib diisi."
            judulTrim.length > MAX_JUDUL_LENGTH -> "Judul challenge maksimal $MAX_JUDUL_LENGTH karakter."
            !JUDUL_CHALLENGE_REGEX.matches(judulTrim) ->
                "Judul challenge hanya boleh berisi huruf, angka, dan spasi tunggal (tanpa simbol)."
            else -> null
        }

        if (form.daftarSoal.isEmpty()) {
            return FormChallengeError(
                idModul = idModulErr,
                judulChallenge = judulErr,
                soalUmum = "Challenge minimal harus berisi 1 soal."
            )
        }

        val soalErrors = mutableMapOf<Long, DraftSoalError>()
        for (draft in form.daftarSoal) {
            val pertanyaanErr = if (draft.pertanyaan.trim().isEmpty()) {
                "Pertanyaan wajib diisi."
            } else {
                null
            }

            val opsiAErr = validasiOpsi(draft.opsiA, "Opsi A")
            val opsiBErr = validasiOpsi(draft.opsiB, "Opsi B")
            val opsiCErr = validasiOpsi(draft.opsiC, "Opsi C")
            val opsiDErr = validasiOpsi(draft.opsiD, "Opsi D")

            val seen = mutableSetOf<String>()
            var adaDuplikat = false
            for (raw in listOf(draft.opsiA, draft.opsiB, draft.opsiC, draft.opsiD)) {
                val clean = raw.trim().lowercase()
                if (clean.isNotEmpty() && !seen.add(clean)) {
                    adaDuplikat = true
                }
            }
            val duplikatErr = if (adaDuplikat) {
                "Setiap pilihan jawaban (opsi A-D) harus berbeda."
            } else {
                null
            }

            val kunciClean = draft.kunciJawaban.trim().uppercase()
            val kunciErr = if (kunciClean !in VALID_KUNCI) {
                "Kunci jawaban wajib A, B, C, atau D."
            } else {
                null
            }

            val err = DraftSoalError(
                pertanyaan = pertanyaanErr,
                opsiA = opsiAErr,
                opsiB = opsiBErr,
                opsiC = opsiCErr,
                opsiD = opsiDErr,
                opsiDuplikat = duplikatErr,
                kunciJawaban = kunciErr
            )
            if (err.adaError) {
                soalErrors[draft.localKey] = err
            }
        }

        return FormChallengeError(
            idModul = idModulErr,
            judulChallenge = judulErr,
            soalErrors = soalErrors
        )
    }

    private fun validasiOpsi(raw: String, label: String): String? {
        val clean = raw.trim()
        return when {
            clean.isEmpty() -> "$label wajib diisi."
            clean.length > MAX_OPSI_LENGTH -> "$label maksimal $MAX_OPSI_LENGTH karakter."
            else -> null
        }
    }

    companion object {
        const val ARG_MODUL_ID = "modulId"
        const val MAX_JUDUL_LENGTH = 100
        const val MAX_OPSI_LENGTH = 255
        val VALID_KUNCI = listOf("A", "B", "C", "D")
        private val JUDUL_CHALLENGE_REGEX = Regex("^[A-Za-z0-9]+( [A-Za-z0-9]+)*$")
        private const val DEBOUNCE_SEARCH_MS = 350L
        private const val PESAN_BLOKIR_BUKAN_PEMILIK_EDIT =
            "Anda hanya dapat mengubah challenge milik Anda sendiri."
        private const val PESAN_BLOKIR_BUKAN_PEMILIK_HAPUS =
            "Anda hanya dapat menghapus challenge milik Anda sendiri."
    }
}