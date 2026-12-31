package com.gas.questify.view.dosen

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gas.questify.R

import com.gas.questify.modeldata.DataChallenge
import com.gas.questify.modeldata.DataModul
import com.gas.questify.modeldata.DetailErrorImportSoal
import com.gas.questify.modeldata.HasilImportChallengeCsv
import com.gas.questify.modeldata.SoalChallenge
import com.gas.questify.view.QuestifyGradientBackground
import com.gas.questify.viewmodel.PenyediaViewModel
import com.gas.questify.viewmodel.dosen.DraftSoalChallenge
import com.gas.questify.viewmodel.dosen.DraftSoalError
import com.gas.questify.viewmodel.dosen.FormChallengeState
import com.gas.questify.viewmodel.dosen.ImportCsvChallengeState
import com.gas.questify.viewmodel.dosen.KelolaChallengeUiState
import com.gas.questify.viewmodel.dosen.KelolaChallengeViewModel
import com.gas.questify.viewmodel.dosen.StatusKelolaChallenge
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import kotlin.onSuccess

@Composable
fun HalamanKelolaChallenge(
    nidnDosenAktif: String,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: KelolaChallengeViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val templateSavedMsg = stringResource(R.string.challenge_import_template_saved)

    val simpanTemplateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val hasil = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(TEMPLATE_CHALLENGE_CSV_CONTENT.toByteArray(Charsets.UTF_8))
                    } ?: error("Tidak dapat membuka lokasi penyimpanan.")
                }
            }
            hasil.onSuccess {
                snackbarHostState.showSnackbar(templateSavedMsg)
            }.onFailure { err ->
                snackbarHostState.showSnackbar(
                    context.getString(
                        R.string.challenge_import_template_failed,
                        err.message ?: "Error tidak diketahui"
                    )
                )
            }
        }
    }

    val pilihCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val hasilPart = withContext(Dispatchers.IO) {
                bacaChallengeCsvSebagaiMultipart(context, uri)
            }
            hasilPart.onSuccess { part ->
                viewModel.importChallengeCsv(part)
            }.onFailure { err ->
                viewModel.setErrorFileCsv(err.message ?: "Gagal membaca file CSV.")
            }
        }
    }

    LaunchedEffect(uiState.pesanFeedback) {
        val pesan = uiState.pesanFeedback ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(pesan)
        viewModel.bersihkanFeedback()
    }

    QuestifyGradientBackground(modifier = modifier) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = { viewModel.bukaDialogPilihanTambah() },
                    containerColor = colorResource(R.color.questify_primary),
                    contentColor = colorResource(R.color.questify_text_primary),
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null
                        )
                    },
                    text = {
                        Text(
                            text = stringResource(R.string.kelola_challenge_fab),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                KelolaChallengeTopBar(
                    isRefreshing = uiState.isRefreshing,
                    onNavigateBack = onNavigateBack,
                    onRefresh = { viewModel.muatDaftarChallenge(isRefresh = true) }
                )

                if (uiState.isRefreshing) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dimensionResource(R.dimen.bar_height_xs)),
                        color = colorResource(R.color.questify_primary),
                        trackColor = colorResource(R.color.questify_bar_track)
                    )
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = dimensionResource(R.dimen.spacing_md),
                        end = dimensionResource(R.dimen.spacing_md),
                        top = dimensionResource(R.dimen.spacing_sm),
                        bottom = dimensionResource(R.dimen.fab_bottom_clearance)
                    ),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
                ) {
                    item(key = "filter_challenge") {
                        FilterChallengeCard(
                            uiState = uiState,
                            nidnDosenAktif = nidnDosenAktif,
                            onSearchChange = viewModel::onSearchQueryChange,
                            onModulChange = viewModel::onModulFilterChange,
                            onToggleMilikSaya = { aktif ->
                                viewModel.onFilterChallengeSayaChange(aktif, nidnDosenAktif)
                            },
                            onResetFilter = viewModel::resetFilter
                        )
                    }

                    when (val status = uiState.status) {
                        is StatusKelolaChallenge.Loading -> {
                            item(key = "loading_challenge") {
                                LoadingChallengeCard()
                            }
                        }

                        is StatusKelolaChallenge.Error -> {
                            item(key = "error_challenge") {
                                ErrorChallengeCard(
                                    pesan = status.pesan,
                                    onRetry = { viewModel.muatDaftarChallenge() }
                                )
                            }
                        }

                        is StatusKelolaChallenge.Empty -> {
                            val hasFilter = uiState.searchQuery.isNotBlank() ||
                                    uiState.selectedModulId != null ||
                                    uiState.hanyaChallengeSaya
                            item(key = "empty_challenge") {
                                EmptyChallengeCard(
                                    hasFilter = hasFilter,
                                    onResetFilter = viewModel::resetFilter,
                                    onCreateClick = { viewModel.bukaDialogPilihanTambah() }
                                )
                            }
                        }

                        is StatusKelolaChallenge.Success -> {
                            items(
                                items = status.challenges,
                                key = { "challenge_${it.idChallenge}" }
                            ) { challenge ->
                                val isOwner = nidnDosenAktif.isNotBlank() &&
                                        challenge.nidn == nidnDosenAktif
                                ChallengeItemCard(
                                    challenge = challenge,
                                    isOwner = isOwner,
                                    onLihatSoal = {
                                        viewModel.lihatDetailChallenge(challenge.idChallenge)
                                    },
                                    onEdit = {
                                        viewModel.bukaFormEdit(challenge, nidnDosenAktif)
                                    },
                                    onDelete = {
                                        viewModel.konfirmasiHapusChallenge(challenge, nidnDosenAktif)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Dialog Pratinjau Detail Soal & Kunci Jawaban
        if (uiState.isLoadingPreview || uiState.challengePreview != null) {
            PreviewChallengeDialog(
                isLoading = uiState.isLoadingPreview,
                challenge = uiState.challengePreview,
                nidnDosenAktif = nidnDosenAktif,
                onDismiss = viewModel::tutupDetailChallenge,
                onEditClick = { target ->
                    viewModel.bukaFormEdit(target, nidnDosenAktif)
                }
            )
        }

        // Dialog Form Tambah / Edit Challenge
        if (uiState.form.isTerbuka) {
            FormChallengeDialog(
                form = uiState.form,
                modulsTersedia = uiState.modulsTersedia,
                onReloadModuls = viewModel::muatDaftarModul,
                onDismiss = viewModel::tutupForm,
                onModulChange = viewModel::onFormModulChange,
                onJudulChange = viewModel::onFormJudulChange,
                onTambahSoal = viewModel::tambahSoal,
                onHapusSoal = viewModel::hapusSoal,
                onPertanyaanChange = viewModel::onPertanyaanChange,
                onOpsiAChange = viewModel::onOpsiAChange,
                onOpsiBChange = viewModel::onOpsiBChange,
                onOpsiCChange = viewModel::onOpsiCChange,
                onOpsiDChange = viewModel::onOpsiDChange,
                onKunciChange = viewModel::onKunciJawabanChange,
                onClearApiError = viewModel::bersihkanErrorForm,
                onSubmit = { viewModel.simpanForm(nidnDosenAktif) }
            )
        }

        // Dialog Konfirmasi Hapus Challenge
        uiState.challengeUntukDihapus?.let { target ->
            DeleteChallengeDialog(
                challenge = target,
                isDeleting = uiState.isDeleting,
                onDismiss = viewModel::batalHapusChallenge,
                onConfirm = { viewModel.eksekusiHapusChallenge(nidnDosenAktif) }
            )
        }
        // Dialog Pilihan: Tambah Manual vs Import CSV
        if (uiState.importCsv.isDialogPilihTerbuka) {
            DialogPilihanTambahChallenge(
                onDismiss = viewModel::tutupDialogPilihanTambah,
                onPilihManual = viewModel::pilihTambahManual,
                onPilihCsv = viewModel::bukaDialogImportCsv
            )
        }

        // Dialog Form Import CSV Challenge
        if (uiState.importCsv.isDialogCsvTerbuka) {
            DialogImportCsvChallenge(
                state = uiState.importCsv,
                modulsTersedia = uiState.modulsTersedia,
                onReloadModuls = viewModel::muatDaftarModul,
                onModulChange = viewModel::onImportModulChange,
                onJudulChange = viewModel::onImportJudulChange,
                onDismiss = viewModel::tutupDialogImportCsv,
                onUnduhTemplate = {
                    simpanTemplateLauncher.launch("template_import_challenge.csv")
                },
                onPilihFile = {
                    if (viewModel.siapkanPilihFileCsv()) {
                        // Sertakan application/octet-stream agar file hasil drag-drop/adb tidak abu-abu
                        pilihCsvLauncher.launch(
                            arrayOf(
                                "text/csv",
                                "text/comma-separated-values",
                                "application/csv",
                                "application/vnd.ms-excel",
                                "text/plain",
                                "application/octet-stream"
                            )
                        )
                    }
                }
            )
        }

        // Dialog Loading Import CSV
        if (uiState.importCsv.isImporting) {
            DialogLoadingImportChallenge()
        }

        // Dialog Ringkasan Hasil Import CSV
        uiState.importCsv.hasilImport?.let { hasil ->
            DialogHasilImportCsvChallenge(
                hasil = hasil,
                pesanServer = uiState.importCsv.pesanHasilImport,
                onDismiss = viewModel::tutupHasilImportCsv,
                onEditChallenge = { challenge ->
                    viewModel.editChallengeDariHasilImport(challenge, nidnDosenAktif)
                }
            )
        }
    }
}

@Composable
private fun KelolaChallengeTopBar(
    isRefreshing: Boolean,
    onNavigateBack: () -> Unit,
    onRefresh: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = dimensionResource(R.dimen.spacing_sm),
                vertical = dimensionResource(R.dimen.spacing_sm)
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onNavigateBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.common_back),
                tint = colorResource(R.color.questify_text_primary)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.kelola_challenge_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colorResource(R.color.questify_text_primary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(R.string.kelola_challenge_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = colorResource(R.color.questify_text_secondary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        IconButton(onClick = onRefresh, enabled = !isRefreshing) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = stringResource(R.string.common_refresh),
                tint = colorResource(R.color.questify_text_primary)
            )
        }
    }
}

@Composable
private fun FilterChallengeCard(
    uiState: KelolaChallengeUiState,
    nidnDosenAktif: String,
    onSearchChange: (String) -> Unit,
    onModulChange: (Int?) -> Unit,
    onToggleMilikSaya: (Boolean) -> Unit,
    onResetFilter: () -> Unit
) {
    val hasFilter = uiState.searchQuery.isNotBlank() ||
            uiState.selectedModulId != null ||
            uiState.hanyaChallengeSaya

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_lg)),
        color = colorResource(R.color.questify_glass_surface),
        border = BorderStroke(
            dimensionResource(R.dimen.stroke_thin),
            colorResource(R.color.questify_glass_border)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.spacing_md)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
        ) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = {
                    Text(
                        text = stringResource(R.string.kelola_challenge_search_placeholder),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.common_clear_search)
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                colors = challengeInputColors()
            )

            val selectedModulText = uiState.selectedModulId?.let { id ->
                uiState.modulsTersedia.firstOrNull { it.idModul == id }?.judulModul
                    ?: stringResource(R.string.common_modul_fallback, id)
            } ?: stringResource(R.string.analitik_dosen_semua_modul)

            ChallengeDropdownField(
                selectedText = selectedModulText,
                placeholder = stringResource(R.string.analitik_dosen_semua_modul),
                errorText = null,
                options = listOf(null to stringResource(R.string.analitik_dosen_semua_modul)) +
                        uiState.modulsTersedia.map { it.idModul to it.judulModul },
                onSelect = onModulChange
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    onClick = { onToggleMilikSaya(!uiState.hanyaChallengeSaya) },
                    enabled = nidnDosenAktif.isNotBlank() || uiState.hanyaChallengeSaya,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_pill)),
                    color = colorResource(
                        if (uiState.hanyaChallengeSaya) R.color.questify_chip_selected_bg
                        else R.color.questify_chip_bg
                    ),
                    border = BorderStroke(
                        dimensionResource(R.dimen.stroke_thin),
                        colorResource(
                            if (uiState.hanyaChallengeSaya) R.color.questify_primary
                            else R.color.questify_glass_border
                        )
                    ),
                    modifier = Modifier.heightIn(min = dimensionResource(R.dimen.chip_min_height))
                ) {
                    Box(
                        modifier = Modifier.padding(
                            horizontal = dimensionResource(R.dimen.spacing_md),
                            vertical = dimensionResource(R.dimen.badge_pad_v)
                        ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.kelola_challenge_filter_saya),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (uiState.hanyaChallengeSaya) {
                                FontWeight.Bold
                            } else {
                                FontWeight.Medium
                            },
                            color = colorResource(R.color.questify_text_primary)
                        )
                    }
                }

                if (hasFilter) {
                    TextButton(onClick = onResetFilter) {
                        Text(
                            text = stringResource(R.string.common_reset_filter),
                            color = colorResource(R.color.questify_info_text)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChallengeItemCard(
    challenge: DataChallenge,
    isOwner: Boolean,
    onLihatSoal: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_lg)),
        color = colorResource(R.color.questify_glass_surface),
        border = BorderStroke(
            dimensionResource(R.dimen.stroke_thin),
            colorResource(R.color.questify_glass_border)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.spacing_md)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xxs))
                ) {
                    Text(
                        text = challenge.judulChallenge,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colorResource(R.color.questify_text_primary),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = challenge.judulModul
                            ?: stringResource(R.string.common_modul_fallback, challenge.idModul),
                        style = MaterialTheme.typography.bodySmall,
                        color = colorResource(R.color.questify_text_secondary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))

                ChallengeBadge(
                    text = stringResource(R.string.kelola_challenge_jumlah_soal, challenge.jumlahSoal),
                    bgColor = colorResource(R.color.questify_info_bg),
                    borderColor = colorResource(R.color.questify_info_border),
                    textColor = colorResource(R.color.questify_info_text)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(
                        R.string.kelola_challenge_dosen_prefix,
                        challenge.namaDosen ?: challenge.nidn
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = colorResource(R.color.questify_text_muted),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (isOwner) {
                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
                    ChallengeBadge(
                        text = stringResource(R.string.kelola_challenge_badge_owner),
                        bgColor = colorResource(R.color.questify_success_bg),
                        borderColor = colorResource(R.color.questify_success_border),
                        textColor = colorResource(R.color.questify_success_text)
                    )
                }
            }

            HorizontalDivider(
                thickness = dimensionResource(R.dimen.stroke_thin),
                color = colorResource(R.color.questify_glass_border)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onLihatSoal) {
                    Icon(
                        imageVector = Icons.Rounded.Visibility,
                        contentDescription = null,
                        tint = colorResource(R.color.questify_info_text),
                        modifier = Modifier.size(dimensionResource(R.dimen.icon_xs))
                    )
                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                    Text(
                        text = stringResource(R.string.kelola_challenge_lihat_soal),
                        color = colorResource(R.color.questify_info_text)
                    )
                }

                if (isOwner) {
                    TextButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            tint = colorResource(R.color.questify_text_primary),
                            modifier = Modifier.size(dimensionResource(R.dimen.icon_xs))
                        )
                        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                        Text(
                            text = stringResource(R.string.common_edit),
                            color = colorResource(R.color.questify_text_primary)
                        )
                    }

                    TextButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = colorResource(R.color.questify_error_text),
                            modifier = Modifier.size(dimensionResource(R.dimen.icon_xs))
                        )
                        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                        Text(
                            text = stringResource(R.string.common_delete),
                            color = colorResource(R.color.questify_error_text)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewChallengeDialog(
    isLoading: Boolean,
    challenge: DataChallenge?,
    nidnDosenAktif: String,
    onDismiss: () -> Unit,
    onEditClick: (DataChallenge) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(
                    horizontal = dimensionResource(R.dimen.dialog_margin_h),
                    vertical = dimensionResource(R.dimen.dialog_margin_v)
                ),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_lg)),
                color = colorResource(R.color.questify_dialog_surface),
                border = BorderStroke(
                    dimensionResource(R.dimen.stroke_thin),
                    colorResource(R.color.questify_glass_border)
                )
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = dimensionResource(R.dimen.spacing_md),
                                end = dimensionResource(R.dimen.spacing_xs),
                                top = dimensionResource(R.dimen.spacing_sm),
                                bottom = dimensionResource(R.dimen.spacing_sm)
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.challenge_preview_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colorResource(R.color.questify_text_primary)
                            )
                            challenge?.let {
                                Text(
                                    text = it.judulChallenge,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorResource(R.color.questify_text_secondary),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.common_close),
                                tint = colorResource(R.color.questify_text_primary)
                            )
                        }
                    }

                    HorizontalDivider(
                        thickness = dimensionResource(R.dimen.stroke_thin),
                        color = colorResource(R.color.questify_glass_border)
                    )

                    if (isLoading || challenge == null) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = colorResource(R.color.questify_primary))
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(dimensionResource(R.dimen.spacing_md)),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
                        ) {
                            item(key = "preview_meta") {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                                    color = colorResource(R.color.questify_glass_surface),
                                    border = BorderStroke(
                                        dimensionResource(R.dimen.stroke_thin),
                                        colorResource(R.color.questify_glass_border)
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(dimensionResource(R.dimen.spacing_md)),
                                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xxs))
                                    ) {
                                        Text(
                                            text = challenge.judulModul
                                                ?: stringResource(R.string.common_modul_fallback, challenge.idModul),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colorResource(R.color.questify_text_primary)
                                        )
                                        Text(
                                            text = stringResource(
                                                R.string.kelola_challenge_dosen_prefix,
                                                challenge.namaDosen ?: challenge.nidn
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colorResource(R.color.questify_text_secondary)
                                        )
                                        Text(
                                            text = stringResource(
                                                R.string.kelola_challenge_jumlah_soal,
                                                challenge.soal.size
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colorResource(R.color.questify_info_text)
                                        )
                                    }
                                }
                            }

                            if (challenge.soal.isEmpty()) {
                                item(key = "preview_empty") {
                                    Text(
                                        text = stringResource(R.string.challenge_preview_empty_soal),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colorResource(R.color.questify_text_secondary),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(dimensionResource(R.dimen.spacing_lg))
                                    )
                                }
                            } else {
                                items(
                                    items = challenge.soal,
                                    key = { "preview_soal_${it.idSoal}_${it.nomorSoal}" }
                                ) { soal ->
                                    PreviewSoalCard(soal = soal)
                                }
                            }
                        }

                        HorizontalDivider(
                            thickness = dimensionResource(R.dimen.stroke_thin),
                            color = colorResource(R.color.questify_glass_border)
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(dimensionResource(R.dimen.spacing_md)),
                            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                        ) {
                            OutlinedButton(
                                onClick = onDismiss,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                                border = BorderStroke(
                                    dimensionResource(R.dimen.stroke_thin),
                                    colorResource(R.color.questify_glass_border)
                                )
                            ) {
                                Text(
                                    text = stringResource(R.string.common_close),
                                    color = colorResource(R.color.questify_text_primary)
                                )
                            }

                            val isOwner = nidnDosenAktif.isNotBlank() && challenge.nidn == nidnDosenAktif
                            if (isOwner) {
                                Button(
                                    onClick = { onEditClick(challenge) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colorResource(R.color.questify_primary),
                                        contentColor = colorResource(R.color.questify_text_primary)
                                    )
                                ) {
                                    Text(text = stringResource(R.string.common_edit))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewSoalCard(soal: SoalChallenge) {
    val kunci = soal.kunciJawaban?.uppercase().orEmpty()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
        color = colorResource(R.color.questify_glass_surface),
        border = BorderStroke(
            dimensionResource(R.dimen.stroke_thin),
            colorResource(R.color.questify_glass_border)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.spacing_md)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
        ) {
            ChallengeBadge(
                text = stringResource(R.string.challenge_preview_nomor_soal, soal.nomorSoal),
                bgColor = colorResource(R.color.questify_chip_selected_bg),
                borderColor = colorResource(R.color.questify_primary),
                textColor = colorResource(R.color.questify_text_primary)
            )

            Text(
                text = soal.pertanyaan,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = colorResource(R.color.questify_text_primary)
            )

            Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))) {
                soal.daftarOpsi.forEach { (huruf, teksOpsi) ->
                    val isKunci = huruf.equals(kunci, ignoreCase = true)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_sm)),
                        color = colorResource(
                            if (isKunci) R.color.questify_success_bg else R.color.questify_input_bg
                        ),
                        border = BorderStroke(
                            dimensionResource(R.dimen.stroke_thin),
                            colorResource(
                                if (isKunci) R.color.questify_success_border
                                else R.color.questify_glass_border
                            )
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = dimensionResource(R.dimen.spacing_sm),
                                    vertical = dimensionResource(R.dimen.spacing_sm)
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                        ) {
                            Text(
                                text = huruf,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = colorResource(
                                    if (isKunci) R.color.questify_success_text
                                    else R.color.questify_text_secondary
                                )
                            )
                            Text(
                                text = teksOpsi,
                                style = MaterialTheme.typography.bodySmall,
                                color = colorResource(
                                    if (isKunci) R.color.questify_success_text
                                    else R.color.questify_text_primary
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            if (isKunci) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = stringResource(R.string.cd_key_badge),
                                    tint = colorResource(R.color.questify_success_text),
                                    modifier = Modifier.size(dimensionResource(R.dimen.icon_xs))
                                )
                                Text(
                                    text = stringResource(R.string.challenge_preview_kunci_badge),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colorResource(R.color.questify_success_text)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FormChallengeDialog(
    form: FormChallengeState,
    modulsTersedia: List<DataModul>,
    onReloadModuls: () -> Unit,
    onDismiss: () -> Unit,
    onModulChange: (Int) -> Unit,
    onJudulChange: (String) -> Unit,
    onTambahSoal: () -> Unit,
    onHapusSoal: (Long) -> Unit,
    onPertanyaanChange: (Long, String) -> Unit,
    onOpsiAChange: (Long, String) -> Unit,
    onOpsiBChange: (Long, String) -> Unit,
    onOpsiCChange: (Long, String) -> Unit,
    onOpsiDChange: (Long, String) -> Unit,
    onKunciChange: (Long, String) -> Unit,
    onClearApiError: () -> Unit,
    onSubmit: () -> Unit
) {
    Dialog(
        onDismissRequest = { if (!form.isSubmitting) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .padding(
                    horizontal = dimensionResource(R.dimen.dialog_margin_h),
                    vertical = dimensionResource(R.dimen.dialog_margin_v)
                ),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_lg)),
                color = colorResource(R.color.questify_dialog_surface),
                border = BorderStroke(
                    dimensionResource(R.dimen.stroke_thin),
                    colorResource(R.color.questify_glass_border)
                )
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = dimensionResource(R.dimen.spacing_md),
                                end = dimensionResource(R.dimen.spacing_xs),
                                top = dimensionResource(R.dimen.spacing_sm),
                                bottom = dimensionResource(R.dimen.spacing_sm)
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(
                                if (form.isModeEdit) R.string.challenge_form_title_edit
                                else R.string.challenge_form_title_create
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colorResource(R.color.questify_text_primary),
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onDismiss, enabled = !form.isSubmitting) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.common_close),
                                tint = colorResource(R.color.questify_text_primary)
                            )
                        }
                    }

                    HorizontalDivider(
                        thickness = dimensionResource(R.dimen.stroke_thin),
                        color = colorResource(R.color.questify_glass_border)
                    )

                    if (form.isLoadingDetail) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = colorResource(R.color.questify_primary))
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(dimensionResource(R.dimen.spacing_md)),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
                        ) {
                            form.pesanErrorApi?.let { errorMsg ->
                                item(key = "form_api_error") {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                                        color = colorResource(R.color.questify_error_bg),
                                        border = BorderStroke(
                                            dimensionResource(R.dimen.stroke_thin),
                                            colorResource(R.color.questify_error_border)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(dimensionResource(R.dimen.spacing_sm)),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.ErrorOutline,
                                                contentDescription = null,
                                                tint = colorResource(R.color.questify_error_text),
                                                modifier = Modifier.size(dimensionResource(R.dimen.icon_sm))
                                            )
                                            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
                                            Text(
                                                text = errorMsg,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colorResource(R.color.questify_error_text),
                                                modifier = Modifier.weight(1f)
                                            )
                                            IconButton(onClick = onClearApiError) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = stringResource(R.string.common_close),
                                                    tint = colorResource(R.color.questify_error_text),
                                                    modifier = Modifier.size(dimensionResource(R.dimen.icon_xs))
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (form.isModeEdit) {
                                item(key = "form_edit_warning") {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                                        color = colorResource(R.color.questify_warning_bg),
                                        border = BorderStroke(
                                            dimensionResource(R.dimen.stroke_thin),
                                            colorResource(R.color.questify_warning_border)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(dimensionResource(R.dimen.spacing_sm)),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(
                                                dimensionResource(R.dimen.spacing_sm)
                                            )
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Info,
                                                contentDescription = stringResource(R.string.cd_info_icon),
                                                tint = colorResource(R.color.questify_warning_text),
                                                modifier = Modifier.size(dimensionResource(R.dimen.icon_xs))
                                            )
                                            Text(
                                                text = stringResource(R.string.challenge_form_edit_warning),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colorResource(R.color.questify_warning_text)
                                            )
                                        }
                                    }
                                }
                            }

                            item(key = "form_header_fields") {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(
                                        dimensionResource(R.dimen.spacing_md)
                                    )
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(
                                            dimensionResource(R.dimen.spacing_xxs)
                                        )
                                    ) {
                                        Text(
                                            text = stringResource(R.string.challenge_form_label_modul),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colorResource(R.color.questify_text_secondary)
                                        )
                                        val selectedModulLabel = form.idModulTerpilih?.let { id ->
                                            modulsTersedia.firstOrNull { it.idModul == id }?.judulModul
                                                ?: stringResource(R.string.common_modul_fallback, id)
                                        }
                                        ChallengeDropdownField(
                                            selectedText = selectedModulLabel,
                                            placeholder = stringResource(R.string.challenge_form_placeholder_modul),
                                            errorText = form.fieldError.idModul,
                                            options = modulsTersedia.map { it.idModul to it.judulModul },
                                            enabled = !form.isSubmitting,
                                            emptyText = stringResource(R.string.challenge_form_modul_empty),
                                            reloadText = stringResource(R.string.challenge_form_modul_reload),
                                            onReload = onReloadModuls,
                                            onSelect = { id -> if (id != null) onModulChange(id) }
                                        )
                                    }

                                    OutlinedTextField(
                                        value = form.judulChallenge,
                                        onValueChange = onJudulChange,
                                        modifier = Modifier.fillMaxWidth(),
                                        enabled = !form.isSubmitting,
                                        singleLine = true,
                                        label = {
                                            Text(stringResource(R.string.challenge_form_label_judul))
                                        },
                                        placeholder = {
                                            Text(stringResource(R.string.challenge_form_placeholder_judul))
                                        },
                                        isError = form.fieldError.judulChallenge != null,
                                        supportingText = {
                                            val err = form.fieldError.judulChallenge
                                            if (err != null) {
                                                Text(
                                                    text = err,
                                                    color = colorResource(R.color.questify_error_text)
                                                )
                                            } else {
                                                Text(
                                                    text = stringResource(
                                                        R.string.challenge_form_judul_helper,
                                                        form.judulChallenge.length,
                                                        KelolaChallengeViewModel.MAX_JUDUL_LENGTH
                                                    ),
                                                    color = colorResource(R.color.questify_text_muted)
                                                )
                                            }
                                        },
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                                        colors = challengeInputColors()
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = stringResource(
                                                R.string.challenge_form_section_soal,
                                                form.daftarSoal.size
                                            ),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colorResource(R.color.questify_text_primary)
                                        )
                                    }

                                    form.fieldError.soalUmum?.let { errUmum ->
                                        Text(
                                            text = errUmum,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colorResource(R.color.questify_error_text)
                                        )
                                    }
                                }
                            }

                            itemsIndexed(
                                items = form.daftarSoal,
                                key = { _, item -> "draft_soal_${item.localKey}" }
                            ) { index, draft ->
                                DraftSoalEditorCard(
                                    index = index,
                                    draft = draft,
                                    error = form.fieldError.soalErrors[draft.localKey],
                                    enabled = !form.isSubmitting,
                                    canDelete = form.daftarSoal.size > 1 && !form.isSubmitting,
                                    onDelete = { onHapusSoal(draft.localKey) },
                                    onPertanyaanChange = { onPertanyaanChange(draft.localKey, it) },
                                    onOpsiAChange = { onOpsiAChange(draft.localKey, it) },
                                    onOpsiBChange = { onOpsiBChange(draft.localKey, it) },
                                    onOpsiCChange = { onOpsiCChange(draft.localKey, it) },
                                    onOpsiDChange = { onOpsiDChange(draft.localKey, it) },
                                    onKunciChange = { onKunciChange(draft.localKey, it) }
                                )
                            }

                            item(key = "form_add_soal") {
                                OutlinedButton(
                                    onClick = onTambahSoal,
                                    enabled = !form.isSubmitting,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(dimensionResource(R.dimen.button_height)),
                                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                                    border = BorderStroke(
                                        dimensionResource(R.dimen.stroke_thin),
                                        colorResource(R.color.questify_primary)
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        tint = colorResource(R.color.questify_text_primary),
                                        modifier = Modifier.size(dimensionResource(R.dimen.icon_sm))
                                    )
                                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
                                    Text(
                                        text = stringResource(R.string.challenge_form_add_soal),
                                        color = colorResource(R.color.questify_text_primary),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        HorizontalDivider(
                            thickness = dimensionResource(R.dimen.stroke_thin),
                            color = colorResource(R.color.questify_glass_border)
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(dimensionResource(R.dimen.spacing_md)),
                            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                        ) {
                            OutlinedButton(
                                onClick = onDismiss,
                                enabled = !form.isSubmitting,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(dimensionResource(R.dimen.button_height)),
                                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                                border = BorderStroke(
                                    dimensionResource(R.dimen.stroke_thin),
                                    colorResource(R.color.questify_glass_border)
                                )
                            ) {
                                Text(
                                    text = stringResource(R.string.common_cancel),
                                    color = colorResource(R.color.questify_text_primary)
                                )
                            }

                            Button(
                                onClick = onSubmit,
                                enabled = !form.isSubmitting,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(dimensionResource(R.dimen.button_height)),
                                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colorResource(R.color.questify_primary),
                                    contentColor = colorResource(R.color.questify_text_primary),
                                    disabledContainerColor = colorResource(R.color.questify_primary_disabled),
                                    disabledContentColor = colorResource(R.color.questify_text_secondary)
                                )
                            ) {
                                if (form.isSubmitting) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(dimensionResource(R.dimen.progress_inline_size)),
                                        strokeWidth = dimensionResource(R.dimen.progress_stroke_width),
                                        color = colorResource(R.color.questify_text_primary)
                                    )
                                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                                    Text(text = stringResource(R.string.challenge_form_submitting))
                                } else {
                                    Text(
                                        text = stringResource(
                                            if (form.isModeEdit) R.string.challenge_form_submit_edit
                                            else R.string.challenge_form_submit_create
                                        ),
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DraftSoalEditorCard(
    index: Int,
    draft: DraftSoalChallenge,
    error: DraftSoalError?,
    enabled: Boolean,
    canDelete: Boolean,
    onDelete: () -> Unit,
    onPertanyaanChange: (String) -> Unit,
    onOpsiAChange: (String) -> Unit,
    onOpsiBChange: (String) -> Unit,
    onOpsiCChange: (String) -> Unit,
    onOpsiDChange: (String) -> Unit,
    onKunciChange: (String) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
        color = colorResource(R.color.questify_glass_surface),
        border = BorderStroke(
            dimensionResource(R.dimen.stroke_thin),
            colorResource(
                if (error?.adaError == true) R.color.questify_error_border
                else R.color.questify_glass_border
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.spacing_md)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChallengeBadge(
                    text = stringResource(R.string.challenge_form_soal_number, index + 1),
                    bgColor = colorResource(R.color.questify_chip_selected_bg),
                    borderColor = colorResource(R.color.questify_primary),
                    textColor = colorResource(R.color.questify_text_primary)
                )
                IconButton(onClick = onDelete, enabled = canDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete_soal),
                        tint = colorResource(
                            if (canDelete) R.color.questify_error_text
                            else R.color.questify_text_muted
                        )
                    )
                }
            }

            OutlinedTextField(
                value = draft.pertanyaan,
                onValueChange = onPertanyaanChange,
                modifier = Modifier.fillMaxWidth(),
                enabled = enabled,
                minLines = 2,
                maxLines = 4,
                label = { Text(stringResource(R.string.challenge_form_label_pertanyaan)) },
                placeholder = { Text(stringResource(R.string.challenge_form_placeholder_pertanyaan)) },
                isError = error?.pertanyaan != null,
                supportingText = error?.pertanyaan?.let { msg ->
                    { Text(text = msg, color = colorResource(R.color.questify_error_text)) }
                },
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                colors = challengeInputColors()
            )

            OpsiInputField(
                value = draft.opsiA,
                label = stringResource(R.string.challenge_form_label_opsi_a),
                errorMsg = error?.opsiA,
                enabled = enabled,
                onValueChange = onOpsiAChange
            )
            OpsiInputField(
                value = draft.opsiB,
                label = stringResource(R.string.challenge_form_label_opsi_b),
                errorMsg = error?.opsiB,
                enabled = enabled,
                onValueChange = onOpsiBChange
            )
            OpsiInputField(
                value = draft.opsiC,
                label = stringResource(R.string.challenge_form_label_opsi_c),
                errorMsg = error?.opsiC,
                enabled = enabled,
                onValueChange = onOpsiCChange
            )
            OpsiInputField(
                value = draft.opsiD,
                label = stringResource(R.string.challenge_form_label_opsi_d),
                errorMsg = error?.opsiD,
                enabled = enabled,
                onValueChange = onOpsiDChange
            )

            error?.opsiDuplikat?.let { dupMsg ->
                Text(
                    text = dupMsg,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorResource(R.color.questify_error_text)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))) {
                Text(
                    text = stringResource(R.string.challenge_form_label_kunci),
                    style = MaterialTheme.typography.labelMedium,
                    color = colorResource(R.color.questify_text_secondary)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                ) {
                    KelolaChallengeViewModel.VALID_KUNCI.forEach { huruf ->
                        val isSelected = draft.kunciJawaban.equals(huruf, ignoreCase = true)
                        Surface(
                            onClick = { onKunciChange(huruf) },
                            enabled = enabled,
                            modifier = Modifier
                                .weight(1f)
                                .height(dimensionResource(R.dimen.kunci_btn_size)),
                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                            color = colorResource(
                                if (isSelected) R.color.questify_success_bg
                                else R.color.questify_input_bg
                            ),
                            border = BorderStroke(
                                dimensionResource(R.dimen.stroke_thin),
                                colorResource(
                                    if (isSelected) R.color.questify_success_border
                                    else R.color.questify_glass_border
                                )
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = huruf,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = colorResource(
                                        if (isSelected) R.color.questify_success_text
                                        else R.color.questify_text_primary
                                    )
                                )
                            }
                        }
                    }
                }
                error?.kunciJawaban?.let { kunciErr ->
                    Text(
                        text = kunciErr,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorResource(R.color.questify_error_text)
                    )
                }
            }
        }
    }
}

