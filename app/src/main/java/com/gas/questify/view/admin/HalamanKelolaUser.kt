package com.gas.questify.view.admin

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gas.questify.R
import com.gas.questify.modeldata.DataUser
import com.gas.questify.modeldata.DetailErrorImportUser
import com.gas.questify.modeldata.HasilImportUserCsv
import com.gas.questify.view.QuestifyGradientBackground
import com.gas.questify.viewmodel.PenyediaViewModel
import com.gas.questify.viewmodel.admin.KelolaUserViewModel
import com.gas.questify.viewmodel.admin.StatusKelolaUser
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import java.util.Locale

private const val MAX_CSV_SIZE_BYTES = 5L * 1024L * 1024L
private const val TEMPLATE_CSV_FILENAME = "template_import_pengguna.csv"
private const val TEMPLATE_CSV_CONTENT =
    "role,email,password,nomor_induk,nama_lengkap,kelas\n" +
            "MAHASISWA,mhs1@questify.ac.id,Password123,20240140099,Contoh Mahasiswa,A\n" +
            "DOSEN,dosen1@questify.ac.id,Password123,0512088999,Contoh Dosen,\n" +
            "ADMIN,admin1@questify.ac.id,Password123,198501012010011099,Contoh Admin TU,\n"

@Composable
fun HalamanKelolaUser(
    idAkunAktif: Int,
    onNavigateBack: () -> Unit,
    onNavigateToEntry: () -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToEdit: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: KelolaUserViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current

    val msgReadFailed = stringResource(R.string.admin_import_read_failed)
    val msgTemplateSaved = stringResource(R.string.admin_import_template_saved)
    val msgTemplateFailed = stringResource(R.string.admin_import_template_failed)

    var isFirstResume by remember { mutableStateOf(true) }
    var tampilkanPilihanTambah by remember { mutableStateOf(false) }
    var tampilkanPanduanCsv by remember { mutableStateOf(false) }

    val pilihCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        bacaCsvSebagaiMultipart(context, uri)
            .onSuccess { part ->
                tampilkanPanduanCsv = false
                viewModel.importUsersCsv(part)
            }
            .onFailure { error ->
                viewModel.tampilkanFeedback(error.message ?: msgReadFailed)
            }
    }

    val simpanTemplateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(TEMPLATE_CSV_CONTENT.toByteArray(Charsets.UTF_8))
            } ?: error("Tidak dapat menulis ke lokasi yang dipilih.")
        }.onSuccess {
            viewModel.tampilkanFeedback(msgTemplateSaved)
        }.onFailure { error ->
            viewModel.tampilkanFeedback(error.message ?: msgTemplateFailed)
        }
    }

    // Muat ulang otomatis saat kembali dari Entry/Detail/Edit User tanpa fetch ganda di awal
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (isFirstResume) {
                    isFirstResume = false
                } else {
                    viewModel.muatDaftarUser()
                }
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
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        if (!uiState.isImportingCsv) tampilkanPilihanTambah = true
                    },
                    containerColor = colorResource(R.color.questify_primary),
                    contentColor = colorResource(R.color.questify_text_primary),
                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.admin_user_cd_add)
                    )
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                KelolaUserTopBar(
                    isLoading = uiState.status is StatusKelolaUser.Loading,
                    onNavigateBack = onNavigateBack,
                    onRefresh = { viewModel.muatDaftarUser() }
                )

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = dimensionResource(R.dimen.spacing_md)),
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
                            colors = adminUserInputColors()
                        )

                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                        ) {
                            item {
                                RoleFilterPillChip(
                                    label = stringResource(R.string.admin_user_filter_all_roles),
                                    selected = uiState.selectedRole == null,
                                    onClick = { viewModel.onRoleFilterChange(null) }
                                )
                            }
                            items(KelolaUserViewModel.LIST_ROLE_VALID) { role ->
                                RoleFilterPillChip(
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
                    }
                }

                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_sm)))

                when (val status = uiState.status) {
                    is StatusKelolaUser.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = dimensionResource(R.dimen.spacing_md)),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            LoadingUserCard()
                        }
                    }

                    is StatusKelolaUser.Error -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = dimensionResource(R.dimen.spacing_md)),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            ErrorUserCard(
                                pesan = status.pesan,
                                onRetry = { viewModel.muatDaftarUser() }
                            )
                        }
                    }

                    is StatusKelolaUser.Empty -> {
                        val adaFilter = uiState.searchQuery.isNotBlank() ||
                                uiState.selectedRole != null
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = dimensionResource(R.dimen.spacing_md)),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            EmptyUserCard(
                                pesan = stringResource(
                                    if (adaFilter) {
                                        R.string.admin_user_empty_filtered
                                    } else {
                                        R.string.admin_user_empty_default
                                    }
                                ),
                                showReset = adaFilter,
                                onReset = viewModel::resetFilter
                            )
                        }
                    }

                    is StatusKelolaUser.Success -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = dimensionResource(R.dimen.spacing_md),
                                end = dimensionResource(R.dimen.spacing_md),
                                top = dimensionResource(R.dimen.spacing_xs),
                                bottom = dimensionResource(R.dimen.fab_bottom_clearance)
                            ),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                        ) {
                            items(
                                items = status.users,
                                key = { it.idAkun }
                            ) { user ->
                                KartuItemKelolaUser(
                                    user = user,
                                    isAkunSendiri = user.idAkun == idAkunAktif,
                                    onClick = { onNavigateToDetail(user.idAkun) },
                                    onEdit = { onNavigateToEdit(user.idAkun) },
                                    onDelete = { viewModel.konfirmasiHapusUser(user, idAkunAktif) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Pop-up pilihan ketika tombol + ditekan
        if (tampilkanPilihanTambah) {
            DialogPilihanTambahPengguna(
                onDismiss = { tampilkanPilihanTambah = false },
                onPilihManual = {
                    tampilkanPilihanTambah = false
                    onNavigateToEntry()
                },
                onPilihCsv = {
                    tampilkanPilihanTambah = false
                    tampilkanPanduanCsv = true
                }
            )
        }

        // Pop-up format & aksi pilih file CSV
        if (tampilkanPanduanCsv) {
            DialogImportCsvUser(
                onDismiss = { tampilkanPanduanCsv = false },
                onUnduhTemplate = { simpanTemplateLauncher.launch(TEMPLATE_CSV_FILENAME) },
                onPilihFile = {
                    pilihCsvLauncher.launch(
                        arrayOf(
                            "text/csv",
                            "text/comma-separated-values",
                            "application/csv",
                            "application/vnd.ms-excel",
                            "text/plain"
                        )
                    )
                }
            )
        }

        // Indikator proses upload CSV
        if (uiState.isImportingCsv) {
            DialogLoadingImportUser()
        }

        // Pop-up laporan hasil impor (termasuk peringatan & rincian baris gagal)
        uiState.hasilImportCsv?.let { hasil ->
            DialogHasilImportCsvUser(
                hasil = hasil,
                pesanServer = uiState.pesanHasilImportCsv,
                onDismiss = viewModel::tutupHasilImportCsv
            )
        }

        // Dialog konfirmasi hapus user
        uiState.userUntukDihapus?.let { user ->
            val namaTampil = user.namaLengkap?.takeIf { it.isNotBlank() } ?: user.email
            AlertDialog(
                onDismissRequest = { if (!uiState.isDeleting) viewModel.batalHapusUser() },
                containerColor = colorResource(R.color.questify_dialog_surface),
                titleContentColor = colorResource(R.color.questify_text_primary),
                textContentColor = colorResource(R.color.questify_text_secondary),
                title = {
                    Text(
                        text = stringResource(R.string.admin_user_delete_title),
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.admin_user_delete_message, namaTampil),
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.eksekusiHapusUser(idAkunAktif) },
                        enabled = !uiState.isDeleting,
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorResource(R.color.questify_error_bg),
                            contentColor = colorResource(R.color.questify_error_text),
                            disabledContainerColor = colorResource(R.color.questify_glass_surface),
                            disabledContentColor = colorResource(R.color.questify_text_muted)
                        ),
                        border = BorderStroke(
                            dimensionResource(R.dimen.stroke_thin),
                            colorResource(R.color.questify_error_border)
                        )
                    ) {
                        if (uiState.isDeleting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(dimensionResource(R.dimen.icon_xs)),
                                strokeWidth = dimensionResource(R.dimen.progress_stroke_width),
                                color = colorResource(R.color.questify_error_text)
                            )
                        } else {
                            Text(text = stringResource(R.string.common_delete))
                        }
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = viewModel::batalHapusUser,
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
private fun KelolaUserTopBar(
    isLoading: Boolean,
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
                text = stringResource(R.string.title_kelola_user),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colorResource(R.color.questify_text_primary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(R.string.admin_user_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = colorResource(R.color.questify_text_secondary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        IconButton(onClick = onRefresh, enabled = !isLoading) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = stringResource(R.string.common_refresh),
                tint = colorResource(R.color.questify_text_primary)
            )
        }
    }
}

@Composable
private fun RoleFilterPillChip(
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
private fun LoadingUserCard() {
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
private fun ErrorUserCard(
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
private fun EmptyUserCard(
    pesan: String,
    showReset: Boolean,
    onReset: () -> Unit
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
            if (showReset) {
                TextButton(onClick = onReset) {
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
private fun DialogPilihanTambahPengguna(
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
                text = stringResource(R.string.admin_import_choice_title),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))) {
                Text(
                    text = stringResource(R.string.admin_import_choice_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = colorResource(R.color.questify_text_secondary)
                )
                OpsiTambahUserCard(
                    ikon = Icons.Rounded.Badge,
                    judul = stringResource(R.string.admin_import_choice_manual_title),
                    deskripsi = stringResource(R.string.admin_import_choice_manual_desc),
                    onClick = onPilihManual
                )
                OpsiTambahUserCard(
                    ikon = Icons.Rounded.UploadFile,
                    judul = stringResource(R.string.admin_import_choice_csv_title),
                    deskripsi = stringResource(R.string.admin_import_choice_csv_desc),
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
private fun OpsiTambahUserCard(
    ikon: ImageVector,
    judul: String,
    deskripsi: String,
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
                    imageVector = ikon,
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
                    text = judul,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colorResource(R.color.questify_text_primary)
                )
                Text(
                    text = deskripsi,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorResource(R.color.questify_text_secondary)
                )
            }
        }
    }
}

@Composable
private fun DialogImportCsvUser(
    onDismiss: () -> Unit,
    onUnduhTemplate: () -> Unit,
    onPilihFile: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colorResource(R.color.questify_dialog_surface),
        titleContentColor = colorResource(R.color.questify_text_primary),
        textContentColor = colorResource(R.color.questify_text_secondary),
        title = {
            Text(
                text = stringResource(R.string.admin_import_dialog_title),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))) {
                Text(
                    text = stringResource(R.string.admin_import_guide_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = colorResource(R.color.questify_text_secondary)
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_sm)),
                    color = colorResource(R.color.questify_input_bg),
                    border = BorderStroke(
                        dimensionResource(R.dimen.stroke_thin),
                        colorResource(R.color.questify_glass_border)
                    )
                ) {
                    Text(
                        text = stringResource(R.string.admin_import_guide_header),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace
                        ),
                        color = colorResource(R.color.questify_info_text),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimensionResource(R.dimen.spacing_sm))
                    )
                }
                Text(
                    text = stringResource(R.string.admin_import_guide_rules),
                    style = MaterialTheme.typography.bodySmall,
                    color = colorResource(R.color.questify_text_secondary)
                )
                OutlinedButton(
                    onClick = onUnduhTemplate,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                    border = BorderStroke(
                        dimensionResource(R.dimen.stroke_thin),
                        colorResource(R.color.questify_glass_border)
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = colorResource(R.color.questify_text_primary)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = null,
                        modifier = Modifier.size(dimensionResource(R.dimen.icon_xs))
                    )
                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                    Text(text = stringResource(R.string.admin_import_download_template))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.common_cancel),
                    color = colorResource(R.color.questify_text_secondary)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onPilihFile,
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
                Text(text = stringResource(R.string.admin_import_pick_file))
            }
        }
    )
}

@Composable
private fun DialogLoadingImportUser() {
    AlertDialog(
        onDismissRequest = {},
        containerColor = colorResource(R.color.questify_dialog_surface),
        titleContentColor = colorResource(R.color.questify_text_primary),
        textContentColor = colorResource(R.color.questify_text_secondary),
        title = {
            Text(
                text = stringResource(R.string.admin_import_loading_title),
                fontWeight = FontWeight.Bold
            )
        },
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
                    text = stringResource(R.string.admin_import_loading_message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorResource(R.color.questify_text_primary)
                )
            }
        },
        confirmButton = {}
    )
}

