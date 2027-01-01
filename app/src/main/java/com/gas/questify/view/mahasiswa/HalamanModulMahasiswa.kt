package com.gas.questify.view.mahasiswa

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import com.gas.questify.viewmodel.mahasiswa.ModulMahasiswaViewModel
import com.gas.questify.viewmodel.mahasiswa.StatusModulMahasiswa

@Composable
fun HalamanModulMahasiswa(
    onNavigateBack: () -> Unit,
    onModulClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ModulMahasiswaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current
    var sudahPernahResume by remember { mutableStateOf(false) }

    // Segarkan status luring setiap kali kembali dari HalamanDetailModul
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (sudahPernahResume) {
                    viewModel.segarkanStatusUnduhan()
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
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                ModulMahasiswaTopBar(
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
                    contentPadding = PaddingValues(dimensionResource(R.dimen.spacing_md)),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                ) {
                    item(key = "search_modul_mhs") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_lg)),
                            color = colorResource(R.color.questify_glass_surface),
                            border = BorderStroke(
                                dimensionResource(R.dimen.stroke_thin),
                                colorResource(R.color.questify_glass_border)
                            )
                        ) {
                            OutlinedTextField(
                                value = uiState.searchQuery,
                                onValueChange = viewModel::onSearchQueryChange,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(dimensionResource(R.dimen.spacing_md)),
                                placeholder = {
                                    Text(
                                        text = stringResource(R.string.modul_search_placeholder),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Search, contentDescription = null)
                                },
                                trailingIcon = {
                                    if (uiState.searchQuery.isNotEmpty()) {
                                        IconButton(onClick = viewModel::resetPencarian) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = stringResource(
                                                    R.string.common_clear_search
                                                )
                                            )
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                                colors = modulMahasiswaInputColors()
                            )
                        }
                    }

                    when (val status = uiState.status) {
                        is StatusModulMahasiswa.Loading -> {
                            item(key = "loading_modul_mhs") {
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
                                        verticalArrangement = Arrangement.spacedBy(
                                            dimensionResource(R.dimen.spacing_sm)
                                        )
                                    ) {
                                        CircularProgressIndicator(
                                            color = colorResource(R.color.questify_primary)
                                        )
                                        Text(
                                            text = stringResource(R.string.common_loading),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colorResource(R.color.questify_text_secondary)
                                        )
                                    }
                                }
                            }
                        }

                        is StatusModulMahasiswa.Error -> {
                            item(key = "error_modul_mhs") {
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
                                        verticalArrangement = Arrangement.spacedBy(
                                            dimensionResource(R.dimen.spacing_sm)
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ErrorOutline,
                                            contentDescription = stringResource(R.string.cd_error_icon),
                                            modifier = Modifier.size(dimensionResource(R.dimen.icon_lg)),
                                            tint = colorResource(R.color.questify_error_text)
                                        )
                                        Text(
                                            text = status.pesan,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colorResource(R.color.questify_error_text),
                                            textAlign = TextAlign.Center
                                        )
                                        Button(
                                            onClick = { viewModel.muatDaftarModul() },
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
                        }

                        is StatusModulMahasiswa.Empty -> {
                            val adaQuery = uiState.searchQuery.isNotBlank()
                            item(key = "empty_modul_mhs") {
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
                                        verticalArrangement = Arrangement.spacedBy(
                                            dimensionResource(R.dimen.spacing_sm)
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Inbox,
                                            contentDescription = null,
                                            modifier = Modifier.size(dimensionResource(R.dimen.icon_lg)),
                                            tint = colorResource(R.color.questify_text_muted)
                                        )
                                        Text(
                                            text = if (adaQuery) {
                                                stringResource(
                                                    R.string.modul_empty_search_mhs,
                                                    uiState.searchQuery
                                                )
                                            } else {
                                                stringResource(R.string.modul_empty_mhs)
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colorResource(R.color.questify_text_secondary),
                                            textAlign = TextAlign.Center
                                        )
                                        if (adaQuery) {
                                            TextButton(onClick = viewModel::resetPencarian) {
                                                Text(
                                                    text = stringResource(R.string.modul_reset_search),
                                                    color = colorResource(R.color.questify_info_text)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        is StatusModulMahasiswa.Success -> {
                            items(
                                items = status.moduls,
                                key = { "modul_mhs_${it.idModul}" }
                            ) { modul ->
                                KartuModulMahasiswa(
                                    modul = modul,
                                    isDownloaded = modul.idModul in uiState.downloadedModulIds,
                                    onClick = { onModulClick(modul.idModul) }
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
private fun ModulMahasiswaTopBar(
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
                text = stringResource(R.string.title_modul_mahasiswa),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colorResource(R.color.questify_text_primary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(R.string.modul_mhs_subtitle),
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
private fun KartuModulMahasiswa(
    modul: DataModul,
    isDownloaded: Boolean,
    onClick: () -> Unit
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = modul.judulModul,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colorResource(R.color.questify_text_primary),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (isDownloaded) {
                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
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
                            horizontalArrangement = Arrangement.spacedBy(
                                dimensionResource(R.dimen.spacing_xs)
                            )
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
            }

            Text(
                text = modul.deskripsi,
                style = MaterialTheme.typography.bodyMedium,
                color = colorResource(R.color.questify_text_secondary),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.modul_dosen_prefix, modul.namaDosen ?: modul.nidn),
                    style = MaterialTheme.typography.labelMedium,
                    color = colorResource(R.color.questify_text_muted),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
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

@Composable
private fun modulMahasiswaInputColors(): TextFieldColors =
    OutlinedTextFieldDefaults.colors(
        focusedTextColor = colorResource(R.color.questify_text_primary),
        unfocusedTextColor = colorResource(R.color.questify_text_primary),
        disabledTextColor = colorResource(R.color.questify_text_muted),
        focusedContainerColor = colorResource(R.color.questify_input_bg),
        unfocusedContainerColor = colorResource(R.color.questify_input_bg),
        disabledContainerColor = colorResource(R.color.questify_input_bg),
        focusedBorderColor = colorResource(R.color.questify_primary),
        unfocusedBorderColor = colorResource(R.color.questify_glass_border),
        disabledBorderColor = colorResource(R.color.questify_glass_border),
        focusedPlaceholderColor = colorResource(R.color.questify_text_muted),
        unfocusedPlaceholderColor = colorResource(R.color.questify_text_muted),
        focusedLeadingIconColor = colorResource(R.color.questify_text_secondary),
        unfocusedLeadingIconColor = colorResource(R.color.questify_text_muted),
        focusedTrailingIconColor = colorResource(R.color.questify_text_secondary),
        unfocusedTrailingIconColor = colorResource(R.color.questify_text_muted),
        cursorColor = colorResource(R.color.questify_primary)
    )