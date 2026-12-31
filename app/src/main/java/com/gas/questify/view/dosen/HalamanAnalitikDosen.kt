package com.gas.questify.view.dosen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WorkspacePremium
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gas.questify.R
import com.gas.questify.modeldata.DataProgressKelas
import com.gas.questify.modeldata.ItemProgresChallenge
import com.gas.questify.modeldata.RingkasanKeseluruhanKelas
import com.gas.questify.modeldata.RingkasanPerChallenge
import com.gas.questify.view.QuestifyGradientBackground
import com.gas.questify.viewmodel.PenyediaViewModel
import com.gas.questify.viewmodel.dosen.AnalitikDosenUiState
import com.gas.questify.viewmodel.dosen.AnalitikDosenViewModel
import com.gas.questify.viewmodel.dosen.StatusAnalitikDosen
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@Composable
fun HalamanAnalitikDosen(
    nidnDosenAktif: String,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AnalitikDosenViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var isFilterExpanded by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(nidnDosenAktif) {
        viewModel.muatOpsiFilter(nidnDosenAktif)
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
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AnalitikTopBar(
                    totalFilterAktif = uiState.totalFilterAktif,
                    isRefreshing = uiState.isRefreshing,
                    onNavigateBack = onNavigateBack,
                    onRefresh = { viewModel.muatAnalitik(isRefresh = true) }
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
                    item(key = "filter_section") {
                        FilterAnalitikCard(
                            uiState = uiState,
                            isExpanded = isFilterExpanded,
                            onToggleExpand = { isFilterExpanded = !isFilterExpanded },
                            onSearchChange = viewModel::onSearchQueryChange,
                            onModulChange = viewModel::onModulFilterChange,
                            onChallengeChange = viewModel::onChallengeFilterChange,
                            onKelasChange = viewModel::onKelasFilterChange,
                            onPredikatChange = viewModel::onPredikatFilterChange,
                            onResetFilter = viewModel::resetFilter
                        )
                    }

                    when (val status = uiState.status) {
                        is StatusAnalitikDosen.Loading -> {
                            item(key = "loading_state") {
                                LoadingAnalitikCard()
                            }
                        }

                        is StatusAnalitikDosen.Error -> {
                            item(key = "error_state") {
                                ErrorAnalitikCard(
                                    pesan = status.pesan,
                                    onRetry = { viewModel.muatAnalitik() }
                                )
                            }
                        }

                        is StatusAnalitikDosen.Success -> {
                            val data: DataProgressKelas = status.data

                            item(key = "ringkasan_section") {
                                RingkasanKeseluruhanSection(ringkasan = data.ringkasanKeseluruhan)
                            }

                            item(key = "distribusi_section") {
                                DistribusiPredikatCard(
                                    distribusi = data.ringkasanKeseluruhan.distribusiPredikat,
                                    selectedPredikat = uiState.selectedPredikat,
                                    onSelectPredikat = { predikat ->
                                        val next = if (uiState.selectedPredikat == predikat) {
                                            null
                                        } else {
                                            predikat
                                        }
                                        viewModel.onPredikatFilterChange(next)
                                    }
                                )
                            }

                            item(key = "per_challenge_header") {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(
                                        dimensionResource(R.dimen.spacing_xs)
                                    )
                                ) {
                                    Text(
                                        text = stringResource(R.string.analitik_dosen_section_per_challenge),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colorResource(R.color.questify_text_primary)
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(
                                            dimensionResource(R.dimen.spacing_xs)
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Info,
                                            contentDescription = stringResource(R.string.cd_info_icon),
                                            tint = colorResource(R.color.questify_info_text),
                                            modifier = Modifier.size(dimensionResource(R.dimen.icon_xs))
                                        )
                                        Text(
                                            text = stringResource(R.string.analitik_dosen_per_challenge_note),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colorResource(R.color.questify_text_muted)
                                        )
                                    }
                                }
                            }

                            if (data.ringkasanPerChallenge.isEmpty()) {
                                item(key = "per_challenge_empty") {
                                    EmptyAnalitikCard(
                                        pesan = stringResource(R.string.analitik_dosen_per_challenge_empty)
                                    )
                                }
                            } else {
                                items(
                                    items = data.ringkasanPerChallenge,
                                    key = { "summary_${it.idChallenge}" }
                                ) { item ->
                                    RingkasanPerChallengeCard(
                                        item = item,
                                        isSelected = uiState.selectedChallengeId == item.idChallenge,
                                        onClick = {
                                            val next = if (uiState.selectedChallengeId == item.idChallenge) {
                                                null
                                            } else {
                                                item.idChallenge
                                            }
                                            viewModel.onChallengeFilterChange(next)
                                        }
                                    )
                                }
                            }

                            item(key = "detail_header") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = dimensionResource(R.dimen.spacing_xs)),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.analitik_dosen_section_detail),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colorResource(R.color.questify_text_primary)
                                    )
                                    BadgePill(
                                        text = stringResource(
                                            R.string.analitik_dosen_detail_count,
                                            data.detailProgres.size
                                        ),
                                        bgColor = colorResource(R.color.questify_chip_bg),
                                        borderColor = colorResource(R.color.questify_glass_border),
                                        textColor = colorResource(R.color.questify_text_secondary)
                                    )
                                }
                            }

                            if (data.detailProgres.isEmpty()) {
                                item(key = "detail_empty") {
                                    EmptyAnalitikCard(
                                        pesan = stringResource(R.string.analitik_dosen_detail_empty)
                                    )
                                }
                            } else {
                                items(
                                    items = data.detailProgres,
                                    key = { "progres_${it.idHasil}" }
                                ) { row ->
                                    ItemProgresCard(item = row)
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
private fun AnalitikTopBar(
    totalFilterAktif: Int,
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
            ) {
                Text(
                    text = stringResource(R.string.analitik_dosen_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colorResource(R.color.questify_text_primary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (totalFilterAktif > 0) {
                    BadgePill(
                        text = stringResource(R.string.analitik_dosen_filter_count, totalFilterAktif),
                        bgColor = colorResource(R.color.questify_chip_selected_bg),
                        borderColor = colorResource(R.color.questify_primary),
                        textColor = colorResource(R.color.questify_text_primary)
                    )
                }
            }
            Text(
                text = stringResource(R.string.analitik_dosen_subtitle),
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
private fun FilterAnalitikCard(
    uiState: AnalitikDosenUiState,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onSearchChange: (String) -> Unit,
    onModulChange: (Int?) -> Unit,
    onChallengeChange: (Int?) -> Unit,
    onKelasChange: (String?) -> Unit,
    onPredikatChange: (String?) -> Unit,
    onResetFilter: () -> Unit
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
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = {
                    Text(
                        text = stringResource(R.string.analitik_dosen_search_placeholder),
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
                colors = analitikInputColors()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    onClick = onToggleExpand,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                    color = colorResource(R.color.questify_chip_bg),
                    border = BorderStroke(
                        dimensionResource(R.dimen.stroke_thin),
                        colorResource(R.color.questify_glass_border)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = dimensionResource(R.dimen.spacing_sm),
                            vertical = dimensionResource(R.dimen.spacing_xs)
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = stringResource(R.string.cd_filter_toggle),
                            tint = colorResource(R.color.questify_text_primary),
                            modifier = Modifier.size(dimensionResource(R.dimen.icon_xs))
                        )
                        Text(
                            text = stringResource(R.string.analitik_dosen_filter_title),
                            style = MaterialTheme.typography.labelLarge,
                            color = colorResource(R.color.questify_text_primary)
                        )
                        Icon(
                            imageVector = if (isExpanded) {
                                Icons.Rounded.ExpandLess
                            } else {
                                Icons.Rounded.ExpandMore
                            },
                            contentDescription = null,
                            tint = colorResource(R.color.questify_text_secondary),
                            modifier = Modifier.size(dimensionResource(R.dimen.icon_xs))
                        )
                    }
                }

                if (uiState.totalFilterAktif > 0 || uiState.kelasError != null) {
                    TextButton(onClick = onResetFilter) {
                        Text(
                            text = stringResource(R.string.common_reset_filter),
                            color = colorResource(R.color.questify_info_text)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                ) {
                    HorizontalDivider(
                        thickness = dimensionResource(R.dimen.stroke_thin),
                        color = colorResource(R.color.questify_glass_border)
                    )

                    val selectedModulText = uiState.selectedModulId?.let { id ->
                        uiState.modulsTersedia.firstOrNull { it.idModul == id }?.judulModul
                            ?: stringResource(R.string.common_modul_fallback, id)
                    } ?: stringResource(R.string.analitik_dosen_semua_modul)

                    AnalitikDropdownField(
                        label = stringResource(R.string.analitik_dosen_filter_modul),
                        selectedText = selectedModulText,
                        options = listOf(null to stringResource(R.string.analitik_dosen_semua_modul)) +
                                uiState.modulsTersedia.map { it.idModul to it.judulModul },
                        onSelect = onModulChange
                    )

                    val selectedChallengeText = uiState.selectedChallengeId?.let { id ->
                        uiState.challengesTersedia.firstOrNull { it.idChallenge == id }?.judulChallenge
                            ?: stringResource(R.string.common_challenge_fallback, id)
                    } ?: stringResource(R.string.analitik_dosen_semua_challenge)

                    AnalitikDropdownField(
                        label = stringResource(R.string.analitik_dosen_filter_challenge),
                        selectedText = selectedChallengeText,
                        options = listOf(null to stringResource(R.string.analitik_dosen_semua_challenge)) +
                                uiState.challengesTersaring.map { it.idChallenge to it.judulChallenge },
                        onSelect = onChallengeChange
                    )

                    val selectedKelasText = uiState.selectedKelas?.let {
                        stringResource(R.string.analitik_dosen_kelas_item, it)
                    } ?: stringResource(R.string.analitik_dosen_semua_kelas)

                    AnalitikDropdownField(
                        label = stringResource(R.string.analitik_dosen_filter_kelas),
                        selectedText = selectedKelasText,
                        options = listOf(null to stringResource(R.string.analitik_dosen_semua_kelas)) +
                                AnalitikDosenViewModel.DAFTAR_KELAS.map {
                                    it to stringResource(R.string.analitik_dosen_kelas_item, it)
                                },
                        errorText = uiState.kelasError,
                        onSelect = onKelasChange
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))
                    ) {
                        Text(
                            text = stringResource(R.string.analitik_dosen_filter_predikat),
                            style = MaterialTheme.typography.labelMedium,
                            color = colorResource(R.color.questify_text_secondary)
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs)),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            item(key = "predikat_all") {
                                SelectablePillChip(
                                    label = stringResource(R.string.analitik_dosen_semua_predikat),
                                    selected = uiState.selectedPredikat == null,
                                    onClick = { onPredikatChange(null) }
                                )
                            }
                            items(
                                items = AnalitikDosenViewModel.URUTAN_PREDIKAT,
                                key = { "predikat_$it" }
                            ) { predikat ->
                                SelectablePillChip(
                                    label = predikat,
                                    sublabel = AnalitikDosenViewModel.RENTANG_PREDIKAT[predikat],
                                    selected = uiState.selectedPredikat == predikat,
                                    onClick = {
                                        onPredikatChange(
                                            if (uiState.selectedPredikat == predikat) null else predikat
                                        )
                                    }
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
private fun <T> AnalitikDropdownField(
    label: String,
    selectedText: String,
    options: List<Pair<T, String>>,
    onSelect: (T) -> Unit,
    errorText: String? = null
) {
    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xxs))) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colorResource(R.color.questify_text_secondary)
        )
        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                onClick = { expanded = true },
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
                        text = selectedText,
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
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier
                    .background(colorResource(R.color.questify_dialog_surface))
                    .fillMaxWidth(0.85f)
            ) {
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
private fun RingkasanKeseluruhanSection(ringkasan: RingkasanKeseluruhanKelas) {
    Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))) {
        Text(
            text = stringResource(R.string.analitik_dosen_section_ringkasan),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = colorResource(R.color.questify_text_primary)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
        ) {
            MetricKpiCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.AssignmentTurnedIn,
                label = stringResource(R.string.analitik_dosen_metric_pengumpulan),
                value = ringkasan.totalPengumpulan.toString(),
                accentColor = colorResource(R.color.questify_info_text)
            )
            MetricKpiCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.Group,
                label = stringResource(R.string.analitik_dosen_metric_mhs_unik),
                value = ringkasan.totalMahasiswaUnik.toString(),
                accentColor = colorResource(R.color.questify_success_text)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
        ) {
            MetricKpiCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.TrendingUp,
                label = stringResource(R.string.analitik_dosen_metric_rata_skor),
                value = formatDecimal(ringkasan.rataRataSkorAkhir),
                accentColor = colorResource(R.color.questify_warning_text)
            )
            MetricKpiCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.WorkspacePremium,
                label = stringResource(R.string.analitik_dosen_metric_rata_bobot),
                value = formatDecimal(ringkasan.rataRataBobot),
                accentColor = colorResource(R.color.questify_badge_first_attempt_text)
            )
        }
    }
}

@Composable
private fun MetricKpiCard(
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
private fun DistribusiPredikatCard(
    distribusi: Map<String, Int>,
    selectedPredikat: String?,
    onSelectPredikat: (String) -> Unit
) {
    val maxCount = (AnalitikDosenViewModel.URUTAN_PREDIKAT.maxOfOrNull { distribusi[it] ?: 0 } ?: 0)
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
                Column {
                    Text(
                        text = stringResource(R.string.analitik_dosen_section_distribusi),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colorResource(R.color.questify_text_primary)
                    )
                    Text(
                        text = stringResource(R.string.analitik_dosen_distribusi_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = colorResource(R.color.questify_text_muted)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))) {
                AnalitikDosenViewModel.URUTAN_PREDIKAT.forEach { predikat ->
                    val count = distribusi[predikat] ?: 0
                    val fraction = (count.toFloat() / maxCount.toFloat()).coerceIn(0f, 1f)
                    val isSelected = selectedPredikat == predikat
                    val barColor = predikatTextColor(predikat)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_sm)))
                            .background(
                                if (isSelected) colorResource(R.color.questify_chip_selected_bg)
                                else Color.Transparent
                            )
                            .clickable { onSelectPredikat(predikat) }
                            .padding(
                                horizontal = dimensionResource(R.dimen.spacing_xs),
                                vertical = dimensionResource(R.dimen.spacing_xxs)
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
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
                            AnalitikDosenViewModel.RENTANG_PREDIKAT[predikat]?.let { rentang ->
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
                                        .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_pill)))
                                        .background(barColor)
                                )
                            }
                        }
                        Text(
                            text = stringResource(R.string.analitik_dosen_distribusi_count, count),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colorResource(R.color.questify_text_primary),
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(dimensionResource(R.dimen.grade_count_width))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RingkasanPerChallengeCard(
    item: RingkasanPerChallenge,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_lg)),
        color = colorResource(
            if (isSelected) R.color.questify_chip_selected_bg else R.color.questify_glass_surface
        ),
        border = BorderStroke(
            dimensionResource(R.dimen.stroke_thin),
            colorResource(
                if (isSelected) R.color.questify_primary else R.color.questify_glass_border
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.spacing_md)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xxs))) {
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
            }

            HorizontalDivider(
                thickness = dimensionResource(R.dimen.stroke_thin),
                color = colorResource(R.color.questify_glass_border)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MiniStatColumn(
                    label = stringResource(R.string.analitik_dosen_stat_peserta),
                    value = item.jumlahPeserta.toString()
                )
                MiniStatColumn(
                    label = stringResource(R.string.analitik_dosen_stat_rata_akhir),
                    value = formatDecimal(item.rataRataSkorAkhir)
                )
                MiniStatColumn(
                    label = stringResource(R.string.analitik_dosen_stat_tertinggi),
                    value = formatDecimal(item.skorTertinggi)
                )
                MiniStatColumn(
                    label = stringResource(R.string.analitik_dosen_stat_terendah),
                    value = formatDecimal(item.skorTerendah)
                )
                MiniStatColumn(
                    label = stringResource(R.string.analitik_dosen_stat_percobaan),
                    value = formatDecimal(item.rataRataPercobaan)
                )
            }
        }
    }
}