@Composable
private fun OpsiInputField(
    value: String,
    label: String,
    errorMsg: String?,
    enabled: Boolean,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        singleLine = true,
        label = { Text(label) },
        isError = errorMsg != null,
        supportingText = errorMsg?.let { msg ->
            { Text(text = msg, color = colorResource(R.color.questify_error_text)) }
        },
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
        colors = challengeInputColors()
    )
}

@Composable
private fun <T> ChallengeDropdownField(
    selectedText: String?,
    placeholder: String,
    errorText: String?,
    options: List<Pair<T, String>>,
    onSelect: (T) -> Unit,
    enabled: Boolean = true,
    emptyText: String? = null,
    reloadText: String? = null,
    onReload: (() -> Unit)? = null
) {
    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xxs))) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                onClick = { if (enabled) expanded = true },
                enabled = enabled,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                color = colorResource(R.color.questify_input_bg),
                border = BorderStroke(
                    dimensionResource(R.dimen.stroke_thin),
                    colorResource(
                        if (errorText != null) R.color.questify_error_border
                        else R.color.questify_glass_border
                    )
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = dimensionResource(R.dimen.spacing_md),
                            vertical = dimensionResource(R.dimen.spacing_sm)
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = selectedText ?: placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorResource(
                            if (selectedText != null) R.color.questify_text_primary
                            else R.color.questify_text_muted
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = stringResource(R.string.cd_dropdown_icon),
                        tint = colorResource(R.color.questify_text_secondary)
                    )
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier
                    .background(colorResource(R.color.questify_dialog_surface))
                    .fillMaxWidth(0.85f)
            ) {
                if (options.isEmpty()) {
                    emptyText?.let {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = it,
                                    color = colorResource(R.color.questify_text_muted)
                                )
                            },
                            enabled = false,
                            onClick = {}
                        )
                    }
                    if (reloadText != null && onReload != null) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = reloadText,
                                    color = colorResource(R.color.questify_info_text)
                                )
                            },
                            onClick = {
                                expanded = false
                                onReload()
                            }
                        )
                    }
                } else {
                    options.forEach { (value, text) ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = text,
                                    color = colorResource(R.color.questify_text_primary),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            onClick = {
                                expanded = false
                                onSelect(value)
                            }
                        )
                    }
                }
            }
        }

        if (errorText != null) {
            Text(
                text = errorText,
                style = MaterialTheme.typography.bodySmall,
                color = colorResource(R.color.questify_error_text)
            )
        }
    }
}

