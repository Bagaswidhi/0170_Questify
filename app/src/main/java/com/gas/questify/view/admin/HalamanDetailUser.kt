package com.gas.questify.view.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gas.questify.R
import com.gas.questify.view.QuestifyGradientBackground
import com.gas.questify.viewmodel.PenyediaViewModel
import com.gas.questify.viewmodel.admin.DetailUserViewModel
import com.gas.questify.viewmodel.admin.StatusDetailUser

@Composable
fun HalamanDetailUser(
    idAkunAktif: Int,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailUserViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current
    var isFirstResume by remember { mutableStateOf(true) }

    val userAktif = (uiState.status as? StatusDetailUser.Success)?.user
    val isAkunSendiri = userAktif != null && userAktif.idAkun == idAkunAktif
    val dash = stringResource(R.string.common_empty_dash)

    // Muat ulang detail bila baru kembali dari HalamanEditUser tanpa fetch ganda di awal
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (isFirstResume) {
                    isFirstResume = false
                } else if (uiState.status is StatusDetailUser.Success) {
                    viewModel.muatDetail(isRefresh = true)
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

    LaunchedEffect(uiState.isHapusBerhasil) {
        if (uiState.isHapusBerhasil) {
            viewModel.resetStatusHapus()
            onNavigateBack()
        }
    }

    if (uiState.tampilkanDialogHapus && userAktif != null) {
        val displayName = userAktif.namaLengkap?.takeIf { it.isNotBlank() } ?: userAktif.email
        AlertDialog(
            onDismissRequest = { if (!uiState.isDeleting) viewModel.batalHapus() },
            containerColor = colorResource(R.color.questify_dialog_surface),
            titleContentColor = colorResource(R.color.questify_text_primary),
            textContentColor = colorResource(R.color.questify_text_secondary),
            title = {
                Text(
                    text = stringResource(R.string.admin_user_delete_title),
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                Text(text = stringResource(R.string.admin_user_delete_message, displayName))
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.eksekusiHapus(idAkunAktif) },
                    enabled = !uiState.isDeleting,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_sm)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorResource(R.color.questify_error_bg),
                        contentColor = colorResource(R.color.questify_error_text),
                        disabledContainerColor = colorResource(R.color.questify_error_bg).copy(alpha = 0.5f),
                        disabledContentColor = colorResource(R.color.questify_text_muted)
                    ),
                    border = BorderStroke(
                        width = dimensionResource(R.dimen.stroke_thin),
                        color = colorResource(R.color.questify_error_border)
                    )
                ) {
                    if (uiState.isDeleting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(dimensionResource(R.dimen.progress_inline_size)),
                            strokeWidth = dimensionResource(R.dimen.progress_stroke_width),
                            color = colorResource(R.color.questify_error_text)
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.common_delete),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = viewModel::batalHapus,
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

    QuestifyGradientBackground(modifier = modifier) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
            containerColor = Color.Transparent,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = colorResource(R.color.questify_dialog_surface),
                        contentColor = colorResource(R.color.questify_text_primary),
                        actionColor = colorResource(R.color.questify_primary)
                    )
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = dimensionResource(R.dimen.spacing_sm),
                            vertical = dimensionResource(R.dimen.spacing_xs)
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = colorResource(R.color.questify_text_primary)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.title_detail_user),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colorResource(R.color.questify_text_primary),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.admin_user_detail_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = colorResource(R.color.questify_text_secondary),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (userAktif != null) {
                        IconButton(onClick = { viewModel.muatDetail(isRefresh = true) }) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.common_refresh),
                                tint = colorResource(R.color.questify_text_primary)
                            )
                        }
                        IconButton(onClick = { onNavigateToEdit(userAktif.idAkun) }) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = stringResource(R.string.admin_user_cd_edit),
                                tint = colorResource(R.color.questify_primary)
                            )
                        }
                        IconButton(
                            onClick = { viewModel.konfirmasiHapus(idAkunAktif) },
                            enabled = !isAkunSendiri
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = stringResource(R.string.admin_user_cd_delete),
                                tint = if (isAkunSendiri) {
                                    colorResource(R.color.questify_text_muted).copy(alpha = 0.4f)
                                } else {
                                    colorResource(R.color.questify_error_text)
                                }
                            )
                        }
                    }
                }

                if (uiState.isRefreshing) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = colorResource(R.color.questify_primary),
                        trackColor = colorResource(R.color.questify_bar_track)
                    )
                }

                when (val status = uiState.status) {
                    is StatusDetailUser.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = colorResource(R.color.questify_primary)
                            )
                        }
                    }

                    is StatusDetailUser.Error -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(dimensionResource(R.dimen.spacing_lg)),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_lg)),
                                color = colorResource(R.color.questify_error_bg),
                                border = BorderStroke(
                                    width = dimensionResource(R.dimen.stroke_thin),
                                    color = colorResource(R.color.questify_error_border)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(dimensionResource(R.dimen.spacing_lg)),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ErrorOutline,
                                        contentDescription = stringResource(R.string.cd_error_icon),
                                        tint = colorResource(R.color.questify_error_text),
                                        modifier = Modifier.size(dimensionResource(R.dimen.icon_lg))
                                    )
                                    Text(
                                        text = status.pesan,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = colorResource(R.color.questify_error_text),
                                        textAlign = TextAlign.Center
                                    )
                                    Button(
                                        onClick = { viewModel.muatDetail() },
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

                    is StatusDetailUser.Success -> {
                        val user = status.user
                        val roleAccent = when (user.role.uppercase()) {
                            "ADMIN" -> colorResource(R.color.questify_badge_admin)
                            "DOSEN" -> colorResource(R.color.questify_badge_dosen)
                            else -> colorResource(R.color.questify_badge_mhs)
                        }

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
                                border = BorderStroke(
                                    width = dimensionResource(R.dimen.stroke_thin),
                                    color = colorResource(R.color.questify_glass_border)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(dimensionResource(R.dimen.spacing_md)),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(dimensionResource(R.dimen.home_avatar_size))
                                            .clip(CircleShape)
                                            .background(roleAccent.copy(alpha = 0.22f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Person,
                                            contentDescription = null,
                                            tint = roleAccent,
                                            modifier = Modifier.size(dimensionResource(R.dimen.icon_md) + dimensionResource(R.dimen.spacing_xs))
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))
                                    ) {
                                        Text(
                                            text = user.namaLengkap?.takeIf { it.isNotBlank() } ?: user.email,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = colorResource(R.color.questify_text_primary)
                                        )
                                        BadgeRoleUser(role = user.role)
                                    }
                                }
                            }

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_lg)),
                                color = colorResource(R.color.questify_glass_surface),
                                border = BorderStroke(
                                    width = dimensionResource(R.dimen.stroke_thin),
                                    color = colorResource(R.color.questify_glass_border)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(dimensionResource(R.dimen.spacing_md)),
                                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                                ) {
                                    Text(
                                        text = stringResource(R.string.admin_user_detail_section_info),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colorResource(R.color.questify_text_primary)
                                    )
                                    HorizontalDivider(
                                        color = colorResource(R.color.questify_glass_border).copy(alpha = 0.5f)
                                    )
                                    BarisInfoDetailUser(
                                        label = stringResource(R.string.admin_user_label_id_akun),
                                        nilai = stringResource(R.string.admin_user_value_id_akun, user.idAkun)
                                    )
                                    BarisInfoDetailUser(
                                        label = stringResource(R.string.admin_user_label_nama_lengkap),
                                        nilai = user.namaLengkap?.takeIf { it.isNotBlank() } ?: dash
                                    )
                                    BarisInfoDetailUser(
                                        label = stringResource(R.string.label_email),
                                        nilai = user.email
                                    )
                                    BarisInfoDetailUser(
                                        label = stringResource(R.string.admin_user_label_peran),
                                        nilai = user.role.uppercase()
                                    )
                                    BarisInfoDetailUser(
                                        label = stringResource(labelNomorIndukResUntukRole(user.role)),
                                        nilai = user.nomorInduk?.takeIf { it.isNotBlank() } ?: dash
                                    )
                                    if (user.role.equals("MAHASISWA", ignoreCase = true)) {
                                        BarisInfoDetailUser(
                                            label = stringResource(R.string.admin_user_label_kelas),
                                            nilai = user.kelas?.takeIf { it.isNotBlank() } ?: dash
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = { onNavigateToEdit(user.idAkun) },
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
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(dimensionResource(R.dimen.icon_sm))
                                )
                                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
                                Text(
                                    text = stringResource(R.string.admin_user_btn_edit),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            OutlinedButton(
                                onClick = { viewModel.konfirmasiHapus(idAkunAktif) },
                                enabled = !isAkunSendiri,
                                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                                border = BorderStroke(
                                    width = dimensionResource(R.dimen.stroke_thin),
                                    color = if (isAkunSendiri) {
                                        colorResource(R.color.questify_glass_border).copy(alpha = 0.4f)
                                    } else {
                                        colorResource(R.color.questify_error_border)
                                    }
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (isAkunSendiri) {
                                        Color.Transparent
                                    } else {
                                        colorResource(R.color.questify_error_bg)
                                    },
                                    contentColor = colorResource(R.color.questify_error_text),
                                    disabledContentColor = colorResource(R.color.questify_text_muted).copy(alpha = 0.6f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(dimensionResource(R.dimen.button_height))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = null,
                                    modifier = Modifier.size(dimensionResource(R.dimen.icon_sm))
                                )
                                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
                                Text(
                                    text = stringResource(R.string.admin_user_btn_delete),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            if (isAkunSendiri) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                                    color = colorResource(R.color.questify_info_bg),
                                    border = BorderStroke(
                                        width = dimensionResource(R.dimen.stroke_thin),
                                        color = colorResource(R.color.questify_info_border)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(dimensionResource(R.dimen.spacing_sm) + dimensionResource(R.dimen.spacing_xs)),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Info,
                                            contentDescription = stringResource(R.string.cd_info_icon),
                                            tint = colorResource(R.color.questify_info_text),
                                            modifier = Modifier.size(dimensionResource(R.dimen.icon_sm))
                                        )
                                        Text(
                                            text = stringResource(R.string.admin_user_self_delete_hint),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colorResource(R.color.questify_text_secondary)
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
}

@Composable
private fun BarisInfoDetailUser(
    label: String,
    nilai: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xxs))) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colorResource(R.color.questify_text_muted)
        )
        Text(
            text = nilai,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = colorResource(R.color.questify_text_primary)
        )
    }
}