package com.gas.questify.view.dosen

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.gas.questify.modeldata.DataModul
import com.gas.questify.view.QuestifyGradientBackground
import com.gas.questify.viewmodel.PenyediaViewModel
import com.gas.questify.viewmodel.dosen.KelolaModulViewModel
import com.gas.questify.viewmodel.dosen.StatusKelolaModul

@Composable
fun HalamanKelolaModul(
    nidnDosenAktif: String,
    onNavigateBack: () -> Unit,
    onNavigateToEntry: () -> Unit,
    onNavigateToEdit: (Int) -> Unit,
    onModulClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: KelolaModulViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current
    var sudahPernahResume by remember { mutableStateOf(false) }

    // Muat ulang otomatis saat kembali dari Entry/Edit/Detail tanpa double-fetch di awal
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (sudahPernahResume) {
                    viewModel.muatDaftarModul(isRefresh = true)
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

    QuestifyGradientBackground(modifier = modifier) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
            containerColor = Color.Transparent,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = colorResource(R.color.questify_dialog_surface),
                        contentColor = colorResource(R.color.questify_text_primary),
                        actionColor = colorResource(R.color.questify_info_text)
                    )
                }
            },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = onNavigateToEntry,
                    containerColor = colorResource(R.color.questify_primary),
                    contentColor = colorResource(R.color.questify_text_primary),
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.modul_cd_add)
                        )
                    },
                    text = {
                        Text(
                            text = stringResource(R.string.modul_fab_add),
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
                KelolaModulTopBar(
                    isRefreshing = uiState.isRefreshing,
                    onNavigateBack = onNavigateBack,
                    onRefresh = { viewModel.muatDaftarModul(isRefresh = true) }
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
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                ) {
                    item(key = "filter_modul") {
                        FilterKelolaModulCard(
                            searchQuery = uiState.searchQuery,
                            hanyaModulSaya = uiState.hanyaModulSaya,
                            onSearchChange = viewModel::onSearchQueryChange,
                            onSelectSemua = { viewModel.onFilterModulSayaChange(false, nidnDosenAktif) },
                            onSelectMilikSaya = { viewModel.onFilterModulSayaChange(true, nidnDosenAktif) },
                            onResetFilter = viewModel::resetFilter
                        )
                    }

                    when (val status = uiState.status) {
                        is StatusKelolaModul.Loading -> {
                            item(key = "loading_modul") {
                                LoadingModulCard()
                            }
                        }

                        is StatusKelolaModul.Error -> {
                            item(key = "error_modul") {
                                ErrorModulCard(
                                    pesan = status.pesan,
                                    onRetry = { viewModel.muatDaftarModul() }
                                )
                            }
                        }

                        is StatusKelolaModul.Empty -> {
                            val hasFilter = uiState.searchQuery.isNotBlank() || uiState.hanyaModulSaya
                            item(key = "empty_modul") {
                                EmptyKelolaModulCard(
                                    hasFilter = hasFilter,
                                    onResetFilter = viewModel::resetFilter
                                )
                            }
                        }

                        is StatusKelolaModul.Success -> {
                            items(
                                items = status.moduls,
                                key = { "modul_${it.idModul}" }
                            ) { modul ->
                                val isPemilik = nidnDosenAktif.isNotBlank() && modul.nidn == nidnDosenAktif
                                KartuKelolaModul(
                                    modul = modul,
                                    isPemilik = isPemilik,
                                    isDownloaded = modul.idModul in uiState.downloadedModulIds,
                                    onClick = { onModulClick(modul.idModul) },
                                    onEdit = { onNavigateToEdit(modul.idModul) },
                                    onDelete = { viewModel.konfirmasiHapusModul(modul, nidnDosenAktif) }
                                )
                            }
                        }
                    }
                }
            }
        }

        uiState.modulUntukDihapus?.let { modul ->
            AlertDialog(
                onDismissRequest = { if (!uiState.isDeleting) viewModel.batalHapusModul() },
                containerColor = colorResource(R.color.questify_dialog_surface),
                titleContentColor = colorResource(R.color.questify_text_primary),
                textContentColor = colorResource(R.color.questify_text_secondary),
                title = {
                    Text(
                        text = stringResource(R.string.modul_delete_title),
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.modul_delete_message, modul.judulModul)
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.eksekusiHapusModul(nidnDosenAktif) },
                        enabled = !uiState.isDeleting,
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorResource(R.color.questify_error_border),
                            contentColor = colorResource(R.color.questify_text_primary)
                        )
                    ) {
                        if (uiState.isDeleting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(dimensionResource(R.dimen.progress_inline_size)),
                                strokeWidth = dimensionResource(R.dimen.progress_stroke_width),
                                color = colorResource(R.color.questify_text_primary)
                            )
                            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                            Text(text = stringResource(R.string.modul_deleting))
                        } else {
                            Text(text = stringResource(R.string.common_delete))
                        }
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = viewModel::batalHapusModul,
                        enabled = !uiState.isDeleting
                    ) {
                        Text(
                            text = stringResource(R.string.common_cancel),
                            color = colorResource(R.color.questify_text_secondary)
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun KelolaModulTopBar(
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
                text = stringResource(R.string.title_kelola_modul),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colorResource(R.color.questify_text_primary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(R.string.modul_kelola_subtitle),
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
private fun FilterKelolaModulCard(
    searchQuery: String,
    hanyaModulSaya: Boolean,
    onSearchChange: (String) -> Unit,
    onSelectSemua: () -> Unit,
    onSelectMilikSaya: () -> Unit,
    onResetFilter: () -> Unit
) {
    val hasFilter = searchQuery.isNotBlank() || hanyaModulSaya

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
                value = searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = {
                    Text(
                        text = stringResource(R.string.modul_search_placeholder),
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
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.common_clear_search)
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                colors = kelolaModulInputColors()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))) {
                    ModulFilterPill(
                        label = stringResource(R.string.modul_filter_all),
                        selected = !hanyaModulSaya,
                        onClick = onSelectSemua
                    )
                    ModulFilterPill(
                        label = stringResource(R.string.modul_filter_mine),
                        selected = hanyaModulSaya,
                        onClick = onSelectMilikSaya
                    )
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
private fun ModulFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_pill)),
        color = colorResource(
            if (selected) R.color.questify_chip_selected_bg
            else R.color.questify_chip_bg
        ),
        border = BorderStroke(
            dimensionResource(R.dimen.stroke_thin),
            colorResource(
                if (selected) R.color.questify_primary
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
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = colorResource(R.color.questify_text_primary)
            )
        }
    }
}

