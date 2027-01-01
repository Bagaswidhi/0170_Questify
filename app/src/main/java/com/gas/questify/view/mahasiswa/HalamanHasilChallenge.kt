package com.gas.questify.view.mahasiswa

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WorkspacePremium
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.gas.questify.modeldata.DataProgressMahasiswa
import com.gas.questify.modeldata.ItemProgresChallenge
import com.gas.questify.modeldata.RingkasanMahasiswa
import com.gas.questify.modeldata.bolehMengulangChallenge
import com.gas.questify.view.QuestifyGradientBackground
import com.gas.questify.viewmodel.PenyediaViewModel
import com.gas.questify.viewmodel.mahasiswa.HasilChallengeUiState
import com.gas.questify.viewmodel.mahasiswa.HasilChallengeViewModel
import com.gas.questify.viewmodel.mahasiswa.StatusHasilChallenge
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@Composable
fun HalamanHasilChallenge(
    onNavigateBack: () -> Unit,
    onChallengeClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HasilChallengeViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current
    var sudahPernahResume by remember { mutableStateOf(false) }

    // Segarkan progres saat kembali dari pengerjaan ulang challenge
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (sudahPernahResume) {
                    viewModel.muatProgres(isRefresh = true)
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

    val hasFilter = uiState.searchQuery.isNotBlank() || uiState.selectedModulId != null

    QuestifyGradientBackground(modifier = modifier) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                HasilChallengeTopBar(
                    isRefreshing = uiState.isRefreshing,
                    onNavigateBack = onNavigateBack,
                    onRefresh = { viewModel.muatProgres(isRefresh = true) }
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
                        bottom = dimensionResource(R.dimen.spacing_xl)
                    ),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
                ) {
                    item(key = "filter_hasil_mhs") {
                        FilterHasilMhsCard(
                            uiState = uiState,
                            hasFilter = hasFilter,
                            onSearchChange = viewModel::onSearchQueryChange,
                            onModulChange = viewModel::onModulFilterChange,
                            onResetFilter = viewModel::resetFilter
                        )
                    }

                    when (val status = uiState.status) {
                        is StatusHasilChallenge.Loading -> {
                            item(key = "loading_hasil_mhs") {
                                LoadingHasilMhsCard()
                            }
                        }

                        is StatusHasilChallenge.Error -> {
                            item(key = "error_hasil_mhs") {
                                ErrorHasilMhsCard(
                                    pesan = status.pesan,
                                    onRetry = { viewModel.muatProgres() }
                                )
                            }
                        }

                        is StatusHasilChallenge.Success -> {
                            val data: DataProgressMahasiswa = status.data

                            item(key = "progres_hasil_mhs") {
                                ProgresHasilMhsCard(
                                    ringkasan = data.ringkasan,
                                    hasFilter = hasFilter
                                )
                            }

                            item(key = "kpi_hasil_mhs") {
                                KpiHasilMhsSection(ringkasan = data.ringkasan)
                            }

                            item(key = "distribusi_hasil_mhs") {
                                DistribusiPredikatHasilCard(
                                    distribusi = data.ringkasan.distribusiPredikat,
                                    onPredikatClick = viewModel::pilihPredikat
                                )
                            }

                            item(key = "header_riwayat_hasil") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = dimensionResource(R.dimen.spacing_xs)),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.hasil_mhs_section_riwayat),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colorResource(R.color.questify_text_primary)
                                    )
                                    HasilBadgePill(
                                        text = stringResource(
                                            R.string.hasil_mhs_riwayat_count,
                                            data.riwayat.size
                                        ),
                                        bgColor = colorResource(R.color.questify_chip_bg),
                                        borderColor = colorResource(R.color.questify_glass_border),
                                        textColor = colorResource(R.color.questify_text_secondary)
                                    )
                                }
                            }

                            if (data.riwayat.isEmpty()) {
                                item(key = "empty_riwayat_hasil") {
                                    EmptyHasilMhsCard(
                                        hasFilter = hasFilter,
                                        onResetFilter = viewModel::resetFilter
                                    )
                                }
                            } else {
                                items(
                                    items = data.riwayat,
                                    key = { "hasil_${it.idHasil}" }
                                ) { item ->
                                    RiwayatHasilMhsCard(
                                        item = item,
                                        onClick = { viewModel.pilihHasil(item) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        val dataSukses = (uiState.status as? StatusHasilChallenge.Success)?.data
        val predikatAktif = uiState.predikatTerpilih
        if (predikatAktif != null && dataSukses != null) {
            DialogDaftarPredikatChallenge(
                predikat = predikatAktif,
                semuaRiwayat = dataSukses.riwayat,
                onDismiss = viewModel::tutupDialogPredikat,
                onChallengeSelect = viewModel::bukaDetailDariPredikat
            )
        }

        uiState.hasilTerpilih?.let { itemTerpilih ->
            DialogDetailHasilChallenge(
                item = itemTerpilih,
                onDismiss = viewModel::tutupDetailHasil,
                onKerjakanUlang = {
                    if (bolehMengulangChallenge(itemTerpilih.predikat)) {
                        val targetId = itemTerpilih.idChallenge
                        viewModel.tutupDetailHasil()
                        onChallengeClick(targetId)
                    }
                }
            )
        }
    }
}

@Composable
private fun HasilChallengeTopBar(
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
                text = stringResource(R.string.hasil_mhs_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colorResource(R.color.questify_text_primary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(R.string.hasil_mhs_subtitle),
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
private fun FilterHasilMhsCard(
    uiState: HasilChallengeUiState,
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
                        text = stringResource(R.string.hasil_mhs_search_placeholder),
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
                colors = hasilInputColors()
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
private fun ProgresHasilMhsCard(
    ringkasan: RingkasanMahasiswa,
    hasFilter: Boolean
) {
    val tersedia = ringkasan.totalChallengeTersedia
    val dikerjakan = ringkasan.totalChallengeDikerjakan
    val fraction = if (tersedia > 0) (dikerjakan.toFloat() / tersedia.toFloat()).coerceIn(0f, 1f) else 0f
    val persen = (fraction * 100f).toInt()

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
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.hasil_mhs_section_progres),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colorResource(R.color.questify_text_primary)
                )
                HasilBadgePill(
                    text = stringResource(R.string.hasil_mhs_progres_count, dikerjakan, tersedia),
                    bgColor = colorResource(R.color.questify_info_bg),
                    borderColor = colorResource(R.color.questify_info_border),
                    textColor = colorResource(R.color.questify_info_text)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.bar_height_sm))
                    .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_pill)))
                    .background(colorResource(R.color.questify_bar_track))
            ) {
                if (fraction > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fraction)
                            .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_pill)))
                            .background(colorResource(R.color.questify_primary))
                    )
                }
            }

            Text(
                text = stringResource(R.string.hasil_mhs_progres_desc, dikerjakan, tersedia, persen),
                style = MaterialTheme.typography.bodySmall,
                color = colorResource(R.color.questify_text_secondary)
            )

            if (hasFilter) {
                Row(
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
                        text = stringResource(R.string.hasil_mhs_filter_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = colorResource(R.color.questify_text_muted)
                    )
                }
            }
        }
    }
}

