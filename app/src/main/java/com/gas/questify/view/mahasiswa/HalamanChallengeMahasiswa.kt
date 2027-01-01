package com.gas.questify.view.mahasiswa

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gas.questify.R
import com.gas.questify.modeldata.DataChallenge
import com.gas.questify.modeldata.HasilSubmitChallenge
import com.gas.questify.modeldata.SoalChallenge
import com.gas.questify.view.QuestifyGradientBackground
import com.gas.questify.viewmodel.PenyediaViewModel
import com.gas.questify.viewmodel.mahasiswa.ChallengeMahasiswaUiState
import com.gas.questify.viewmodel.mahasiswa.ChallengeMahasiswaViewModel
import com.gas.questify.viewmodel.mahasiswa.StatusDaftarChallenge
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

private val LABEL_PREDIKAT_MAP = mapOf(
    "A" to "Excellent",
    "AB" to "Very good",
    "B" to "Good",
    "BC" to "Fair",
    "C" to "Satisfactory",
    "D" to "Passing",
    "E" to "Poor"
)

@Composable
fun HalamanChallengeMahasiswa(
    onNavigateBack: () -> Unit,
    onNavigateToHasilChallenge: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ChallengeMahasiswaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var tampilkanDialogKeluar by remember { mutableStateOf(false) }
    var lastChallengeId by rememberSaveable { mutableStateOf<Int?>(null) }

    val lifecycleOwner = LocalLifecycleOwner.current
    var sudahPernahResume by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner, uiState.isModePengerjaan) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (sudahPernahResume && !uiState.isModePengerjaan) {
                    viewModel.muatDaftarChallenge(isRefresh = true)
                } else {
                    sudahPernahResume = true
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(uiState.pesanFeedback) {
        val pesan = uiState.pesanFeedback ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(pesan)
        viewModel.bersihkanFeedback()
    }

    LaunchedEffect(uiState.isSubmitBerhasil) {
        if (uiState.isSubmitBerhasil) {
            viewModel.resetStatusSubmit()
        }
    }

    val kembaliKeDaftar = {
        viewModel.bersihkanHasilSubmit()
        viewModel.tutupModePengerjaan()
    }

    val tanganiTombolKembali = {
        when {
            !uiState.isModePengerjaan -> onNavigateBack()
            uiState.isSubmitting -> Unit
            uiState.hasilSubmitTerakhir != null -> kembaliKeDaftar()
            uiState.jumlahTerjawab > 0 -> tampilkanDialogKeluar = true
            else -> kembaliKeDaftar()
        }
    }

    BackHandler(enabled = uiState.isModePengerjaan) {
        tanganiTombolKembali()
    }

    val sedangMengerjakanSoal = uiState.isModePengerjaan &&
            uiState.hasilSubmitTerakhir == null &&
            !uiState.isLoadingSoal &&
            uiState.errorSoal == null &&
            uiState.challengeAktif != null &&
            uiState.challengeAktif!!.soal.isNotEmpty()

    QuestifyGradientBackground(modifier = modifier) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (sedangMengerjakanSoal) {
                    val soalList = uiState.challengeAktif!!.soal
                    val safeIndex = uiState.indeksSoalAktif.coerceIn(0, soalList.lastIndex)
                    QuizBottomNavBar(
                        indeksAktif = safeIndex,
                        totalSoal = soalList.size,
                        jumlahTerjawab = uiState.jumlahTerjawab,
                        semuaTerjawab = uiState.semuaSoalTerjawab,
                        isSubmitting = uiState.isSubmitting,
                        onPrevClick = viewModel::keSoalSebelumnya,
                        onNextClick = viewModel::keSoalBerikutnya,
                        onSubmitClick = viewModel::konfirmasiSubmit
                    )
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (!uiState.isModePengerjaan) {
                    DaftarChallengeMhsContent(
                        uiState = uiState,
                        onNavigateBack = onNavigateBack,
                        onNavigateToHasil = onNavigateToHasilChallenge,
                        onRefresh = { viewModel.muatDaftarChallenge(isRefresh = true) },
                        onSearchChange = viewModel::onSearchQueryChange,
                        onModulChange = viewModel::onModulFilterChange,
                        onResetFilter = viewModel::resetFilter,
                        onStartChallenge = { idChallenge ->
                            lastChallengeId = idChallenge
                            viewModel.mulaiChallenge(idChallenge)
                        },
                        onRetryLoad = { viewModel.muatDaftarChallenge() }
                    )
                } else {
                    ModePengerjaanContent(
                        uiState = uiState,
                        onBackClick = tanganiTombolKembali,
                        onSelectOpsi = viewModel::pilihJawaban,
                        onSelectIndeks = viewModel::keIndeksSoal,
                        onRetrySoal = {
                            val targetId = uiState.challengeAktif?.idChallenge ?: lastChallengeId
                            if (targetId != null && targetId > 0) {
                                viewModel.mulaiChallenge(targetId)
                            } else {
                                kembaliKeDaftar()
                            }
                        },
                        onLihatHasil = {
                            kembaliKeDaftar()
                            onNavigateToHasilChallenge()
                        },
                        onKerjakanUlang = {
                            val hasilTerakhir = uiState.hasilSubmitTerakhir
                            if (hasilTerakhir == null || hasilTerakhir.bolehDikerjakanUlang) {
                                val targetId = uiState.challengeAktif?.idChallenge ?: lastChallengeId
                                if (targetId != null && targetId > 0) {
                                    viewModel.mulaiChallenge(targetId)
                                } else {
                                    kembaliKeDaftar()
                                }
                            }
                        },
                        onKembaliDaftar = kembaliKeDaftar
                    )
                }
            }
        }

        if (tampilkanDialogKeluar) {
            AlertDialog(
                onDismissRequest = { tampilkanDialogKeluar = false },
                containerColor = colorResource(R.color.questify_dialog_surface),
                titleContentColor = colorResource(R.color.questify_text_primary),
                textContentColor = colorResource(R.color.questify_text_secondary),
                title = {
                    Text(
                        text = stringResource(R.string.mhs_quiz_exit_title),
                        fontWeight = FontWeight.Bold
                    )
                },
                text = { Text(text = stringResource(R.string.mhs_quiz_exit_message)) },
                dismissButton = {
                    TextButton(onClick = { tampilkanDialogKeluar = false }) {
                        Text(
                            text = stringResource(R.string.mhs_quiz_exit_stay),
                            color = colorResource(R.color.questify_text_secondary)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            tampilkanDialogKeluar = false
                            kembaliKeDaftar()
                        },
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorResource(R.color.questify_error_border),
                            contentColor = colorResource(R.color.questify_text_primary)
                        )
                    ) {
                        Text(text = stringResource(R.string.mhs_quiz_exit_confirm))
                    }
                }
            )
        }

        if (uiState.tampilkanDialogSubmit) {
            AlertDialog(
                onDismissRequest = viewModel::batalSubmit,
                containerColor = colorResource(R.color.questify_dialog_surface),
                titleContentColor = colorResource(R.color.questify_text_primary),
                textContentColor = colorResource(R.color.questify_text_secondary),
                title = {
                    Text(
                        text = stringResource(R.string.mhs_quiz_submit_title),
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = stringResource(
                            R.string.mhs_quiz_submit_message,
                            uiState.totalSoalAktif
                        )
                    )
                },
                dismissButton = {
                    TextButton(
                        onClick = viewModel::batalSubmit,
                        enabled = !uiState.isSubmitting
                    ) {
                        Text(
                            text = stringResource(R.string.mhs_quiz_submit_review),
                            color = colorResource(R.color.questify_text_secondary)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = viewModel::eksekusiSubmit,
                        enabled = !uiState.isSubmitting,
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorResource(R.color.questify_primary),
                            contentColor = colorResource(R.color.questify_text_primary)
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.mhs_quiz_submit_confirm),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun DaftarChallengeMhsContent(
    uiState: ChallengeMahasiswaUiState,
    onNavigateBack: () -> Unit,
    onNavigateToHasil: () -> Unit,
    onRefresh: () -> Unit,
    onSearchChange: (String) -> Unit,
    onModulChange: (Int?) -> Unit,
    onResetFilter: () -> Unit,
    onStartChallenge: (Int) -> Unit,
    onRetryLoad: () -> Unit
) {
    val hasFilter = uiState.searchQuery.isNotBlank() || uiState.selectedModulId != null

    Column(modifier = Modifier.fillMaxSize()) {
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
                    text = stringResource(R.string.mhs_challenge_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colorResource(R.color.questify_text_primary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.mhs_challenge_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = colorResource(R.color.questify_text_secondary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                onClick = onNavigateToHasil,
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_pill)),
                color = colorResource(R.color.questify_chip_bg),
                border = BorderStroke(
                    dimensionResource(R.dimen.stroke_thin),
                    colorResource(R.color.questify_glass_border)
                )
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = dimensionResource(R.dimen.spacing_sm),
                        vertical = dimensionResource(R.dimen.badge_pad_v)
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xxs))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BarChart,
                        contentDescription = null,
                        tint = colorResource(R.color.questify_info_text),
                        modifier = Modifier.size(dimensionResource(R.dimen.icon_xs))
                    )
                    Text(
                        text = stringResource(R.string.mhs_challenge_btn_history),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colorResource(R.color.questify_text_primary)
                    )
                }
            }
            IconButton(onClick = onRefresh, enabled = !uiState.isRefreshing) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = stringResource(R.string.common_refresh),
                    tint = colorResource(R.color.questify_text_primary)
                )
            }
        }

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
                bottom = dimensionResource(R.dimen.spacing_xl)
            ),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
        ) {
            item(key = "filter_challenge_mhs") {
                FilterChallengeMhsCard(
                    uiState = uiState,
                    hasFilter = hasFilter,
                    onSearchChange = onSearchChange,
                    onModulChange = onModulChange,
                    onResetFilter = onResetFilter
                )
            }

            when (val status = uiState.status) {
                is StatusDaftarChallenge.Loading -> {
                    item(key = "loading_daftar_ch") {
                        MhsLoadingCard()
                    }
                }

                is StatusDaftarChallenge.Error -> {
                    item(key = "error_daftar_ch") {
                        MhsErrorCard(
                            pesan = status.pesan,
                            primaryLabel = stringResource(R.string.common_retry),
                            onPrimaryClick = onRetryLoad
                        )
                    }
                }

                is StatusDaftarChallenge.Empty -> {
                    item(key = "empty_daftar_ch") {
                        MhsEmptyCard(
                            title = stringResource(R.string.mhs_challenge_empty_title),
                            description = stringResource(R.string.mhs_challenge_empty_desc),
                            actionLabel = if (hasFilter) {
                                stringResource(R.string.common_reset_filter)
                            } else {
                                null
                            },
                            onAction = onResetFilter
                        )
                    }
                }

                is StatusDaftarChallenge.Success -> {
                    items(
                        items = status.challenges,
                        key = { "mhs_challenge_${it.idChallenge}" }
                    ) { challenge ->
                        ChallengeMhsItemCard(
                            challenge = challenge,
                            onClick = { onStartChallenge(challenge.idChallenge) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterChallengeMhsCard(
    uiState: ChallengeMahasiswaUiState,
    hasFilter: Boolean,
    onSearchChange: (String) -> Unit,
    onModulChange: (Int?) -> Unit,
    onResetFilter: () -> Unit
) {
    var modulExpanded by remember { mutableStateOf(false) }
    val selectedModulLabel = uiState.selectedModulId?.let { id ->
        uiState.modulsTersedia.firstOrNull { it.idModul == id }?.judulModul
            ?: stringResource(R.string.common_modul_fallback, id)
    } ?: stringResource(R.string.analitik_dosen_semua_modul)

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
                        text = stringResource(R.string.mhs_challenge_search_placeholder),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = { Icon(imageVector = Icons.Rounded.Search, contentDescription = null) },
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
                colors = mhsInputColors()
            )

            Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    onClick = { modulExpanded = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                    color = colorResource(R.color.questify_input_bg),
                    border = BorderStroke(
                        dimensionResource(R.dimen.stroke_thin),
                        colorResource(R.color.questify_glass_border)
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
                            text = selectedModulLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorResource(R.color.questify_text_primary),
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
                    expanded = modulExpanded,
                    onDismissRequest = { modulExpanded = false },
                    modifier = Modifier
                        .background(colorResource(R.color.questify_dialog_surface))
                        .fillMaxWidth(0.85f)
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.analitik_dosen_semua_modul),
                                color = colorResource(R.color.questify_text_primary)
                            )
                        },
                        onClick = {
                            modulExpanded = false
                            onModulChange(null)
                        }
                    )
                    uiState.modulsTersedia.forEach { modul ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = modul.judulModul,
                                    color = colorResource(R.color.questify_text_primary),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            onClick = {
                                modulExpanded = false
                                onModulChange(modul.idModul)
                            }
                        )
                    }
                }
            }

            if (hasFilter) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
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
private fun ChallengeMhsItemCard(
    challenge: DataChallenge,
    onClick: () -> Unit
) {
    val hasil = challenge.hasilSaya
    val sudahDikerjakan = hasil != null
    val bisaMengulang = hasil?.bolehDikerjakanUlang ?: false
    val bisaDikerjakan = !sudahDikerjakan || bisaMengulang
    val predikat = hasil?.predikat.orEmpty().uppercase()
    val labelPredikat = hasil?.labelPredikat
        ?: LABEL_PREDIKAT_MAP[predikat]
        ?: stringResource(R.string.common_empty_dash)

    Surface(
        onClick = onClick,
        enabled = bisaDikerjakan,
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

                MhsBadgePill(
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

                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))

                if (hasil != null && predikat.isNotBlank()) {
                    MhsBadgePill(
                        text = stringResource(
                            R.string.analitik_dosen_predikat_format,
                            predikat,
                            labelPredikat
                        ),
                        bgColor = predikatBg(predikat),
                        borderColor = predikatBorder(predikat),
                        textColor = predikatText(predikat)
                    )
                } else {
                    MhsBadgePill(
                        text = stringResource(R.string.mhs_challenge_badge_pending),
                        bgColor = colorResource(R.color.questify_warning_bg),
                        borderColor = colorResource(R.color.questify_warning_border),
                        textColor = colorResource(R.color.questify_warning_text)
                    )
                }
            }

            if (hasil != null) {
                if (hasil.isFirstAttemptA) {
                    MhsBadgePill(
                        text = stringResource(R.string.analitik_dosen_badge_first_attempt_a),
                        bgColor = colorResource(R.color.questify_badge_first_attempt_bg),
                        borderColor = colorResource(R.color.questify_badge_first_attempt_border),
                        textColor = colorResource(R.color.questify_badge_first_attempt_text)
                    )
                }

                HorizontalDivider(
                    thickness = dimensionResource(R.dimen.stroke_thin),
                    color = colorResource(R.color.questify_glass_border)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MhsMiniStat(
                        label = stringResource(R.string.analitik_dosen_skor_akhir_label),
                        value = formatDecimalMhs(hasil.skorAkhir)
                    )
                    MhsMiniStat(
                        label = stringResource(R.string.analitik_dosen_percobaan_label),
                        value = stringResource(
                            R.string.analitik_dosen_percobaan_value,
                            hasil.jumlahPercobaan
                        )
                    )
                    MhsMiniStat(
                        label = stringResource(R.string.analitik_dosen_bobot_label),
                        value = formatDecimalMhs(hasil.bobotNilai)
                    )
                }

                if (bisaMengulang) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = stringResource(R.string.cd_info_icon),
                            tint = colorResource(R.color.questify_text_muted),
                            modifier = Modifier.size(dimensionResource(R.dimen.icon_xs))
                        )
                        Text(
                            text = stringResource(R.string.mhs_challenge_retry_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = colorResource(R.color.questify_text_muted)
                        )
                    }
                } else {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                        color = colorResource(R.color.questify_info_bg),
                        border = BorderStroke(
                            dimensionResource(R.dimen.stroke_thin),
                            colorResource(R.color.questify_info_border)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(dimensionResource(R.dimen.spacing_sm)),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = stringResource(R.string.cd_info_icon),
                                tint = colorResource(R.color.questify_info_text),
                                modifier = Modifier.size(dimensionResource(R.dimen.icon_xs))
                            )
                            Text(
                                text = stringResource(
                                    R.string.mhs_challenge_retry_locked_hint,
                                    predikat.ifBlank { stringResource(R.string.common_empty_dash) }
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = colorResource(R.color.questify_info_text)
                            )
                        }
                    }
                }
            }

            when {
                !sudahDikerjakan -> {
                    Button(
                        onClick = onClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dimensionResource(R.dimen.button_height)),
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorResource(R.color.questify_primary),
                            contentColor = colorResource(R.color.questify_text_primary)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(dimensionResource(R.dimen.icon_sm))
                        )
                        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                        Text(
                            text = stringResource(R.string.mhs_challenge_btn_start),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                bisaMengulang -> {
                    OutlinedButton(
                        onClick = onClick,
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
                            imageVector = Icons.Rounded.Replay,
                            contentDescription = null,
                            tint = colorResource(R.color.questify_text_primary),
                            modifier = Modifier.size(dimensionResource(R.dimen.icon_sm))
                        )
                        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                        Text(
                            text = stringResource(R.string.mhs_challenge_btn_retry),
                            color = colorResource(R.color.questify_text_primary),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                else -> {
                    OutlinedButton(
                        onClick = {},
                        enabled = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dimensionResource(R.dimen.button_height)),
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            disabledContainerColor = Color.Transparent,
                            disabledContentColor = colorResource(R.color.questify_success_text)
                        ),
                        border = BorderStroke(
                            dimensionResource(R.dimen.stroke_thin),
                            colorResource(R.color.questify_success_border)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(dimensionResource(R.dimen.icon_sm))
                        )
                        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                        Text(
                            text = stringResource(R.string.mhs_challenge_btn_completed),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ModePengerjaanContent(
    uiState: ChallengeMahasiswaUiState,
    onBackClick: () -> Unit,
    onSelectOpsi: (Int, String) -> Unit,
    onSelectIndeks: (Int) -> Unit,
    onRetrySoal: () -> Unit,
    onLihatHasil: () -> Unit,
    onKerjakanUlang: () -> Unit,
    onKembaliDaftar: () -> Unit
) {
    val hasilSubmit = uiState.hasilSubmitTerakhir
    val challenge = uiState.challengeAktif

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = dimensionResource(R.dimen.spacing_sm),
                    vertical = dimensionResource(R.dimen.spacing_sm)
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick, enabled = !uiState.isSubmitting) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.common_back),
                    tint = colorResource(R.color.questify_text_primary)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = hasilSubmit?.judulChallenge
                        ?: challenge?.judulChallenge
                        ?: stringResource(R.string.mhs_quiz_title_fallback),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colorResource(R.color.questify_text_primary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val subjudul = when {
                    hasilSubmit != null -> stringResource(R.string.mhs_quiz_result_title)
                    uiState.totalSoalAktif > 0 -> stringResource(
                        R.string.mhs_quiz_progress_format,
                        uiState.jumlahTerjawab,
                        uiState.totalSoalAktif
                    )
                    else -> challenge?.judulModul.orEmpty()
                }
                if (subjudul.isNotBlank()) {
                    Text(
                        text = subjudul,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorResource(R.color.questify_text_secondary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        when {
            hasilSubmit != null -> {
                HasilSubmitInlineView(
                    hasil = hasilSubmit,
                    onLihatHasil = onLihatHasil,
                    onKerjakanUlang = onKerjakanUlang,
                    onKembaliDaftar = onKembaliDaftar
                )
            }

            uiState.isLoadingSoal -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(dimensionResource(R.dimen.spacing_md)),
                    contentAlignment = Alignment.Center
                ) {
                    MhsLoadingCard()
                }
            }

            uiState.errorSoal != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(dimensionResource(R.dimen.spacing_md)),
                    contentAlignment = Alignment.Center
                ) {
                    MhsErrorCard(
                        pesan = uiState.errorSoal,
                        primaryLabel = stringResource(R.string.common_retry),
                        onPrimaryClick = onRetrySoal,
                        secondaryLabel = stringResource(R.string.mhs_quiz_result_btn_back),
                        onSecondaryClick = onKembaliDaftar
                    )
                }
            }

            challenge != null && challenge.soal.isNotEmpty() -> {
                val safeIndex = uiState.indeksSoalAktif.coerceIn(0, challenge.soal.lastIndex)
                val soalAktif = challenge.soal[safeIndex]
                val progress = (uiState.jumlahTerjawab.toFloat() / challenge.soal.size.toFloat())
                    .coerceIn(0f, 1f)
                val navListState = rememberLazyListState()

                LaunchedEffect(safeIndex) {
                    navListState.animateScrollToItem(safeIndex)
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimensionResource(R.dimen.bar_height_xs)),
                    color = colorResource(R.color.questify_primary),
                    trackColor = colorResource(R.color.questify_bar_track)
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(dimensionResource(R.dimen.spacing_md)),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
                ) {
                    challenge.hasilSaya?.let { prev ->
                        val pred = prev.predikat.orEmpty().uppercase()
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
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = colorResource(R.color.questify_warning_text),
                                    modifier = Modifier.size(dimensionResource(R.dimen.icon_sm))
                                )
                                Text(
                                    text = stringResource(
                                        R.string.mhs_quiz_prev_attempt_banner,
                                        prev.jumlahPercobaan,
                                        formatDecimalMhs(prev.skorAkhir),
                                        pred.ifBlank { stringResource(R.string.common_empty_dash) }
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colorResource(R.color.questify_warning_text)
                                )
                            }
                        }
                    }

                    LazyRow(
                        state = navListState,
                        horizontalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.spacing_xs)
                        )
                    ) {
                        itemsIndexed(
                            items = challenge.soal,
                            key = { _, item -> "nav_soal_${item.idSoal}" }
                        ) { index, item ->
                            val isActive = index == safeIndex
                            val isAnswered = item.idSoal in uiState.jawabanDipilih
                            val bg = when {
                                isActive -> colorResource(R.color.questify_primary)
                                isAnswered -> colorResource(R.color.questify_success_bg)
                                else -> colorResource(R.color.questify_chip_bg)
                            }
                            val border = when {
                                isActive -> colorResource(R.color.questify_primary)
                                isAnswered -> colorResource(R.color.questify_success_border)
                                else -> colorResource(R.color.questify_glass_border)
                            }
                            val textColor = when {
                                isActive -> colorResource(R.color.questify_text_primary)
                                isAnswered -> colorResource(R.color.questify_success_text)
                                else -> colorResource(R.color.questify_text_secondary)
                            }

                            Surface(
                                onClick = { onSelectIndeks(index) },
                                enabled = !uiState.isSubmitting,
                                modifier = Modifier.size(dimensionResource(R.dimen.quiz_nav_chip_size)),
                                shape = CircleShape,
                                color = bg,
                                border = BorderStroke(dimensionResource(R.dimen.stroke_thin), border)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = (index + 1).toString(),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
                                        color = textColor
                                    )
                                }
                            }
                        }
                    }

                    SoalAktifCard(
                        soal = soalAktif,
                        selectedOpsi = uiState.jawabanDipilih[soalAktif.idSoal],
                        enabled = !uiState.isSubmitting,
                        onSelectOpsi = { opsi -> onSelectOpsi(soalAktif.idSoal, opsi) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SoalAktifCard(
    soal: SoalChallenge,
    selectedOpsi: String?,
    enabled: Boolean,
    onSelectOpsi: (String) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_lg)),
        color = colorResource(R.color.questify_glass_surface),
        border = BorderStroke(
            dimensionResource(R.dimen.stroke_thin),
            colorResource(
                if (selectedOpsi != null) R.color.questify_primary
                else R.color.questify_glass_border
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.spacing_md)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MhsBadgePill(
                    text = stringResource(R.string.challenge_preview_nomor_soal, soal.nomorSoal),
                    bgColor = colorResource(R.color.questify_chip_selected_bg),
                    borderColor = colorResource(R.color.questify_primary),
                    textColor = colorResource(R.color.questify_text_primary)
                )

                if (selectedOpsi != null) {
                    MhsBadgePill(
                        text = stringResource(R.string.mhs_quiz_answered_badge),
                        bgColor = colorResource(R.color.questify_success_bg),
                        borderColor = colorResource(R.color.questify_success_border),
                        textColor = colorResource(R.color.questify_success_text)
                    )
                } else {
                    MhsBadgePill(
                        text = stringResource(R.string.mhs_quiz_unanswered_badge),
                        bgColor = colorResource(R.color.questify_warning_bg),
                        borderColor = colorResource(R.color.questify_warning_border),
                        textColor = colorResource(R.color.questify_warning_text)
                    )
                }
            }

            Text(
                text = soal.pertanyaan,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = colorResource(R.color.questify_text_primary)
            )

            Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))) {
                soal.daftarOpsi.forEach { (huruf, teksOpsi) ->
                    val isSelected = selectedOpsi.equals(huruf, ignoreCase = true)
                    Surface(
                        onClick = { onSelectOpsi(huruf) },
                        enabled = enabled,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                        color = colorResource(
                            if (isSelected) R.color.questify_chip_selected_bg
                            else R.color.questify_input_bg
                        ),
                        border = BorderStroke(
                            dimensionResource(R.dimen.stroke_thin),
                            colorResource(
                                if (isSelected) R.color.questify_primary
                                else R.color.questify_glass_border
                            )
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
                            Surface(
                                modifier = Modifier.size(dimensionResource(R.dimen.option_letter_size)),
                                shape = CircleShape,
                                color = colorResource(
                                    if (isSelected) R.color.questify_primary
                                    else R.color.questify_chip_bg
                                ),
                                border = BorderStroke(
                                    dimensionResource(R.dimen.stroke_thin),
                                    colorResource(
                                        if (isSelected) R.color.questify_primary
                                        else R.color.questify_glass_border
                                    )
                                )
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = huruf,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = colorResource(R.color.questify_text_primary)
                                    )
                                }
                            }

                            Text(
                                text = teksOpsi,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colorResource(R.color.questify_text_primary),
                                modifier = Modifier.weight(1f)
                            )

                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = stringResource(R.string.cd_option_selected),
                                    tint = colorResource(R.color.questify_info_text),
                                    modifier = Modifier.size(dimensionResource(R.dimen.icon_sm))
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
private fun QuizBottomNavBar(
    indeksAktif: Int,
    totalSoal: Int,
    jumlahTerjawab: Int,
    semuaTerjawab: Boolean,
    isSubmitting: Boolean,
    onPrevClick: () -> Unit,
    onNextClick: () -> Unit,
    onSubmitClick: () -> Unit
) {
    val isLast = indeksAktif >= totalSoal - 1

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = colorResource(R.color.questify_dialog_surface)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(
                thickness = dimensionResource(R.dimen.stroke_thin),
                color = colorResource(R.color.questify_glass_border)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.spacing_md)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.mhs_quiz_soal_counter, indeksAktif + 1, totalSoal),
                        style = MaterialTheme.typography.labelMedium,
                        color = colorResource(R.color.questify_text_secondary)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.spacing_sm)
                        )
                    ) {
                        Text(
                            text = stringResource(
                                R.string.mhs_quiz_progress_format,
                                jumlahTerjawab,
                                totalSoal
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = colorResource(
                                if (semuaTerjawab) R.color.questify_success_text
                                else R.color.questify_text_secondary
                            )
                        )
                        if (semuaTerjawab && !isLast) {
                            TextButton(
                                onClick = onSubmitClick,
                                enabled = !isSubmitting,
                                contentPadding = PaddingValues(
                                    horizontal = dimensionResource(R.dimen.spacing_xs)
                                )
                            ) {
                                Text(
                                    text = stringResource(R.string.mhs_quiz_btn_submit_short),
                                    fontWeight = FontWeight.Bold,
                                    color = colorResource(R.color.questify_info_text)
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                ) {
                    OutlinedButton(
                        onClick = onPrevClick,
                        enabled = indeksAktif > 0 && !isSubmitting,
                        modifier = Modifier
                            .weight(1f)
                            .height(dimensionResource(R.dimen.button_height)),
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                        border = BorderStroke(
                            dimensionResource(R.dimen.stroke_thin),
                            colorResource(R.color.questify_glass_border)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null,
                            tint = colorResource(
                                if (indeksAktif > 0 && !isSubmitting) R.color.questify_text_primary
                                else R.color.questify_text_muted
                            ),
                            modifier = Modifier.size(dimensionResource(R.dimen.icon_xs))
                        )
                        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                        Text(
                            text = stringResource(R.string.mhs_quiz_btn_prev),
                            color = colorResource(
                                if (indeksAktif > 0 && !isSubmitting) R.color.questify_text_primary
                                else R.color.questify_text_muted
                            ),
                            maxLines = 1
                        )
                    }

                    Button(
                        onClick = if (isLast) onSubmitClick else onNextClick,
                        enabled = !isSubmitting,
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
                        if (isLast && isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(dimensionResource(R.dimen.progress_inline_size)),
                                strokeWidth = dimensionResource(R.dimen.progress_stroke_width),
                                color = colorResource(R.color.questify_text_primary)
                            )
                            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                            Text(text = stringResource(R.string.mhs_quiz_submitting), maxLines = 1)
                        } else if (isLast) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = null,
                                modifier = Modifier.size(dimensionResource(R.dimen.icon_xs))
                            )
                            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                            Text(
                                text = stringResource(R.string.mhs_quiz_btn_submit),
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.mhs_quiz_btn_next),
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(dimensionResource(R.dimen.icon_xs))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HasilSubmitInlineView(
    hasil: HasilSubmitChallenge,
    onLihatHasil: () -> Unit,
    onKerjakanUlang: () -> Unit,
    onKembaliDaftar: () -> Unit
) {
    val predikat = hasil.predikat.orEmpty().uppercase()
    val labelPredikat = hasil.labelPredikat
        ?: LABEL_PREDIKAT_MAP[predikat]
        ?: stringResource(R.string.common_empty_dash)
    val accentColor = predikatText(predikat)
    val bisaMengulang = hasil.bolehDikerjakanUlang

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.spacing_md)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_lg)),
            color = colorResource(R.color.questify_glass_surface),
            border = BorderStroke(dimensionResource(R.dimen.stroke_thin), predikatBorder(predikat))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.spacing_lg)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(dimensionResource(R.dimen.icon_lg))
                )

                Text(
                    text = hasil.judulChallenge,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colorResource(R.color.questify_text_primary),
                    textAlign = TextAlign.Center
                )

                Surface(
                    modifier = Modifier.size(dimensionResource(R.dimen.result_score_circle_size)),
                    shape = CircleShape,
                    color = predikatBg(predikat),
                    border = BorderStroke(dimensionResource(R.dimen.stroke_thin), predikatBorder(predikat))
                ) {
                    Column(
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = formatDecimalMhs(hasil.skorAkhir),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                        Text(
                            text = stringResource(R.string.mhs_quiz_result_score_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = colorResource(R.color.questify_text_secondary)
                        )
                    }
                }

                if (predikat.isNotBlank()) {
                    MhsBadgePill(
                        text = stringResource(
                            R.string.analitik_dosen_predikat_format,
                            predikat,
                            labelPredikat
                        ),
                        bgColor = predikatBg(predikat),
                        borderColor = predikatBorder(predikat),
                        textColor = accentColor
                    )
                }

                if (hasil.isFirstAttemptA) {
                    MhsBadgePill(
                        text = stringResource(R.string.analitik_dosen_badge_first_attempt_a),
                        bgColor = colorResource(R.color.questify_badge_first_attempt_bg),
                        borderColor = colorResource(R.color.questify_badge_first_attempt_border),
                        textColor = colorResource(R.color.questify_badge_first_attempt_text)
                    )
                }

                HorizontalDivider(
                    thickness = dimensionResource(R.dimen.stroke_thin),
                    color = colorResource(R.color.questify_glass_border)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MhsMiniStat(
                        label = stringResource(R.string.mhs_quiz_result_benar_label),
                        value = stringResource(
                            R.string.mhs_quiz_result_benar_value,
                            hasil.jumlahBenar,
                            hasil.totalSoal
                        )
                    )
                    MhsMiniStat(
                        label = stringResource(R.string.analitik_dosen_skor_mentah_label),
                        value = formatDecimalMhs(hasil.skorMentah)
                    )
                    MhsMiniStat(
                        label = stringResource(R.string.analitik_dosen_percobaan_label),
                        value = stringResource(
                            R.string.analitik_dosen_percobaan_value,
                            hasil.jumlahPercobaan
                        )
                    )
                    MhsMiniStat(
                        label = stringResource(R.string.analitik_dosen_bobot_label),
                        value = formatDecimalMhs(hasil.bobotNilai)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = colorResource(R.color.questify_text_muted),
                        modifier = Modifier.size(dimensionResource(R.dimen.icon_xs))
                    )
                    Text(
                        text = stringResource(
                            R.string.analitik_dosen_submitted_at,
                            formatTimestampMhs(hasil.submittedAt)
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = colorResource(R.color.questify_text_muted)
                    )
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
            color = colorResource(
                if (bisaMengulang) R.color.questify_warning_bg else R.color.questify_info_bg
            ),
            border = BorderStroke(
                dimensionResource(R.dimen.stroke_thin),
                colorResource(
                    if (bisaMengulang) R.color.questify_warning_border else R.color.questify_info_border
                )
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.spacing_sm)),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = stringResource(R.string.cd_info_icon),
                    tint = colorResource(
                        if (bisaMengulang) R.color.questify_warning_text else R.color.questify_info_text
                    ),
                    modifier = Modifier.size(dimensionResource(R.dimen.icon_xs))
                )
                Text(
                    text = if (bisaMengulang) {
                        stringResource(R.string.mhs_challenge_retry_hint)
                    } else {
                        stringResource(
                            R.string.mhs_challenge_retry_locked_hint,
                            predikat.ifBlank { stringResource(R.string.common_empty_dash) }
                        )
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colorResource(
                        if (bisaMengulang) R.color.questify_warning_text else R.color.questify_info_text
                    )
                )
            }
        }

        Button(
            onClick = onLihatHasil,
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.button_height)),
            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
            colors = ButtonDefaults.buttonColors(
                containerColor = colorResource(R.color.questify_primary),
                contentColor = colorResource(R.color.questify_text_primary)
            )
        ) {
            Icon(
                imageVector = Icons.Rounded.BarChart,
                contentDescription = null,
                modifier = Modifier.size(dimensionResource(R.dimen.icon_sm))
            )
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
            Text(
                text = stringResource(R.string.mhs_quiz_result_btn_analytics),
                fontWeight = FontWeight.SemiBold
            )
        }

        if (bisaMengulang) {
            OutlinedButton(
                onClick = onKerjakanUlang,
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
                    imageVector = Icons.Rounded.Replay,
                    contentDescription = null,
                    tint = colorResource(R.color.questify_text_primary),
                    modifier = Modifier.size(dimensionResource(R.dimen.icon_sm))
                )
                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                Text(
                    text = stringResource(R.string.mhs_quiz_result_btn_retry),
                    color = colorResource(R.color.questify_text_primary),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        TextButton(
            onClick = onKembaliDaftar,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(R.string.mhs_quiz_result_btn_back),
                color = colorResource(R.color.questify_info_text)
            )
        }
    }
}