@Composable
private fun DeleteChallengeDialog(
    challenge: DataChallenge,
    isDeleting: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!isDeleting) onDismiss() },
        containerColor = colorResource(R.color.questify_dialog_surface),
        titleContentColor = colorResource(R.color.questify_text_primary),
        textContentColor = colorResource(R.color.questify_text_secondary),
        title = {
            Text(
                text = stringResource(R.string.challenge_delete_title),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = stringResource(
                    R.string.challenge_delete_message,
                    challenge.judulChallenge
                )
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isDeleting) {
                Text(
                    text = stringResource(R.string.common_cancel),
                    color = colorResource(R.color.questify_text_secondary)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = !isDeleting,
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorResource(R.color.questify_error_border),
                    contentColor = colorResource(R.color.questify_text_primary)
                )
            ) {
                if (isDeleting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(dimensionResource(R.dimen.progress_inline_size)),
                        strokeWidth = dimensionResource(R.dimen.progress_stroke_width),
                        color = colorResource(R.color.questify_text_primary)
                    )
                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                    Text(text = stringResource(R.string.challenge_deleting))
                } else {
                    Text(text = stringResource(R.string.common_delete))
                }
            }
        }
    )
}

@Composable
private fun ChallengeBadge(
    text: String,
    bgColor: Color,
    borderColor: Color,
    textColor: Color
) {
    Surface(
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_pill)),
        color = bgColor,
        border = BorderStroke(dimensionResource(R.dimen.stroke_thin), borderColor)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            modifier = Modifier.padding(
                horizontal = dimensionResource(R.dimen.badge_pad_h),
                vertical = dimensionResource(R.dimen.badge_pad_v)
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun LoadingChallengeCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_lg)),
        color = colorResource(R.color.questify_glass_surface),
        border = BorderStroke(
            dimensionResource(R.dimen.stroke_thin),
            colorResource(R.color.questify_glass_border)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.spacing_xl)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
        ) {
            CircularProgressIndicator(color = colorResource(R.color.questify_primary))
            Text(
                text = stringResource(R.string.common_loading),
                style = MaterialTheme.typography.bodyMedium,
                color = colorResource(R.color.questify_text_secondary)
            )
        }
    }
}