@Composable
private fun KpiHasilMhsSection(ringkasan: RingkasanMahasiswa) {
    Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
        ) {
            HasilKpiCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.AssignmentTurnedIn,
                label = stringResource(R.string.hasil_mhs_metric_dikerjakan),
                value = ringkasan.totalChallengeDikerjakan.toString(),
                accentColor = colorResource(R.color.questify_info_text)
            )
            HasilKpiCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.EmojiEvents,
                label = stringResource(R.string.hasil_mhs_metric_tertinggi),
                value = formatDecimalHasil(ringkasan.skorTertinggi),
                accentColor = colorResource(R.color.questify_success_text)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
        ) {
            HasilKpiCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.TrendingUp,
                label = stringResource(R.string.hasil_mhs_metric_rata_skor),
                value = formatDecimalHasil(ringkasan.rataRataSkorAkhir),
                accentColor = colorResource(R.color.questify_warning_text)
            )
            HasilKpiCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.WorkspacePremium,
                label = stringResource(R.string.hasil_mhs_metric_rata_bobot),
                value = formatDecimalHasil(ringkasan.rataRataBobot),
                accentColor = colorResource(R.color.questify_badge_first_attempt_text)
            )
        }
    }
}

@Composable
private fun HasilKpiCard(
    icon: ImageVector,
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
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
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(dimensionResource(R.dimen.icon_sm))
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = colorResource(R.color.questify_text_primary),
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = colorResource(R.color.questify_text_secondary),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DistribusiPredikatHasilCard(
    distribusi: Map<String, Int>,
    onPredikatClick: (String) -> Unit
) {
    val maxCount = (HasilChallengeViewModel.URUTAN_PREDIKAT.maxOfOrNull { distribusi[it] ?: 0 } ?: 0)
        .coerceAtLeast(1)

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
            Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xxs))) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BarChart,
                        contentDescription = null,
                        tint = colorResource(R.color.questify_text_primary),
                        modifier = Modifier.size(dimensionResource(R.dimen.icon_sm))
                    )
                    Text(
                        text = stringResource(R.string.analitik_dosen_section_distribusi),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colorResource(R.color.questify_text_primary)
                    )
                }
                Text(
                    text = stringResource(R.string.hasil_mhs_distribusi_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = colorResource(R.color.questify_text_muted)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xxs))) {
                HasilChallengeViewModel.URUTAN_PREDIKAT.forEach { predikat ->
                    val count = distribusi[predikat] ?: 0
                    val canClick = count > 0
                    val fraction = (count.toFloat() / maxCount.toFloat()).coerceIn(0f, 1f)
                    val barColor = hasilPredikatText(predikat)

                    Surface(
                        onClick = { onPredikatClick(predikat) },
                        enabled = canClick,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                        color = Color.Transparent
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = dimensionResource(R.dimen.spacing_xs),
                                    vertical = dimensionResource(R.dimen.spacing_xs)
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(
                                dimensionResource(R.dimen.spacing_sm)
                            )
                        ) {
                            Column(
                                modifier = Modifier.width(dimensionResource(R.dimen.grade_label_width)),
                                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xxs))
                            ) {
                                Text(
                                    text = predikat,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = barColor,
                                    maxLines = 1
                                )
                                HasilChallengeViewModel.RENTANG_PREDIKAT[predikat]?.let { rentang ->
                                    Text(
                                        text = rentang,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colorResource(R.color.questify_text_muted),
                                        maxLines = 1
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(dimensionResource(R.dimen.bar_height_sm))
                                    .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_pill)))
                                    .background(colorResource(R.color.questify_bar_track))
                            ) {
                                if (fraction > 0f) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .fillMaxWidth(fraction)
                                            .clip(
                                                RoundedCornerShape(
                                                    dimensionResource(R.dimen.corner_pill)
                                                )
                                            )
                                            .background(barColor)
                                    )
                                }
                            }
                            Text(
                                text = stringResource(R.string.analitik_dosen_distribusi_count, count),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colorResource(
                                    if (canClick) R.color.questify_text_primary
                                    else R.color.questify_text_muted
                                ),
                                textAlign = TextAlign.End,
                                modifier = Modifier.width(dimensionResource(R.dimen.grade_count_width))
                            )
                            if (canClick) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = stringResource(R.string.cd_open_menu),
                                    tint = barColor,
                                    modifier = Modifier.size(dimensionResource(R.dimen.icon_xs))
                                )
                            } else {
                                Spacer(modifier = Modifier.size(dimensionResource(R.dimen.icon_xs)))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DialogDaftarPredikatChallenge(
    predikat: String,
    semuaRiwayat: List<ItemProgresChallenge>,
    onDismiss: () -> Unit,
    onChallengeSelect: (ItemProgresChallenge) -> Unit
) {
    val daftarChallenge = remember(semuaRiwayat, predikat) {
        semuaRiwayat.filter {
            it.predikat.orEmpty().trim().uppercase() == predikat
        }
    }
    val labelPredikat = daftarChallenge.firstOrNull()?.labelPredikat
        ?: HasilChallengeViewModel.LABEL_PREDIKAT[predikat]
        ?: stringResource(R.string.common_empty_dash)
    val rentangPredikat = HasilChallengeViewModel.RENTANG_PREDIKAT[predikat]
        ?: stringResource(R.string.common_empty_dash)
    val accentColor = hasilPredikatText(predikat)


    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colorResource(R.color.questify_dialog_surface),
        titleContentColor = colorResource(R.color.questify_text_primary),
        textContentColor = colorResource(R.color.questify_text_secondary),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xxs))) {
                Text(
                    text = stringResource(
                        R.string.hasil_mhs_distribusi_dialog_title,
                        predikat,
                        labelPredikat
                    ),
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
                Text(
                    text = stringResource(
                        R.string.hasil_mhs_distribusi_dialog_subtitle,
                        rentangPredikat,
                        daftarChallenge.size
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = colorResource(R.color.questify_text_secondary)
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
            ) {
                if (daftarChallenge.isEmpty()) {
                    Text(
                        text = stringResource(R.string.hasil_mhs_distribusi_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorResource(R.color.questify_text_secondary)
                    )
                } else {
                    Text(
                        text = stringResource(R.string.hasil_mhs_distribusi_tap_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = colorResource(R.color.questify_text_muted)
                    )

                    daftarChallenge.forEach { item ->
                        Surface(
                            onClick = { onChallengeSelect(item) },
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
                                    .padding(dimensionResource(R.dimen.spacing_sm)),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(
                                    dimensionResource(R.dimen.spacing_sm)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(
                                        dimensionResource(R.dimen.spacing_xxs)
                                    )
                                ) {
                                    Text(
                                        text = item.judulChallenge,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colorResource(R.color.questify_text_primary),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = item.judulModul,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorResource(R.color.questify_text_secondary),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.hasil_mhs_distribusi_item_meta,
                                            formatDecimalHasil(item.skorAkhir),
                                            item.jumlahPercobaan
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = accentColor
                                    )
                                    if (item.isFirstAttemptA) {
                                        HasilBadgePill(
                                            text = stringResource(
                                                R.string.analitik_dosen_badge_first_attempt_a
                                            ),
                                            bgColor = colorResource(
                                                R.color.questify_badge_first_attempt_bg
                                            ),
                                            borderColor = colorResource(
                                                R.color.questify_badge_first_attempt_border
                                            ),
                                            textColor = colorResource(
                                                R.color.questify_badge_first_attempt_text
                                            )
                                        )
                                    }
                                }

                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = stringResource(R.string.cd_open_menu),
                                    tint = colorResource(R.color.questify_text_secondary),
                                    modifier = Modifier.size(dimensionResource(R.dimen.icon_sm))
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.common_close),
                    color = colorResource(R.color.questify_text_primary)
                )
            }
        }
    )
}

@Composable
private fun RiwayatHasilMhsCard(
    item: ItemProgresChallenge,
    onClick: () -> Unit
) {
    val predikat = item.predikat.orEmpty().uppercase()
    val labelPredikat = item.labelPredikat
        ?: HasilChallengeViewModel.LABEL_PREDIKAT[predikat]
        ?: stringResource(R.string.common_empty_dash)
    val rentangPredikat = HasilChallengeViewModel.RENTANG_PREDIKAT[predikat]
    val predikatDisplay = if (predikat.isNotBlank()) {
        stringResource(R.string.analitik_dosen_predikat_format, predikat, labelPredikat)
    } else {
        stringResource(R.string.common_empty_dash)
    }


    Surface(
        onClick = onClick,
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
                        text = item.judulChallenge,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colorResource(R.color.questify_text_primary),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.judulModul,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorResource(R.color.questify_text_secondary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(
                            R.string.kelola_challenge_dosen_prefix,
                            item.namaDosen
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = colorResource(R.color.questify_text_muted),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))

                HasilBadgePill(
                    text = predikatDisplay,
                    subtext = if (predikat.isNotBlank()) rentangPredikat else null,
                    bgColor = hasilPredikatBg(predikat),
                    borderColor = hasilPredikatBorder(predikat),
                    textColor = hasilPredikatText(predikat)
                )
            }

            if (item.isFirstAttemptA) {
                HasilBadgePill(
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
                HasilMiniStat(
                    label = stringResource(R.string.analitik_dosen_skor_mentah_label),
                    value = formatDecimalHasil(item.skorMentah)
                )
                HasilMiniStat(
                    label = stringResource(R.string.analitik_dosen_skor_akhir_label),
                    value = formatDecimalHasil(item.skorAkhir)
                )
                HasilMiniStat(
                    label = stringResource(R.string.analitik_dosen_percobaan_label),
                    value = stringResource(
                        R.string.analitik_dosen_percobaan_value,
                        item.jumlahPercobaan
                    )
                )
                HasilMiniStat(
                    label = stringResource(R.string.analitik_dosen_bobot_label),
                    value = formatDecimalHasil(item.bobotNilai)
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
                        formatTimestampHasil(item.submittedAt)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = colorResource(R.color.questify_text_muted)
                )
            }
        }
    }
}

@Composable
private fun DialogDetailHasilChallenge(
    item: ItemProgresChallenge,
    onDismiss: () -> Unit,
    onKerjakanUlang: () -> Unit
) {
    val predikat = item.predikat.orEmpty().uppercase()
    val labelPredikat = item.labelPredikat
        ?: HasilChallengeViewModel.LABEL_PREDIKAT[predikat]
        ?: stringResource(R.string.common_empty_dash)
    val accentColor = hasilPredikatText(predikat)
    val rentangPredikat = HasilChallengeViewModel.RENTANG_PREDIKAT[predikat]
    val bisaMengulang = bolehMengulangChallenge(item.predikat)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colorResource(R.color.questify_dialog_surface),
        titleContentColor = colorResource(R.color.questify_text_primary),
        textContentColor = colorResource(R.color.questify_text_secondary),
        title = {
            Text(
                text = stringResource(R.string.hasil_mhs_detail_title),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
            ) {
                Text(
                    text = item.judulChallenge,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colorResource(R.color.questify_text_primary)
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                    color = hasilPredikatBg(predikat),
                    border = BorderStroke(
                        dimensionResource(R.dimen.stroke_thin),
                        hasilPredikatBorder(predikat)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimensionResource(R.dimen.spacing_md)),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.hasil_mhs_detail_score_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = colorResource(R.color.questify_text_secondary)
                            )
                            Text(
                                text = formatDecimalHasil(item.skorAkhir),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = accentColor
                            )
                        }
                        if (predikat.isNotBlank()) {
                            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
                            HasilBadgePill(
                                text = stringResource(
                                    R.string.analitik_dosen_predikat_format,
                                    predikat,
                                    labelPredikat
                                ),
                                subtext = rentangPredikat,
                                bgColor = colorResource(R.color.questify_dialog_surface),
                                borderColor = hasilPredikatBorder(predikat),
                                textColor = accentColor
                            )
                        }
                    }
                }

                if (item.isFirstAttemptA) {
                    HasilBadgePill(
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

                DetailInfoRow(
                    label = stringResource(R.string.hasil_mhs_detail_modul_label),
                    value = item.judulModul
                )
                DetailInfoRow(
                    label = stringResource(R.string.hasil_mhs_detail_dosen_label),
                    value = item.namaDosen
                )
                DetailInfoRow(
                    label = stringResource(R.string.analitik_dosen_skor_mentah_label),
                    value = formatDecimalHasil(item.skorMentah)
                )
                DetailInfoRow(
                    label = stringResource(R.string.analitik_dosen_percobaan_label),
                    value = stringResource(
                        R.string.analitik_dosen_percobaan_value,
                        item.jumlahPercobaan
                    )
                )
                DetailInfoRow(
                    label = stringResource(R.string.analitik_dosen_bobot_label),
                    value = formatDecimalHasil(item.bobotNilai)
                )
                DetailInfoRow(
                    label = stringResource(R.string.hasil_mhs_detail_waktu_label),
                    value = formatTimestampHasil(item.submittedAt)
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                    color = colorResource(
                        if (bisaMengulang) R.color.questify_warning_bg
                        else R.color.questify_info_bg
                    ),
                    border = BorderStroke(
                        dimensionResource(R.dimen.stroke_thin),
                        colorResource(
                            if (bisaMengulang) R.color.questify_warning_border
                            else R.color.questify_info_border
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
                                if (bisaMengulang) R.color.questify_warning_text
                                else R.color.questify_info_text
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
                                if (bisaMengulang) R.color.questify_warning_text
                                else R.color.questify_info_text
                            )
                        )
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.common_close),
                    color = colorResource(R.color.questify_text_secondary)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onKerjakanUlang,
                enabled = bisaMengulang,
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorResource(R.color.questify_primary),
                    contentColor = colorResource(R.color.questify_text_primary),
                    disabledContainerColor = colorResource(R.color.questify_primary_disabled),
                    disabledContentColor = colorResource(R.color.questify_text_secondary)
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Replay,
                    contentDescription = null,
                    modifier = Modifier.size(dimensionResource(R.dimen.icon_xs))
                )
                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                Text(
                    text = stringResource(R.string.mhs_challenge_btn_retry),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    )
}

@Composable
private fun DetailInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = colorResource(R.color.questify_text_muted),
            modifier = Modifier.weight(0.45f)
        )
        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = colorResource(R.color.questify_text_primary),
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.55f)
        )
    }
}