@Composable
private fun MhsMiniStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = colorResource(R.color.questify_text_primary)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colorResource(R.color.questify_text_muted)
        )
    }
}

@Composable
private fun MhsBadgePill(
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
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(
                horizontal = dimensionResource(R.dimen.badge_pad_h),
                vertical = dimensionResource(R.dimen.badge_pad_v)
            )
        )
    }
}

@Composable
private fun MhsLoadingCard() {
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
private fun MhsErrorCard(
    pesan: String,
    primaryLabel: String,
    onPrimaryClick: () -> Unit,
    secondaryLabel: String? = null,
    onSecondaryClick: (() -> Unit)? = null
) {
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
                onClick = onPrimaryClick,
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorResource(R.color.questify_primary),
                    contentColor = colorResource(R.color.questify_text_primary)
                )
            ) {
                Text(text = primaryLabel)
            }
            if (secondaryLabel != null && onSecondaryClick != null) {
                TextButton(onClick = onSecondaryClick) {
                    Text(
                        text = secondaryLabel,
                        color = colorResource(R.color.questify_text_primary)
                    )
                }
            }
        }
    }
}

@Composable
private fun MhsEmptyCard(
    title: String,
    description: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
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
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colorResource(R.color.questify_text_primary)
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = colorResource(R.color.questify_text_secondary),
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                TextButton(onClick = onAction) {
                    Text(
                        text = actionLabel,
                        color = colorResource(R.color.questify_info_text)
                    )
                }
            }
        }
    }
}