@Composable
private fun ErrorChallengeCard(pesan: String, onRetry: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_lg)),
        color = colorResource(R.color.questify_error_bg),
        border = BorderStroke(
            dimensionResource(R.dimen.stroke_thin),
            colorResource(R.color.questify_error_border)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.spacing_lg)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = colorResource(R.color.questify_error_text),
                modifier = Modifier.size(dimensionResource(R.dimen.icon_lg))
            )
            Text(
                text = pesan,
                style = MaterialTheme.typography.bodyMedium,
                color = colorResource(R.color.questify_error_text),
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onRetry,
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorResource(R.color.questify_primary),
                    contentColor = colorResource(R.color.questify_text_primary)
                )
            ) {
                Text(text = stringResource(R.string.common_retry))
            }
        }
    }
}

@Composable
private fun EmptyChallengeCard(
    hasFilter: Boolean,
    onResetFilter: () -> Unit,
    onCreateClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_lg)),
        color = colorResource(R.color.questify_glass_surface),
        border = BorderStroke(
            dimensionResource(R.dimen.stroke_thin),
            colorResource(R.color.questify_glass_border)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.spacing_lg)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
        ) {
            Icon(
                imageVector = Icons.Rounded.Quiz,
                contentDescription = null,
                tint = colorResource(R.color.questify_text_muted),
                modifier = Modifier.size(dimensionResource(R.dimen.icon_lg))
            )
            Text(
                text = stringResource(R.string.kelola_challenge_empty_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colorResource(R.color.questify_text_primary)
            )
            Text(
                text = stringResource(R.string.kelola_challenge_empty_desc),
                style = MaterialTheme.typography.bodySmall,
                color = colorResource(R.color.questify_text_secondary),
                textAlign = TextAlign.Center
            )
            if (hasFilter) {
                TextButton(onClick = onResetFilter) {
                    Text(
                        text = stringResource(R.string.common_reset_filter),
                        color = colorResource(R.color.questify_info_text)
                    )
                }
            } else {
                Button(
                    onClick = onCreateClick,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorResource(R.color.questify_primary),
                        contentColor = colorResource(R.color.questify_text_primary)
                    )
                ) {
                    Text(text = stringResource(R.string.kelola_challenge_fab))
                }
            }
        }
    }
}