@Composable
private fun HasilMiniStat(label: String, value: String) {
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
private fun HasilBadgePill(
    text: String,
    bgColor: Color,
    borderColor: Color,
    textColor: Color,
    subtext: String? = null
) {
    val hasSubtext = !subtext.isNullOrBlank()
    Surface(
        shape = RoundedCornerShape(
            dimensionResource(
                if (hasSubtext) R.dimen.corner_md else R.dimen.corner_pill
            )
        ),
        color = bgColor,
        border = BorderStroke(dimensionResource(R.dimen.stroke_thin), borderColor)
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = dimensionResource(R.dimen.badge_pad_h),
                vertical = dimensionResource(R.dimen.badge_pad_v)
            ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (hasSubtext) {
                Text(
                    text = subtext.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = textColor.copy(alpha = 0.85f),
                    maxLines = 1
                )
            }
        }
    }
}
@Composable
private fun LoadingHasilMhsCard() {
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
private fun ErrorHasilMhsCard(pesan: String, onRetry: () -> Unit) {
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
private fun EmptyHasilMhsCard(hasFilter: Boolean, onResetFilter: () -> Unit) {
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
                imageVector = Icons.Rounded.Inbox,
                contentDescription = null,
                tint = colorResource(R.color.questify_text_muted),
                modifier = Modifier.size(dimensionResource(R.dimen.icon_lg))
            )
            Text(
                text = stringResource(R.string.hasil_mhs_riwayat_empty_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colorResource(R.color.questify_text_primary)
            )
            Text(
                text = stringResource(R.string.hasil_mhs_riwayat_empty_desc),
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
            }
        }
    }
}