@Composable
private fun DialogHasilImportCsvUser(
    hasil: HasilImportUserCsv,
    pesanServer: String?,
    onDismiss: () -> Unit
) {
    val adaError = hasil.gagal > 0 || hasil.errors.isNotEmpty()
    val (judulRes, ikon, warnaAksen) = when {
        hasil.totalBaris == 0 -> Triple(
            R.string.admin_import_result_empty,
            Icons.Rounded.Info,
            colorResource(R.color.questify_info_text)
        )
        hasil.berhasil > 0 && !adaError -> Triple(
            R.string.admin_import_result_success,
            Icons.Rounded.CheckCircle,
            colorResource(R.color.questify_success_text)
        )
        hasil.berhasil > 0 && adaError -> Triple(
            R.string.admin_import_result_partial,
            Icons.Rounded.Warning,
            colorResource(R.color.questify_warning_text)
        )
        else -> Triple(
            R.string.admin_import_result_failed,
            Icons.Rounded.ErrorOutline,
            colorResource(R.color.questify_error_text)
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colorResource(R.color.questify_dialog_surface),
        titleContentColor = colorResource(R.color.questify_text_primary),
        textContentColor = colorResource(R.color.questify_text_secondary),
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
                    StatImportBox(
                        modifier = Modifier.weight(1f),
                        label = stringResource(R.string.admin_import_stat_total),
                        nilai = hasil.totalBaris,
                        bgColor = colorResource(R.color.questify_info_bg),
                        borderColor = colorResource(R.color.questify_info_border),
                        textColor = colorResource(R.color.questify_info_text)
                    )
                    StatImportBox(
                        modifier = Modifier.weight(1f),
                        label = stringResource(R.string.admin_import_stat_success),
                        nilai = hasil.berhasil,
                        bgColor = colorResource(R.color.questify_success_bg),
                        borderColor = colorResource(R.color.questify_success_border),
                        textColor = colorResource(R.color.questify_success_text)
                    )
                    StatImportBox(
                        modifier = Modifier.weight(1f),
                        label = stringResource(R.string.admin_import_stat_failed),
                        nilai = hasil.gagal,
                        bgColor = colorResource(R.color.questify_error_bg),
                        borderColor = colorResource(R.color.questify_error_border),
                        textColor = colorResource(R.color.questify_error_text)
                    )
                }

                if (hasil.errors.isNotEmpty()) {
                    HorizontalDivider(
                        thickness = dimensionResource(R.dimen.stroke_thin),
                        color = colorResource(R.color.questify_glass_border)
                    )
                    Text(
                        text = stringResource(
                            R.string.admin_import_error_list_title,
                            hasil.errors.size
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colorResource(R.color.questify_error_text)
                    )
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = dimensionResource(R.dimen.import_error_list_max_height)),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))
                    ) {
                        itemsIndexed(
                            items = hasil.errors,
                            key = { idx, err -> "err_${idx}_${err.baris}" }
                        ) { _, err ->
                            ItemErrorImportCsv(err)
                        }
                    }
                }
            }
        },
        confirmButton = {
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
    )
}