@Composable
private fun DialogPilihanTambahChallenge(
    onDismiss: () -> Unit,
    onPilihManual: () -> Unit,
    onPilihCsv: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colorResource(R.color.questify_dialog_surface),
        titleContentColor = colorResource(R.color.questify_text_primary),
        textContentColor = colorResource(R.color.questify_text_secondary),
        title = {
            Text(
                text = stringResource(R.string.challenge_import_choice_title),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))) {
                Text(
                    text = stringResource(R.string.challenge_import_choice_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = colorResource(R.color.questify_text_secondary)
                )

                PilihanTambahChallengeItem(
                    icon = Icons.Rounded.Description,
                    title = stringResource(R.string.challenge_import_choice_manual_title),
                    description = stringResource(R.string.challenge_import_choice_manual_desc),
                    onClick = onPilihManual
                )

                PilihanTambahChallengeItem(
                    icon = Icons.Rounded.UploadFile,
                    title = stringResource(R.string.challenge_import_choice_csv_title),
                    description = stringResource(R.string.challenge_import_choice_csv_desc),
                    onClick = onPilihCsv
                )
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.common_cancel),
                    color = colorResource(R.color.questify_text_secondary)
                )
            }
        }
    )
}

@Composable
private fun PilihanTambahChallengeItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
        color = colorResource(R.color.questify_glass_surface),
        border = BorderStroke(
            dimensionResource(R.dimen.stroke_thin),
            colorResource(R.color.questify_glass_border)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.spacing_md)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
        ) {
            Surface(
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_sm)),
                color = colorResource(R.color.questify_info_bg),
                border = BorderStroke(
                    dimensionResource(R.dimen.stroke_thin),
                    colorResource(R.color.questify_info_border)
                )
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colorResource(R.color.questify_info_text),
                    modifier = Modifier
                        .padding(dimensionResource(R.dimen.spacing_sm))
                        .size(dimensionResource(R.dimen.icon_sm))
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xxs))
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colorResource(R.color.questify_text_primary)
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorResource(R.color.questify_text_secondary)
                )
            }
        }
    }
}