@Composable
private fun hasilPredikatText(predikat: String): Color = when (predikat.uppercase()) {
    "A", "AB" -> colorResource(R.color.questify_success_text)
    "B", "BC" -> colorResource(R.color.questify_info_text)
    "C", "D" -> colorResource(R.color.questify_warning_text)
    "E" -> colorResource(R.color.questify_error_text)
    else -> colorResource(R.color.questify_text_secondary)
}

@Composable
private fun hasilPredikatBg(predikat: String): Color = when (predikat.uppercase()) {
    "A", "AB" -> colorResource(R.color.questify_success_bg)
    "B", "BC" -> colorResource(R.color.questify_info_bg)
    "C", "D" -> colorResource(R.color.questify_warning_bg)
    "E" -> colorResource(R.color.questify_error_bg)
    else -> colorResource(R.color.questify_chip_bg)
}

@Composable
private fun hasilPredikatBorder(predikat: String): Color = when (predikat.uppercase()) {
    "A", "AB" -> colorResource(R.color.questify_success_border)
    "B", "BC" -> colorResource(R.color.questify_info_border)
    "C", "D" -> colorResource(R.color.questify_warning_border)
    "E" -> colorResource(R.color.questify_error_border)
    else -> colorResource(R.color.questify_glass_border)
}

@Composable
private fun formatDecimalHasil(value: Double): String =
    String.format(Locale.US, stringResource(R.string.common_decimal_format), value)

@Composable
private fun formatTimestampHasil(raw: String?): String {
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
private fun hasilInputColors() = OutlinedTextFieldDefaults.colors(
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