@Composable
private fun predikatText(predikat: String): Color = when (predikat.uppercase()) {
    "A", "AB" -> colorResource(R.color.questify_success_text)
    "B", "BC" -> colorResource(R.color.questify_info_text)
    "C", "D" -> colorResource(R.color.questify_warning_text)
    "E" -> colorResource(R.color.questify_error_text)
    else -> colorResource(R.color.questify_text_secondary)
}

@Composable
private fun predikatBg(predikat: String): Color = when (predikat.uppercase()) {
    "A", "AB" -> colorResource(R.color.questify_success_bg)
    "B", "BC" -> colorResource(R.color.questify_info_bg)
    "C", "D" -> colorResource(R.color.questify_warning_bg)
    "E" -> colorResource(R.color.questify_error_bg)
    else -> colorResource(R.color.questify_chip_bg)
}

@Composable
private fun predikatBorder(predikat: String): Color = when (predikat.uppercase()) {
    "A", "AB" -> colorResource(R.color.questify_success_border)
    "B", "BC" -> colorResource(R.color.questify_info_border)
    "C", "D" -> colorResource(R.color.questify_warning_border)
    "E" -> colorResource(R.color.questify_error_border)
    else -> colorResource(R.color.questify_glass_border)
}

@Composable
private fun formatDecimalMhs(value: Double): String =
    String.format(Locale.US, stringResource(R.string.common_decimal_format), value)