@Composable
private fun KartuKelolaModul(
    modul: DataModul,
    isPemilik: Boolean,
    isDownloaded: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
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
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))
                ) {
                    Text(
                        text = modul.judulModul,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colorResource(R.color.questify_text_primary),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = modul.deskripsi,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorResource(R.color.questify_text_secondary),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (isPemilik) {
                    Row {
                        IconButton(onClick = onEdit) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = stringResource(R.string.modul_cd_edit),
                                tint = colorResource(R.color.questify_info_text)
                            )
                        }
                        IconButton(onClick = onDelete) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.modul_cd_delete),
                                tint = colorResource(R.color.questify_error_text)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isPemilik) {
                        stringResource(R.string.modul_badge_owner)
                    } else {
                        stringResource(R.string.modul_dosen_prefix, modul.namaDosen ?: modul.nidn)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isPemilik) FontWeight.SemiBold else FontWeight.Normal,
                    color = colorResource(
                        if (isPemilik) R.color.questify_info_text
                        else R.color.questify_text_muted
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))

                Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))) {
                    if (isDownloaded) {
                        Surface(
                            color = colorResource(R.color.questify_success_bg),
                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_sm)),
                            border = BorderStroke(
                                dimensionResource(R.dimen.stroke_thin),
                                colorResource(R.color.questify_success_border)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = dimensionResource(R.dimen.badge_pad_h),
                                    vertical = dimensionResource(R.dimen.badge_pad_v)
                                ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(dimensionResource(R.dimen.icon_xs)),
                                    tint = colorResource(R.color.questify_success_text)
                                )
                                Text(
                                    text = stringResource(R.string.modul_badge_offline),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colorResource(R.color.questify_success_text)
                                )
                            }
                        }
                    }

                    Surface(
                        color = colorResource(R.color.questify_info_bg),
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_sm)),
                        border = BorderStroke(
                            dimensionResource(R.dimen.stroke_thin),
                            colorResource(R.color.questify_info_border)
                        )
                    ) {
                        Text(
                            text = stringResource(
                                R.string.modul_badge_challenge_count,
                                modul.jumlahChallenge
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colorResource(R.color.questify_info_text),
                            modifier = Modifier.padding(
                                horizontal = dimensionResource(R.dimen.badge_pad_h),
                                vertical = dimensionResource(R.dimen.badge_pad_v)
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingModulCard() {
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
private fun ErrorModulCard(
    pesan: String,
    onRetry: () -> Unit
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
                contentDescription = stringResource(R.string.cd_error_icon),
                modifier = Modifier.size(dimensionResource(R.dimen.icon_lg)),
                tint = colorResource(R.color.questify_error_text)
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
private fun EmptyKelolaModulCard(
    hasFilter: Boolean,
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
                .padding(dimensionResource(R.dimen.spacing_xl)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
        ) {
            Icon(
                imageVector = Icons.Rounded.Inbox,
                contentDescription = null,
                modifier = Modifier.size(dimensionResource(R.dimen.icon_lg)),
                tint = colorResource(R.color.questify_text_muted)
            )
            Text(
                text = stringResource(
                    if (hasFilter) R.string.modul_empty_filter
                    else R.string.modul_empty_kelola
                ),
                style = MaterialTheme.typography.bodyMedium,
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
private fun kelolaModulInputColors(): TextFieldColors =
    OutlinedTextFieldDefaults.colors(
        focusedTextColor = colorResource(R.color.questify_text_primary),
        unfocusedTextColor = colorResource(R.color.questify_text_primary),
        disabledTextColor = colorResource(R.color.questify_text_muted),
        focusedContainerColor = colorResource(R.color.questify_input_bg),
        unfocusedContainerColor = colorResource(R.color.questify_input_bg),
        disabledContainerColor = colorResource(R.color.questify_input_bg),
        errorContainerColor = colorResource(R.color.questify_error_bg),
        focusedBorderColor = colorResource(R.color.questify_primary),
        unfocusedBorderColor = colorResource(R.color.questify_glass_border),
        disabledBorderColor = colorResource(R.color.questify_glass_border),
        errorBorderColor = colorResource(R.color.questify_error_border),
        focusedPlaceholderColor = colorResource(R.color.questify_text_muted),
        unfocusedPlaceholderColor = colorResource(R.color.questify_text_muted),
        focusedLeadingIconColor = colorResource(R.color.questify_text_secondary),
        unfocusedLeadingIconColor = colorResource(R.color.questify_text_muted),
        focusedTrailingIconColor = colorResource(R.color.questify_text_secondary),
        unfocusedTrailingIconColor = colorResource(R.color.questify_text_muted),
        cursorColor = colorResource(R.color.questify_primary)
    )