@Composable
private fun DialogImportCsvChallenge(
    state: ImportCsvChallengeState,
    modulsTersedia: List<DataModul>,
    onReloadModuls: () -> Unit,
    onModulChange: (Int) -> Unit,
    onJudulChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onUnduhTemplate: () -> Unit,
    onPilihFile: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .padding(
                    horizontal = dimensionResource(R.dimen.dialog_margin_h),
                    vertical = dimensionResource(R.dimen.dialog_margin_v)
                ),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_lg)),
                color = colorResource(R.color.questify_dialog_surface),
                border = BorderStroke(
                    dimensionResource(R.dimen.stroke_thin),
                    colorResource(R.color.questify_glass_border)
                )
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = dimensionResource(R.dimen.spacing_md),
                                end = dimensionResource(R.dimen.spacing_xs),
                                top = dimensionResource(R.dimen.spacing_sm),
                                bottom = dimensionResource(R.dimen.spacing_sm)
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.challenge_import_dialog_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colorResource(R.color.questify_text_primary),
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.common_close),
                                tint = colorResource(R.color.questify_text_primary)
                            )
                        }
                    }

                    HorizontalDivider(
                        thickness = dimensionResource(R.dimen.stroke_thin),
                        color = colorResource(R.color.questify_glass_border)
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(dimensionResource(R.dimen.spacing_md)),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
                    ) {
                        state.fileError?.let { errorMsg ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                                color = colorResource(R.color.questify_error_bg),
                                border = BorderStroke(
                                    dimensionResource(R.dimen.stroke_thin),
                                    colorResource(R.color.questify_error_border)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(dimensionResource(R.dimen.spacing_sm)),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ErrorOutline,
                                        contentDescription = null,
                                        tint = colorResource(R.color.questify_error_text),
                                        modifier = Modifier.size(dimensionResource(R.dimen.icon_sm))
                                    )
                                    Text(
                                        text = errorMsg,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorResource(R.color.questify_error_text),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        // Pilih Modul
                        Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xxs))) {
                            Text(
                                text = stringResource(R.string.challenge_form_label_modul),
                                style = MaterialTheme.typography.labelMedium,
                                color = colorResource(R.color.questify_text_secondary)
                            )
                            val selectedModulLabel = state.idModulTerpilih?.let { id ->
                                modulsTersedia.firstOrNull { it.idModul == id }?.judulModul
                                    ?: stringResource(R.string.common_modul_fallback, id)
                            }
                            ChallengeDropdownField(
                                selectedText = selectedModulLabel,
                                placeholder = stringResource(R.string.challenge_form_placeholder_modul),
                                errorText = state.idModulError,
                                options = modulsTersedia.map { it.idModul to it.judulModul },
                                emptyText = stringResource(R.string.challenge_form_modul_empty),
                                reloadText = stringResource(R.string.challenge_form_modul_reload),
                                onReload = onReloadModuls,
                                onSelect = { id -> if (id != null) onModulChange(id) }
                            )
                        }

                        // Judul Challenge
                        OutlinedTextField(
                            value = state.judulChallenge,
                            onValueChange = onJudulChange,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text(stringResource(R.string.challenge_form_label_judul)) },
                            placeholder = { Text(stringResource(R.string.challenge_form_placeholder_judul)) },
                            isError = state.judulError != null,
                            supportingText = {
                                val err = state.judulError
                                if (err != null) {
                                    Text(
                                        text = err,
                                        color = colorResource(R.color.questify_error_text)
                                    )
                                } else {
                                    Text(
                                        text = stringResource(
                                            R.string.challenge_form_judul_helper,
                                            state.judulChallenge.length,
                                            KelolaChallengeViewModel.MAX_JUDUL_LENGTH
                                        ),
                                        color = colorResource(R.color.questify_text_muted)
                                    )
                                }
                            },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                            colors = challengeInputColors()
                        )

                        // Panduan Format CSV
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                            color = colorResource(R.color.questify_info_bg),
                            border = BorderStroke(
                                dimensionResource(R.dimen.stroke_thin),
                                colorResource(R.color.questify_info_border)
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(dimensionResource(R.dimen.spacing_sm)),
                                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))
                            ) {
                                Text(
                                    text = stringResource(R.string.challenge_import_guide_title),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colorResource(R.color.questify_info_text)
                                )
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_sm)),
                                    color = colorResource(R.color.questify_input_bg)
                                ) {
                                    Text(
                                        text = stringResource(R.string.challenge_import_guide_header),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colorResource(R.color.questify_text_primary),
                                        modifier = Modifier.padding(dimensionResource(R.dimen.spacing_xs))
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.challenge_import_guide_rules),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorResource(R.color.questify_text_secondary)
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onUnduhTemplate,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(dimensionResource(R.dimen.button_height)),
                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                            border = BorderStroke(
                                dimensionResource(R.dimen.stroke_thin),
                                colorResource(R.color.questify_glass_border)
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = null,
                                tint = colorResource(R.color.questify_text_primary),
                                modifier = Modifier.size(dimensionResource(R.dimen.icon_xs))
                            )
                            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                            Text(
                                text = stringResource(R.string.challenge_import_download_template),
                                color = colorResource(R.color.questify_text_primary)
                            )
                        }
                    }

                    HorizontalDivider(
                        thickness = dimensionResource(R.dimen.stroke_thin),
                        color = colorResource(R.color.questify_glass_border)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimensionResource(R.dimen.spacing_md)),
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .weight(1f)
                                .height(dimensionResource(R.dimen.button_height)),
                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                            border = BorderStroke(
                                dimensionResource(R.dimen.stroke_thin),
                                colorResource(R.color.questify_glass_border)
                            )
                        ) {
                            Text(
                                text = stringResource(R.string.common_cancel),
                                color = colorResource(R.color.questify_text_primary)
                            )
                        }

                        Button(
                            onClick = onPilihFile,
                            modifier = Modifier
                                .weight(1f)
                                .height(dimensionResource(R.dimen.button_height)),
                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorResource(R.color.questify_primary),
                                contentColor = colorResource(R.color.questify_text_primary)
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.UploadFile,
                                contentDescription = null,
                                modifier = Modifier.size(dimensionResource(R.dimen.icon_xs))
                            )
                            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                            Text(
                                text = stringResource(R.string.challenge_import_pick_file),
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DialogLoadingImportChallenge() {
    AlertDialog(
        onDismissRequest = {},
        containerColor = colorResource(R.color.questify_dialog_surface),
        text = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(dimensionResource(R.dimen.progress_inline_size)),
                    strokeWidth = dimensionResource(R.dimen.progress_stroke_width),
                    color = colorResource(R.color.questify_primary)
                )
                Text(
                    text = stringResource(R.string.challenge_import_loading),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorResource(R.color.questify_text_primary)
                )
            }
        },
        confirmButton = {}
    )
}