@Composable
private fun formatTimestampMhs(raw: String?): String {
    if (raw.isNullOrBlank()) return stringResource(R.string.common_empty_dash)
    val clean = raw.trim()
    return runCatching {
        val basePart = if (clean.length >= 19) clean.substring(0, 19) else clean
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
            if (clean.endsWith("Z")) {
                timeZone = TimeZone.getTimeZone("UTC")
            }
        }
        val parsed = parser.parse(basePart) ?: return clean
        val formatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
        formatter.format(parsed)
    }.getOrElse {
        if (clean.length >= 16 && clean.contains('T')) {
            clean.substring(0, 10) + " " + clean.substring(11, 16)
        } else {
            clean
        }
    }
}

@Composable
private fun mhsInputColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = colorResource(R.color.questify_text_primary),
    unfocusedTextColor = colorResource(R.color.questify_text_primary),
    focusedContainerColor = colorResource(R.color.questify_input_bg),
    unfocusedContainerColor = colorResource(R.color.questify_input_bg),
    focusedBorderColor = colorResource(R.color.questify_primary),
    unfocusedBorderColor = colorResource(R.color.questify_glass_border),
    focusedPlaceholderColor = colorResource(R.color.questify_text_muted),
    unfocusedPlaceholderColor = colorResource(R.color.questify_text_muted),
    focusedLeadingIconColor = colorResource(R.color.questify_text_primary),
    unfocusedLeadingIconColor = colorResource(R.color.questify_text_secondary),
    focusedTrailingIconColor = colorResource(R.color.questify_text_primary),
    unfocusedTrailingIconColor = colorResource(R.color.questify_text_secondary),
    cursorColor = colorResource(R.color.questify_text_primary)
)