@Composable
private fun StatImportBox(
    label: String,
    nilai: Int,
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
                text = nilai.toString(),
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
private fun ItemErrorImportCsv(error: DetailErrorImportUser) {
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
            val identifier = listOfNotNull(
                error.email?.takeIf { it.isNotBlank() },
                error.nomorInduk?.takeIf { it.isNotBlank() }
            ).joinToString(" • ")

            val headerText = if (identifier.isNotEmpty()) {
                stringResource(R.string.admin_import_error_row_with_id, error.baris, identifier)
            } else {
                stringResource(R.string.admin_import_error_row_only, error.baris)
            }

            Text(
                text = headerText,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = colorResource(R.color.questify_error_text),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = error.pesan,
                style = MaterialTheme.typography.bodySmall,
                color = colorResource(R.color.questify_text_primary)
            )
        }
    }
}

@Composable
private fun KartuItemKelolaUser(
    user: DataUser,
    isAkunSendiri: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val namaTampil = user.namaLengkap?.takeIf { it.isNotBlank() } ?: user.email
    val labelId = resolveLabelNomorInduk(user.role)
    val nilaiId = user.nomorInduk?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.common_empty_dash)
    val kelasText = if (user.role.equals("MAHASISWA", ignoreCase = true)) {
        user.kelas?.takeIf { it.isNotBlank() }?.let { kelas ->
            stringResource(R.string.admin_user_kelas_item, kelas)
        }
    } else {
        null
    }
    val activeText = if (isAkunSendiri) {
        stringResource(R.string.admin_user_active_account)
    } else {
        null
    }
    val infoBaris = listOfNotNull(
        "$labelId: $nilaiId",
        kelasText,
        activeText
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
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.spacing_md))) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = namaTampil,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colorResource(R.color.questify_text_primary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xxs)))
                    Text(
                        text = user.email,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorResource(R.color.questify_text_secondary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = stringResource(R.string.admin_user_cd_edit),
                        tint = colorResource(R.color.questify_info_text)
                    )
                }
                IconButton(
                    onClick = onDelete,
                    enabled = !isAkunSendiri
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.admin_user_cd_delete),
                        tint = if (isAkunSendiri) {
                            colorResource(R.color.questify_text_muted).copy(alpha = 0.4f)
                        } else {
                            colorResource(R.color.questify_error_text)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_sm)))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = infoBaris,
                    style = MaterialTheme.typography.labelMedium,
                    color = colorResource(R.color.questify_text_muted),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
                BadgeRoleUser(role = user.role)
            }
        }
    }
}