@Composable
private fun ItemProgresCard(item: ItemProgresChallenge) {
    val predikat = item.predikat.orEmpty().uppercase()
    val labelPredikat = item.labelPredikat
        ?: AnalitikDosenViewModel.LABEL_PREDIKAT[predikat]
        ?: stringResource(R.string.common_empty_dash)
    val rentangPredikat = AnalitikDosenViewModel.RENTANG_PREDIKAT[predikat]
    val predikatDisplay = if (predikat.isNotBlank()) {
        stringResource(R.string.analitik_dosen_predikat_format, predikat, labelPredikat)
    } else {
        stringResource(R.string.common_empty_dash)
    }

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
                        text = item.namaMhs,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colorResource(R.color.questify_text_primary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(
                            R.string.analitik_dosen_nim_kelas,
                            item.nim,
                            item.kelas
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = colorResource(R.color.questify_text_secondary)
                    )
                }

                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))

                BadgePill(
                    text = predikatDisplay,
                    subtext = if (predikat.isNotBlank()) rentangPredikat else null,
                    bgColor = predikatBgColor(predikat),
                    borderColor = predikatBorderColor(predikat),
                    textColor = predikatTextColor(predikat)
                )
            }

            if (item.isFirstAttemptA) {
                BadgePill(
                    text = stringResource(R.string.analitik_dosen_badge_first_attempt_a),
                    bgColor = colorResource(R.color.questify_badge_first_attempt_bg),
                    borderColor = colorResource(R.color.questify_badge_first_attempt_border),
                    textColor = colorResource(R.color.questify_badge_first_attempt_text)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xxs))) {
                Text(
                    text = item.judulChallenge,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = colorResource(R.color.questify_text_primary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.judulModul,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorResource(R.color.questify_text_muted),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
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
                MiniStatColumn(
                    label = stringResource(R.string.analitik_dosen_skor_mentah_label),
                    value = formatDecimal(item.skorMentah)
                )
                MiniStatColumn(
                    label = stringResource(R.string.analitik_dosen_skor_akhir_label),
                    value = formatDecimal(item.skorAkhir)
                )
                MiniStatColumn(
                    label = stringResource(R.string.analitik_dosen_percobaan_label),
                    value = stringResource(R.string.analitik_dosen_percobaan_value, item.jumlahPercobaan)
                )
                MiniStatColumn(
                    label = stringResource(R.string.analitik_dosen_bobot_label),
                    value = formatDecimal(item.bobotNilai)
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
                        formatTimestampWib(item.submittedAt)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = colorResource(R.color.questify_text_muted)
                )
            }
        }
    }
}

