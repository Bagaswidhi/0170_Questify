package com.gas.questify.view.admin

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
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gas.questify.R
import com.gas.questify.modeldata.DataUser
import com.gas.questify.view.QuestifyGradientBackground
import com.gas.questify.viewmodel.PenyediaViewModel
import com.gas.questify.viewmodel.admin.AnalitikAdminViewModel
import com.gas.questify.viewmodel.admin.RingkasanStatistikUser
import com.gas.questify.viewmodel.admin.StatusAnalitikAdmin

private val DAFTAR_ROLE_FILTER = listOf("ADMIN", "DOSEN", "MAHASISWA")

@Composable
fun HalamanAnalitikAdmin(
    onNavigateBack: () -> Unit,
    onUserClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AnalitikAdminViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && uiState.status is StatusAnalitikAdmin.Success) {
                viewModel.muatAnalitik(isRefresh = true)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(uiState.pesanFeedback) {
        uiState.pesanFeedback?.let { pesan ->
            snackbarHostState.showSnackbar(pesan)
            viewModel.bersihkanFeedback()
        }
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
                        actionColor = colorResource(R.color.questify_info_text),
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md))
                    )
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AnalitikAdminTopBar(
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

                when (val status = uiState.status) {
                    is StatusAnalitikAdmin.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = dimensionResource(R.dimen.spacing_md)),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            LoadingAnalitikAdminCard()
                        }
                    }

                    is StatusAnalitikAdmin.Error -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = dimensionResource(R.dimen.spacing_md)),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            ErrorAnalitikAdminCard(
                                pesan = status.pesan,
                                onRetry = { viewModel.muatAnalitik() }
                            )
                        }
                    }

                    is StatusAnalitikAdmin.Empty -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = dimensionResource(R.dimen.spacing_md)),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            EmptyAnalitikAdminCard(
                                pesan = stringResource(R.string.admin_analitik_empty)
                            )
                        }
                    }

                    is StatusAnalitikAdmin.Success -> {
                        val adaFilterAktif = uiState.searchQuery.isNotBlank() ||
                                uiState.selectedRole != null ||
                                uiState.selectedKelas != null
                        val warnaAdmin = colorResource(R.color.questify_badge_admin)
                        val warnaDosen = colorResource(R.color.questify_badge_dosen)
                        val warnaMhs = colorResource(R.color.questify_badge_mhs)
                        val warnaKelas = colorResource(R.color.questify_primary)

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = dimensionResource(R.dimen.spacing_md),
                                end = dimensionResource(R.dimen.spacing_md),
                                top = dimensionResource(R.dimen.spacing_xs),
                                bottom = dimensionResource(R.dimen.spacing_lg)
                            ),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
                        ) {
                            item(key = "ringkasan_kpi") {
                                GridRingkasanUser(ringkasan = status.ringkasan)
                            }

                            item(key = "distribusi_role") {
                                KartuDistribusiBatang(
                                    judul = stringResource(R.string.admin_analitik_section_role),
                                    data = status.ringkasan.distribusiRole,
                                    totalAcuan = status.ringkasan.totalPengguna.coerceAtLeast(1),
                                    barColorProvider = { label ->
                                        when (label.uppercase()) {
                                            "ADMIN" -> warnaAdmin
                                            "DOSEN" -> warnaDosen
                                            else -> warnaMhs
                                        }
                                    }
                                )
                            }

                            if (status.ringkasan.distribusiKelasMahasiswa.isNotEmpty()) {
                                item(key = "distribusi_kelas") {
                                    val maxKelas = status.ringkasan.distribusiKelasMahasiswa.values
                                        .maxOrNull()
                                        ?.coerceAtLeast(1) ?: 1
                                    val dataKelasBerlabel = buildMap {
                                        status.ringkasan.distribusiKelasMahasiswa.forEach { (kelas, jumlah) ->
                                            put(
                                                stringResource(R.string.admin_user_kelas_item, kelas),
                                                jumlah
                                            )
                                        }
                                    }
                                    KartuDistribusiBatang(
                                        judul = stringResource(R.string.admin_analitik_section_kelas),
                                        data = dataKelasBerlabel,
                                        totalAcuan = maxKelas,
                                        barColorProvider = { warnaKelas }
                                    )
                                }
                            }

                            item(key = "pengguna_terbaru") {
                                KartuPenggunaTerbaru(
                                    daftar = status.ringkasan.penggunaTerbaru,
                                    onUserClick = onUserClick
                                )
                            }

                            item(key = "filter_header") {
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
                                        verticalArrangement = Arrangement.spacedBy(
                                            dimensionResource(R.dimen.spacing_sm)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = stringResource(
                                                    R.string.admin_analitik_section_list,
                                                    status.penggunaTersaring.size
                                                ),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = colorResource(R.color.questify_text_primary)
                                            )
                                            if (adaFilterAktif) {
                                                TextButton(onClick = viewModel::resetFilter) {
                                                    Text(
                                                        text = stringResource(R.string.common_reset_filter),
                                                        color = colorResource(R.color.questify_info_text)
                                                    )
                                                }
                                            }
                                        }

                                        OutlinedTextField(
                                            value = uiState.searchQuery,
                                            onValueChange = viewModel::onSearchQueryChange,
                                            modifier = Modifier.fillMaxWidth(),
                                            placeholder = {
                                                Text(
                                                    text = stringResource(R.string.admin_user_search_placeholder),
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
                                                    IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Close,
                                                            contentDescription = stringResource(R.string.common_clear_search)
                                                        )
                                                    }
                                                }
                                            },
                                            singleLine = true,
                                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                                            colors = analitikAdminInputColors()
                                        )

                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(
                                                dimensionResource(R.dimen.spacing_sm)
                                            )
                                        ) {
                                            item {
                                                AnalitikFilterPillChip(
                                                    label = stringResource(R.string.admin_user_filter_all_roles),
                                                    selected = uiState.selectedRole == null,
                                                    onClick = { viewModel.onRoleFilterChange(null) }
                                                )
                                            }
                                            items(DAFTAR_ROLE_FILTER) { role ->
                                                AnalitikFilterPillChip(
                                                    label = role,
                                                    selected = uiState.selectedRole == role,
                                                    onClick = {
                                                        viewModel.onRoleFilterChange(
                                                            if (uiState.selectedRole == role) null else role
                                                        )
                                                    }
                                                )
                                            }
                                        }

                                        val tampilkanFilterKelas =
                                            (uiState.selectedRole == null || uiState.selectedRole == "MAHASISWA") &&
                                                    status.kelasTersedia.isNotEmpty()
                                        if (tampilkanFilterKelas) {
                                            LazyRow(
                                                horizontalArrangement = Arrangement.spacedBy(
                                                    dimensionResource(R.dimen.spacing_sm)
                                                )
                                            ) {
                                                item {
                                                    AnalitikFilterPillChip(
                                                        label = stringResource(R.string.admin_analitik_filter_all_kelas),
                                                        selected = uiState.selectedKelas == null,
                                                        onClick = { viewModel.onKelasFilterChange(null) }
                                                    )
                                                }
                                                items(status.kelasTersedia) { kelas ->
                                                    AnalitikFilterPillChip(
                                                        label = stringResource(
                                                            R.string.admin_user_kelas_item,
                                                            kelas
                                                        ),
                                                        selected = uiState.selectedKelas == kelas,
                                                        onClick = {
                                                            viewModel.onKelasFilterChange(
                                                                if (uiState.selectedKelas == kelas) null else kelas
                                                            )
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (status.penggunaTersaring.isEmpty()) {
                                item(key = "empty_filtered") {
                                    EmptyAnalitikAdminCard(
                                        pesan = stringResource(R.string.admin_user_empty_filtered)
                                    )
                                }
                            } else {
                                items(
                                    items = status.penggunaTersaring,
                                    key = { it.idAkun }
                                ) { user ->
                                    KartuItemUserAnalitik(
                                        user = user,
                                        onClick = { onUserClick(user.idAkun) }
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
private fun AnalitikAdminTopBar(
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
                text = stringResource(R.string.title_analitik_admin),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colorResource(R.color.questify_text_primary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(R.string.admin_analitik_subtitle),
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
private fun GridRingkasanUser(ringkasan: RingkasanStatistikUser) {
    Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
        ) {
            KartuAngkaRingkasan(
                icon = Icons.Rounded.Groups,
                label = stringResource(R.string.admin_analitik_metric_total),
                nilai = ringkasan.totalPengguna,
                accentColor = colorResource(R.color.questify_info_text),
                modifier = Modifier.weight(1f)
            )
            KartuAngkaRingkasan(
                icon = Icons.Rounded.Badge,
                label = stringResource(R.string.admin_analitik_metric_admin),
                nilai = ringkasan.totalAdmin,
                accentColor = colorResource(R.color.questify_badge_admin),
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
        ) {
            KartuAngkaRingkasan(
                icon = Icons.Rounded.School,
                label = stringResource(R.string.admin_analitik_metric_dosen),
                nilai = ringkasan.totalDosen,
                accentColor = colorResource(R.color.questify_badge_dosen),
                modifier = Modifier.weight(1f)
            )
            KartuAngkaRingkasan(
                icon = Icons.Rounded.Group,
                label = stringResource(R.string.admin_analitik_metric_mhs),
                nilai = ringkasan.totalMahasiswa,
                accentColor = colorResource(R.color.questify_badge_mhs),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun KartuAngkaRingkasan(
    icon: ImageVector,
    label: String,
    nilai: Int,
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
                text = nilai.toString(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = colorResource(R.color.questify_text_primary),
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = colorResource(R.color.questify_text_secondary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun KartuDistribusiBatang(
    judul: String,
    data: Map<String, Int>,
    totalAcuan: Int,
    barColorProvider: (String) -> Color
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
                    text = judul,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colorResource(R.color.questify_text_primary)
                )
            }

            data.forEach { (label, jumlah) ->
                val rasio = (jumlah.toFloat() / totalAcuan.toFloat()).coerceIn(0f, 1f)
                val barColor = barColorProvider(label)

                Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorResource(R.color.questify_text_secondary)
                        )
                        Text(
                            text = jumlah.toString(),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colorResource(R.color.questify_text_primary)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dimensionResource(R.dimen.bar_height_sm))
                            .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_pill)))
                            .background(colorResource(R.color.questify_bar_track))
                    ) {
                        if (rasio > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(rasio)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_pill)))
                                    .background(barColor)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KartuPenggunaTerbaru(
    daftar: List<DataUser>,
    onUserClick: (Int) -> Unit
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
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.spacing_md))) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = colorResource(R.color.questify_text_primary),
                    modifier = Modifier.size(dimensionResource(R.dimen.icon_sm))
                )
                Text(
                    text = stringResource(R.string.admin_analitik_section_recent),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colorResource(R.color.questify_text_primary)
                )
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_sm)))

            daftar.forEachIndexed { index, user ->
                if (index > 0) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = dimensionResource(R.dimen.spacing_sm)),
                        thickness = dimensionResource(R.dimen.stroke_thin),
                        color = colorResource(R.color.questify_glass_border)
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onUserClick(user.idAkun) },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = user.namaLengkap?.takeIf { it.isNotBlank() } ?: user.email,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = colorResource(R.color.questify_text_primary),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = user.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = colorResource(R.color.questify_text_secondary),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
                    BadgeRoleUser(role = user.role)
                }
            }
        }
    }
}