@Composable
private fun DialogHasilImportCsvChallenge(
    hasil: HasilImportChallengeCsv,
    pesanServer: String?,
    onDismiss: () -> Unit,
    onEditChallenge: (DataChallenge) -> Unit
) {
    val (judulRes, ikon, warnaAksen) = when {
        hasil.totalBaris == 0 -> Triple(
            R.string.challenge_import_result_empty,
            Icons.Rounded.Info,
            colorResource(R.color.questify_info_text)
        )
        hasil.berhasil > 0 && hasil.gagal == 0 -> Triple(
            R.string.challenge_import_result_success,
            Icons.Rounded.CheckCircle,
            colorResource(R.color.questify_success_text)
        )
        hasil.berhasil > 0 && hasil.gagal > 0 -> Triple(
            R.string.challenge_import_result_partial,
            Icons.Rounded.Warning,
            colorResource(R.color.questify_warning_text)
        )
        else -> Triple(
            R.string.challenge_import_result_failed,
            Icons.Rounded.ErrorOutline,
            colorResource(R.color.questify_error_text)
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colorResource(R.color.questify_dialog_surface),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
            ) {
                Icon(
                    imageVector = ikon,
                    contentDescription = null,
                    tint = warnaAksen,
                    modifier = Modifier.size(dimensionResource(R.dimen.icon_sm))
                )
                Text(
                    text = stringResource(judulRes),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colorResource(R.color.questify_text_primary)
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))) {
                if (!pesanServer.isNullOrBlank()) {
                    Text(
                        text = pesanServer,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorResource(R.color.questify_text_secondary)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))
                ) {
                    StatImportChallengeBox(
                        label = stringResource(R.string.challenge_import_stat_total),
                        value = hasil.totalBaris,
                        bgColor = colorResource(R.color.questify_info_bg),
                        borderColor = colorResource(R.color.questify_info_border),
                        textColor = colorResource(R.color.questify_info_text),
                        modifier = Modifier.weight(1f)
                    )
                    StatImportChallengeBox(
                        label = stringResource(R.string.challenge_import_stat_success),
                        value = hasil.berhasil,
                        bgColor = colorResource(R.color.questify_success_bg),
                        borderColor = colorResource(R.color.questify_success_border),
                        textColor = colorResource(R.color.questify_success_text),
                        modifier = Modifier.weight(1f)
                    )
                    StatImportChallengeBox(
                        label = stringResource(R.string.challenge_import_stat_failed),
                        value = hasil.gagal,
                        bgColor = colorResource(R.color.questify_error_bg),
                        borderColor = colorResource(R.color.questify_error_border),
                        textColor = colorResource(R.color.questify_error_text),
                        modifier = Modifier.weight(1f)
                    )
                }

                hasil.challenge?.let { challenge ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                        color = colorResource(R.color.questify_success_bg),
                        border = BorderStroke(
                            dimensionResource(R.dimen.stroke_thin),
                            colorResource(R.color.questify_success_border)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(dimensionResource(R.dimen.spacing_sm)),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xxs))
                        ) {
                            Text(
                                text = stringResource(R.string.challenge_import_created_badge),
                                style = MaterialTheme.typography.labelSmall,
                                color = colorResource(R.color.questify_success_text),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = challenge.judulChallenge,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colorResource(R.color.questify_text_primary),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = stringResource(
                                    R.string.kelola_challenge_jumlah_soal,
                                    challenge.jumlahSoal
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = colorResource(R.color.questify_text_secondary)
                            )
                        }
                    }
                }

                if (hasil.errors.isNotEmpty()) {
                    Text(
                        text = stringResource(
                            R.string.challenge_import_error_list_title,
                            hasil.errors.size
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colorResource(R.color.questify_text_primary)
                    )

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = dimensionResource(R.dimen.import_error_list_max_height)),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))
                    ) {
                        itemsIndexed(
                            items = hasil.errors,
                            key = { idx, err -> "import_err_${idx}_${err.baris}" }
                        ) { _, err ->
                            ItemErrorImportSoal(error = err)
                        }
                    }
                }
            }
        },
        dismissButton = if (hasil.challenge != null) {
            {
                TextButton(onClick = onDismiss) {
                    Text(
                        text = stringResource(R.string.common_close),
                        color = colorResource(R.color.questify_text_secondary)
                    )
                }
            }
        } else {
            null
        },
        confirmButton = {
            val createdChallenge = hasil.challenge
            if (createdChallenge != null) {
                Button(
                    onClick = { onEditChallenge(createdChallenge) },
                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorResource(R.color.questify_primary),
                        contentColor = colorResource(R.color.questify_text_primary)
                    )
                ) {
                    Text(text = stringResource(R.string.challenge_import_edit_created))
                }
            } else {
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorResource(R.color.questify_primary),
                        contentColor = colorResource(R.color.questify_text_primary)
                    )
                ) {
                    Text(text = stringResource(R.string.common_close))
                }
            }
        }
    )
}