@Composable
private fun MiniStatColumn(label: String, value: String) {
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
private fun SelectablePillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    sublabel: String? = null
) {
    val hasSublabel = !sublabel.isNullOrBlank()
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(
            dimensionResource(
                if (hasSublabel) R.dimen.corner_md else R.dimen.corner_pill
            )
        ),
        color = colorResource(
            if (selected) R.color.questify_chip_selected_bg else R.color.questify_chip_bg
        ),
        border = BorderStroke(
            dimensionResource(R.dimen.stroke_thin),
            colorResource(
                if (selected) R.color.questify_primary else R.color.questify_glass_border
            )
        ),
        modifier = Modifier.heightIn(min = dimensionResource(R.dimen.chip_min_height))
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = dimensionResource(R.dimen.spacing_md),
                vertical = dimensionResource(R.dimen.badge_pad_v)
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = colorResource(R.color.questify_text_primary),
                maxLines = 1
            )
            if (hasSublabel) {
                Text(
                    text = sublabel.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = colorResource(
                        if (selected) R.color.questify_text_secondary
                        else R.color.questify_text_muted
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun BadgePill(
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
private fun LoadingAnalitikCard() {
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
private fun ErrorAnalitikCard(pesan: String, onRetry: () -> Unit) {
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
private fun EmptyAnalitikCard(pesan: String) {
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
                text = pesan,
                style = MaterialTheme.typography.bodyMedium,
                color = colorResource(R.color.questify_text_secondary),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun predikatTextColor(predikat: String): Color = when (predikat.uppercase()) {
    "A", "AB" -> colorResource(R.color.questify_success_text)
    "B", "BC" -> colorResource(R.color.questify_info_text)
    "C", "D" -> colorResource(R.color.questify_warning_text)
    "E" -> colorResource(R.color.questify_error_text)
    else -> colorResource(R.color.questify_text_secondary)
}

@Composable
private fun predikatBgColor(predikat: String): Color = when (predikat.uppercase()) {
    "A", "AB" -> colorResource(R.color.questify_success_bg)
    "B", "BC" -> colorResource(R.color.questify_info_bg)
    "C", "D" -> colorResource(R.color.questify_warning_bg)
    "E" -> colorResource(R.color.questify_error_bg)
    else -> colorResource(R.color.questify_chip_bg)
}

@Composable
private fun predikatBorderColor(predikat: String): Color = when (predikat.uppercase()) {
    "A", "AB" -> colorResource(R.color.questify_success_border)
    "B", "BC" -> colorResource(R.color.questify_info_border)
    "C", "D" -> colorResource(R.color.questify_warning_border)
    "E" -> colorResource(R.color.questify_error_border)
    else -> colorResource(R.color.questify_glass_border)
}

@Composable
private fun formatDecimal(value: Double): String =
    String.format(Locale.US, stringResource(R.string.common_decimal_format), value)

@Composable
private fun formatTimestampWib(raw: String?): String {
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
private fun analitikInputColors() = OutlinedTextFieldDefaults.colors(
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