@Composable
internal fun BadgeRoleUser(role: String) {
    val accent = colorResource(
        when (role.uppercase()) {
            "ADMIN" -> R.color.questify_badge_admin
            "DOSEN" -> R.color.questify_badge_dosen
            else -> R.color.questify_badge_mhs
        }
    )
    Surface(
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_pill)),
        color = accent.copy(alpha = 0.22f),
        border = BorderStroke(
            dimensionResource(R.dimen.stroke_thin),
            accent.copy(alpha = 0.65f)
        )
    ) {
        Text(
            text = role.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = colorResource(R.color.questify_text_primary),
            maxLines = 1,
            modifier = Modifier.padding(
                horizontal = dimensionResource(R.dimen.badge_pad_h),
                vertical = dimensionResource(R.dimen.badge_pad_v)
            )
        )
    }
}

@Composable
private fun resolveLabelNomorInduk(role: String): String = when (role.uppercase()) {
    "ADMIN" -> stringResource(R.string.admin_user_label_nip_short)
    "DOSEN" -> stringResource(R.string.admin_user_label_nidn_short)
    "MAHASISWA" -> stringResource(R.string.admin_user_label_nim_short)
    else -> stringResource(R.string.admin_user_label_nomor_induk_default)
}

@Composable
private fun adminUserInputColors() = OutlinedTextFieldDefaults.colors(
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

private fun bacaCsvSebagaiMultipart(context: Context, uri: Uri): Result<MultipartBody.Part> =
    runCatching {
        val namaFile = ambilNamaFileDariUri(context, uri) ?: "import_users.csv"
        if (!namaFile.lowercase(Locale.ROOT).endsWith(".csv")) {
            error("Format file tidak didukung. Pilih file berekstensi .csv.")
        }

        val stream = context.contentResolver.openInputStream(uri)
            ?: error("Tidak dapat membuka file CSV yang dipilih.")

        val bytes = stream.use { input ->
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(8 * 1024)
            var total = 0L
            while (true) {
                val read = input.read(buffer)
                if (read == -1) break
                total += read
                if (total > MAX_CSV_SIZE_BYTES) {
                    error("Ukuran file CSV maksimal 5 MB.")
                }
                output.write(buffer, 0, read)
            }
            output.toByteArray()
        }

        if (bytes.isEmpty()) {
            error("File CSV yang dipilih kosong.")
        }

        val body = bytes.toRequestBody("text/csv".toMediaTypeOrNull())
        MultipartBody.Part.createFormData("file", namaFile, body)
    }

private fun ambilNamaFileDariUri(context: Context, uri: Uri): String? {
    return runCatching {
        context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) cursor.getString(idx) else null
            } else {
                null
            }
        }
    }.getOrNull()
}