@Composable
private fun StatImportChallengeBox(
    label: String,
    value: Int,
    bgColor: Color,
    borderColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_sm)),
        color = bgColor,
        border = BorderStroke(dimensionResource(R.dimen.stroke_thin), borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = dimensionResource(R.dimen.spacing_xs)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colorResource(R.color.questify_text_secondary)
            )
        }
    }
}

@Composable
private fun ItemErrorImportSoal(error: DetailErrorImportSoal) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_sm)),
        color = colorResource(R.color.questify_error_bg),
        border = BorderStroke(
            dimensionResource(R.dimen.stroke_thin),
            colorResource(R.color.questify_error_border)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.spacing_sm)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xxs))
        ) {
            val headerLabel = if (!error.nomorSoal.isNullOrBlank()) {
                stringResource(
                    R.string.challenge_import_error_row_with_num,
                    error.baris,
                    error.nomorSoal
                )
            } else {
                stringResource(R.string.challenge_import_error_row_only, error.baris)
            }
            Text(
                text = headerLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = colorResource(R.color.questify_error_text)
            )
            if (!error.pertanyaan.isNullOrBlank()) {
                Text(
                    text = error.pertanyaan,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorResource(R.color.questify_text_secondary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = error.pesan,
                style = MaterialTheme.typography.bodySmall,
                color = colorResource(R.color.questify_text_primary)
            )
        }
    }
}

private const val MAX_CHALLENGE_CSV_SIZE_BYTES = 5L * 1024L * 1024L

private const val TEMPLATE_CHALLENGE_CSV_CONTENT =
    "nomor_soal,pertanyaan,opsi_a,opsi_b,opsi_c,opsi_d,kunci_jawaban\n" +
            "1,Perintah SQL yang digunakan untuk mengambil data dari tabel adalah?,INSERT,SELECT,UPDATE,DELETE,B\n" +
            "2,Kunci yang berfungsi mengidentifikasi setiap baris secara unik dalam satu tabel disebut?,Foreign Key,Candidate Index,Primary Key,Alternate Column,C\n" +
            "3,Normalisasi basis data pada tahap pertama (1NF) bertujuan untuk?,Menghilangkan nilai multivalued agar setiap kolom bernilai atomik,Menghapus seluruh foreign key pada tabel,Menggabungkan semua tabel menjadi satu tabel besar,Membuat indeks otomatis pada kolom teks,A\n" +
            "4,Jenis JOIN yang menampilkan seluruh baris dari tabel kiri meskipun tidak ada pasangan di tabel kanan adalah?,INNER JOIN,RIGHT JOIN,CROSS JOIN,LEFT JOIN,D\n" +
            "5,Dalam konsep ACID, huruf 'A' (Atomicity) memiliki arti?,Data selalu terurut naik secara otomatis,Seluruh operasi transaksi berhasil bersama atau dibatalkan seluruhnya,Akses basis data hanya boleh oleh satu pengguna,Atribut tabel tidak boleh bertipe NULL,B\n"

private fun ambilNamaFileChallengeDariUri(context: Context, uri: Uri): String {
    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (nameIndex >= 0 && cursor.moveToFirst()) {
            val name = cursor.getString(nameIndex)
            if (!name.isNullOrBlank()) return name
        }
    }
    return uri.lastPathSegment?.substringAfterLast('/') ?: "import_challenge.csv"
}

private fun bacaChallengeCsvSebagaiMultipart(
    context: Context,
    uri: Uri
): Result<MultipartBody.Part> = runCatching {
    val namaFile = ambilNamaFileChallengeDariUri(context, uri)
    require(namaFile.lowercase().endsWith(".csv")) {
        "File yang dipilih harus berekstensi .csv."
    }

    val output = ByteArrayOutputStream()
    var totalBytes = 0L
    val buffer = ByteArray(8192)

    context.contentResolver.openInputStream(uri)?.use { input ->
        while (true) {
            val read = input.read(buffer)
            if (read == -1) break
            totalBytes += read
            require(totalBytes <= MAX_CHALLENGE_CSV_SIZE_BYTES) {
                "Ukuran file CSV maksimal 5 MB."
            }
            output.write(buffer, 0, read)
        }
    } ?: error("Tidak dapat membaca file yang dipilih.")

    val bytes = output.toByteArray()
    require(bytes.isNotEmpty()) { "File CSV kosong." }

    val requestBody = bytes.toRequestBody("text/csv".toMediaTypeOrNull())
    MultipartBody.Part.createFormData("file", namaFile, requestBody)
}

@Composable
private fun challengeInputColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = colorResource(R.color.questify_text_primary),
    unfocusedTextColor = colorResource(R.color.questify_text_primary),
    disabledTextColor = colorResource(R.color.questify_text_muted),
    focusedContainerColor = colorResource(R.color.questify_input_bg),
    unfocusedContainerColor = colorResource(R.color.questify_input_bg),
    focusedBorderColor = colorResource(R.color.questify_primary),
    unfocusedBorderColor = colorResource(R.color.questify_glass_border),
    errorBorderColor = colorResource(R.color.questify_error_border),
    focusedLabelColor = colorResource(R.color.questify_text_primary),
    unfocusedLabelColor = colorResource(R.color.questify_text_secondary),
    focusedPlaceholderColor = colorResource(R.color.questify_text_muted),
    unfocusedPlaceholderColor = colorResource(R.color.questify_text_muted),
    focusedLeadingIconColor = colorResource(R.color.questify_text_primary),
    unfocusedLeadingIconColor = colorResource(R.color.questify_text_secondary),
    focusedTrailingIconColor = colorResource(R.color.questify_text_primary),
    unfocusedTrailingIconColor = colorResource(R.color.questify_text_secondary),
    cursorColor = colorResource(R.color.questify_text_primary)
)