@Composable
private fun KartuItemUserAnalitik(
    user: DataUser,
    onClick: () -> Unit
) {
    val kelasText = user.kelas?.takeIf { it.isNotBlank() }?.let { kelas ->
        stringResource(R.string.admin_user_kelas_item, kelas)
    }
    val infoTambahan = listOfNotNull(
        user.nomorInduk?.takeIf { it.isNotBlank() },
        kelasText
    ).joinToString("  •  ")

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_lg)),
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
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xxs))
            ) {
                Text(
                    text = user.namaLengkap?.takeIf { it.isNotBlank() } ?: user.email,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colorResource(R.color.questify_text_primary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = user.email,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorResource(R.color.questify_text_secondary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (infoTambahan.isNotEmpty()) {
                    Text(
                        text = infoTambahan,
                        style = MaterialTheme.typography.labelSmall,
                        color = colorResource(R.color.questify_text_muted),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
            BadgeRoleUser(role = user.role)
        }
    }
}

@Composable
private fun AnalitikFilterPillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_pill)),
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
                color = colorResource(R.color.questify_text_primary),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun LoadingAnalitikAdminCard() {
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
private fun ErrorAnalitikAdminCard(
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
private fun EmptyAnalitikAdminCard(pesan: String) {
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
private fun analitikAdminInputColors() = OutlinedTextFieldDefaults.colors(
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