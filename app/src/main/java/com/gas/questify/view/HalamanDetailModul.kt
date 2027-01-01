package com.gas.questify.view

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gas.questify.R
import com.gas.questify.viewmodel.DetailModulViewModel
import com.gas.questify.viewmodel.PenyediaViewModel
import com.gas.questify.viewmodel.StatusDetailModul
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import kotlin.math.roundToInt

private const val MAX_PREVIEW_RENDER_WIDTH_PX = 1440
private const val MAX_PREVIEW_RENDER_HEIGHT_PX = 2560
private const val MAX_PREVIEW_ZOOM = 3f
private const val DOUBLE_TAP_PREVIEW_ZOOM = 2f

private fun bukaFilePdf(context: Context, file: File): String? {
    return try {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
        null
    } catch (_: ActivityNotFoundException) {
        context.getString(R.string.detail_modul_error_no_pdf_app)
    } catch (_: IllegalArgumentException) {
        context.getString(R.string.detail_modul_error_fileprovider)
    } catch (_: Exception) {
        context.getString(R.string.detail_modul_error_open_pdf)
    }
}

@Composable
fun HalamanDetailModul(
    userRole: String,
    nidnDosenAktif: String,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToChallenge: ((Int) -> Unit)? = null,
    viewModel: DetailModulViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    var sudahPernahResume by remember { mutableStateOf(false) }

    val modulAktif = (uiState.status as? StatusDetailModul.Success)?.modul
    val isPemilik = userRole.equals("DOSEN", ignoreCase = true) &&
            nidnDosenAktif.isNotBlank() &&
            modulAktif?.nidn == nidnDosenAktif

    // Muat ulang detail bila kembali dari HalamanEditModul tanpa double-fetch di awal
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (sudahPernahResume) {
                    if (uiState.status is StatusDetailModul.Success) {
                        viewModel.muatDetail(isRefresh = true)
                    }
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

    LaunchedEffect(uiState.isHapusBerhasil) {
        if (uiState.isHapusBerhasil) {
            viewModel.resetStatusHapus()
            onNavigateBack()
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
                DetailModulTopBar(
                    canRefresh = modulAktif != null,
                    isRefreshing = uiState.isRefreshing,
                    showOwnerActions = isPemilik && modulAktif != null,
                    onNavigateBack = onNavigateBack,
                    onRefresh = { viewModel.muatDetail(isRefresh = true) },
                    onEdit = { modulAktif?.let { onNavigateToEdit(it.idModul) } },
                    onDelete = { viewModel.konfirmasiHapus(nidnDosenAktif) }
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
                    is StatusDetailModul.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(dimensionResource(R.dimen.spacing_md)),
                            contentAlignment = Alignment.Center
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

                    is StatusDetailModul.Error -> {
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

                    is StatusDetailModul.Success -> {
                        val modul = status.modul
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(dimensionResource(R.dimen.spacing_md)),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
                        ) {
                            // Kartu Header + Deskripsi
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
                                    Text(
                                        text = modul.judulModul,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colorResource(R.color.questify_text_primary)
                                    )

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(
                                            dimensionResource(R.dimen.spacing_sm)
                                        )
                                    ) {
                                        Surface(
                                            color = colorResource(R.color.questify_info_bg),
                                            shape = RoundedCornerShape(
                                                dimensionResource(R.dimen.corner_sm)
                                            ),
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
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = colorResource(R.color.questify_info_text),
                                                modifier = Modifier.padding(
                                                    horizontal = dimensionResource(R.dimen.badge_pad_h),
                                                    vertical = dimensionResource(R.dimen.badge_pad_v)
                                                )
                                            )
                                        }

                                        if (uiState.isTersimpanLuring) {
                                            Surface(
                                                color = colorResource(R.color.questify_success_bg),
                                                shape = RoundedCornerShape(
                                                    dimensionResource(R.dimen.corner_sm)
                                                ),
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
                                                        modifier = Modifier.size(
                                                            dimensionResource(R.dimen.icon_xs)
                                                        ),
                                                        tint = colorResource(R.color.questify_success_text)
                                                    )
                                                    Text(
                                                        text = stringResource(
                                                            R.string.modul_badge_offline_long
                                                        ),
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = colorResource(R.color.questify_success_text)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Text(
                                        text = stringResource(
                                            R.string.detail_modul_lecturer_format,
                                            modul.namaDosen ?: stringResource(R.string.common_empty_dash),
                                            modul.nidn
                                        ),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colorResource(R.color.questify_text_secondary)
                                    )

                                    HorizontalDivider(
                                        color = colorResource(R.color.questify_glass_border)
                                    )

                                    Text(
                                        text = stringResource(R.string.detail_modul_section_desc),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colorResource(R.color.questify_text_primary)
                                    )
                                    Text(
                                        text = modul.deskripsi,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colorResource(R.color.questify_text_secondary)
                                    )
                                }
                            }

                            // Kartu Aksi PDF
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
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.Description,
                                            contentDescription = null,
                                            tint = colorResource(R.color.questify_info_text)
                                        )
                                        Spacer(
                                            modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm))
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = modul.namaFile,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Medium,
                                                color = colorResource(R.color.questify_text_primary)
                                            )
                                            Text(
                                                text = stringResource(
                                                    if (uiState.isTersimpanLuring) {
                                                        R.string.detail_modul_offline_ready_desc
                                                    } else {
                                                        R.string.detail_modul_online_desc
                                                    }
                                                ),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colorResource(R.color.questify_text_secondary)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xs)))

                                    val localFile = uiState.localFile
                                    if (localFile != null) {
                                        Button(
                                            onClick = {
                                                val error = bukaFilePdf(context, localFile)
                                                if (error != null) {
                                                    scope.launch {
                                                        snackbarHostState.showSnackbar(error)
                                                    }
                                                }
                                            },
                                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = colorResource(R.color.questify_primary),
                                                contentColor = colorResource(R.color.questify_text_primary)
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(dimensionResource(R.dimen.button_height))
                                        ) {
                                            Text(
                                                text = stringResource(R.string.detail_modul_btn_open_pdf),
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }

                                        OutlinedButton(
                                            onClick = viewModel::bukaPreviewModul,
                                            enabled = !uiState.isLoadingPreview,
                                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                                            border = BorderStroke(
                                                dimensionResource(R.dimen.stroke_thin),
                                                colorResource(R.color.questify_glass_border)
                                            ),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                contentColor = colorResource(R.color.questify_text_primary),
                                                disabledContentColor = colorResource(R.color.questify_text_muted)
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(dimensionResource(R.dimen.button_height))
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Visibility,
                                                contentDescription = null,
                                                modifier = Modifier.size(dimensionResource(R.dimen.icon_sm))
                                            )
                                            Spacer(
                                                modifier = Modifier.width(
                                                    dimensionResource(R.dimen.spacing_sm)
                                                )
                                            )
                                            Text(
                                                text = stringResource(
                                                    R.string.detail_modul_btn_preview_in_app
                                                )
                                            )
                                        }

                                        OutlinedButton(
                                            onClick = viewModel::hapusFileLokal,
                                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                                            border = BorderStroke(
                                                dimensionResource(R.dimen.stroke_thin),
                                                colorResource(R.color.questify_error_border)
                                            ),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                contentColor = colorResource(R.color.questify_error_text)
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(dimensionResource(R.dimen.button_height))
                                        ) {
                                            Text(
                                                text = stringResource(
                                                    R.string.detail_modul_btn_delete_offline
                                                )
                                            )
                                        }
                                    } else {
                                        OutlinedButton(
                                            onClick = viewModel::bukaPreviewModul,
                                            enabled = !uiState.isLoadingPreview && !uiState.isDownloading,
                                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                                            border = BorderStroke(
                                                dimensionResource(R.dimen.stroke_thin),
                                                colorResource(R.color.questify_glass_border)
                                            ),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                contentColor = colorResource(R.color.questify_text_primary),
                                                disabledContentColor = colorResource(R.color.questify_text_muted)
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(dimensionResource(R.dimen.button_height))
                                        ) {
                                            if (uiState.isLoadingPreview) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(
                                                        dimensionResource(R.dimen.progress_inline_size)
                                                    ),
                                                    strokeWidth = dimensionResource(
                                                        R.dimen.progress_stroke_width
                                                    ),
                                                    color = colorResource(R.color.questify_info_text)
                                                )
                                                Spacer(
                                                    modifier = Modifier.width(
                                                        dimensionResource(R.dimen.spacing_sm)
                                                    )
                                                )
                                                Text(
                                                    text = stringResource(
                                                        R.string.detail_modul_btn_loading_preview
                                                    )
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Rounded.Visibility,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(
                                                        dimensionResource(R.dimen.icon_sm)
                                                    )
                                                )
                                                Spacer(
                                                    modifier = Modifier.width(
                                                        dimensionResource(R.dimen.spacing_sm)
                                                    )
                                                )
                                                Text(
                                                    text = stringResource(R.string.detail_modul_btn_preview)
                                                )
                                            }
                                        }

                                        Button(
                                            onClick = viewModel::unduhModul,
                                            enabled = !uiState.isDownloading,
                                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = colorResource(R.color.questify_primary),
                                                contentColor = colorResource(R.color.questify_text_primary),
                                                disabledContainerColor = colorResource(
                                                    R.color.questify_primary_disabled
                                                ),
                                                disabledContentColor = colorResource(
                                                    R.color.questify_text_secondary
                                                )
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(dimensionResource(R.dimen.button_height))
                                        ) {
                                            if (uiState.isDownloading) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(
                                                        dimensionResource(R.dimen.progress_inline_size)
                                                    ),
                                                    strokeWidth = dimensionResource(
                                                        R.dimen.progress_stroke_width
                                                    ),
                                                    color = colorResource(R.color.questify_text_primary)
                                                )
                                                Spacer(
                                                    modifier = Modifier.width(
                                                        dimensionResource(R.dimen.spacing_sm)
                                                    )
                                                )
                                                Text(
                                                    text = stringResource(
                                                        R.string.detail_modul_btn_downloading
                                                    ),
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Rounded.Download,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(
                                                        dimensionResource(R.dimen.icon_sm)
                                                    )
                                                )
                                                Spacer(
                                                    modifier = Modifier.width(
                                                        dimensionResource(R.dimen.spacing_sm)
                                                    )
                                                )
                                                Text(
                                                    text = stringResource(R.string.detail_modul_btn_download),
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (onNavigateToChallenge != null) {
                                OutlinedButton(
                                    onClick = { onNavigateToChallenge(modul.idModul) },
                                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                                    border = BorderStroke(
                                        dimensionResource(R.dimen.stroke_thin),
                                        colorResource(R.color.questify_info_border)
                                    ),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = colorResource(R.color.questify_info_text)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(dimensionResource(R.dimen.button_height))
                                ) {
                                    Text(
                                        text = stringResource(
                                            R.string.detail_modul_btn_view_challenges,
                                            modul.jumlahChallenge
                                        ),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (uiState.tampilkanDialogHapus && modulAktif != null) {
            AlertDialog(
                onDismissRequest = { if (!uiState.isDeleting) viewModel.batalHapus() },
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
                        text = stringResource(
                            R.string.modul_delete_message,
                            modulAktif.judulModul
                        )
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.eksekusiHapus(nidnDosenAktif) },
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

        val activePreviewFile = uiState.activePreviewFile
        if (uiState.tampilkanDialogPreview && modulAktif != null && activePreviewFile != null) {
            DialogPratinjauPdf(
                judulModul = modulAktif.judulModul,
                namaFile = modulAktif.namaFile,
                file = activePreviewFile,
                isTersimpanLuring = uiState.isTersimpanLuring,
                isDownloading = uiState.isDownloading,
                onUnduhModul = viewModel::unduhModul,
                onDismiss = viewModel::tutupPreviewModul
            )
        }
    }
}

@Composable
private fun DetailModulTopBar(
    canRefresh: Boolean,
    isRefreshing: Boolean,
    showOwnerActions: Boolean,
    onNavigateBack: () -> Unit,
    onRefresh: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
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
                text = stringResource(R.string.title_detail_modul),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colorResource(R.color.questify_text_primary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(R.string.detail_modul_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = colorResource(R.color.questify_text_secondary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (canRefresh) {
            IconButton(onClick = onRefresh, enabled = !isRefreshing) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = stringResource(R.string.common_refresh),
                    tint = colorResource(R.color.questify_text_primary)
                )
            }
        }
        if (showOwnerActions) {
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

@Composable
private fun DialogPratinjauPdf(
    judulModul: String,
    namaFile: String,
    file: File,
    isTersimpanLuring: Boolean,
    isDownloading: Boolean,
    onUnduhModul: () -> Unit,
    onDismiss: () -> Unit
) {
    val fileKey = Triple(file.absolutePath, file.length(), file.lastModified())

    var totalHalaman by remember(fileKey) { mutableIntStateOf(0) }
    var currentPageIndex by remember(fileKey) { mutableIntStateOf(0) }
    var pageBitmap by remember(fileKey) { mutableStateOf<ImageBitmap?>(null) }
    var isRenderingPage by remember(fileKey) { mutableStateOf(true) }
    var errorPesan by remember(fileKey) { mutableStateOf<String?>(null) }

    var scale by remember(fileKey) { mutableFloatStateOf(1f) }
    var offset by remember(fileKey) { mutableStateOf(Offset.Zero) }

    val errEmpty = stringResource(R.string.detail_modul_preview_error_empty)
    val errNoPages = stringResource(R.string.detail_modul_preview_error_no_pages)
    val errPassword = stringResource(R.string.detail_modul_preview_error_password)
    val errRender = stringResource(R.string.detail_modul_preview_error_render)

    LaunchedEffect(currentPageIndex) {
        scale = 1f
        offset = Offset.Zero
    }

    LaunchedEffect(fileKey) {
        errorPesan = null
        isRenderingPage = true

        var pfd: ParcelFileDescriptor? = null
        var renderer: PdfRenderer? = null
        try {
            withContext(Dispatchers.IO) {
                if (!file.exists() || file.length() <= 0L) {
                    throw IOException(errEmpty)
                }
                val openedPfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
                pfd = openedPfd
                val openedRenderer = PdfRenderer(openedPfd)
                renderer = openedRenderer
                if (openedRenderer.pageCount <= 0) {
                    throw IOException(errNoPages)
                }
                withContext(Dispatchers.Main) {
                    totalHalaman = openedRenderer.pageCount
                    if (currentPageIndex >= openedRenderer.pageCount) {
                        currentPageIndex = 0
                    }
                }

                snapshotFlow { currentPageIndex }
                    .distinctUntilChanged()
                    .collectLatest { index ->
                        val safeIndex = index.coerceIn(0, openedRenderer.pageCount - 1)
                        withContext(Dispatchers.Main) { isRenderingPage = true }
                        val page = openedRenderer.openPage(safeIndex)
                        val rendered = try {
                            val scaleByWidth =
                                MAX_PREVIEW_RENDER_WIDTH_PX.toFloat() / page.width.coerceAtLeast(1)
                            val scaleByHeight =
                                MAX_PREVIEW_RENDER_HEIGHT_PX.toFloat() / page.height.coerceAtLeast(1)
                            val renderScale = minOf(scaleByWidth, scaleByHeight, MAX_PREVIEW_ZOOM)
                            val targetW = (page.width * renderScale).roundToInt().coerceAtLeast(1)
                            val targetH = (page.height * renderScale).roundToInt().coerceAtLeast(1)
                            Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888).also { bmp ->
                                Canvas(bmp).drawColor(AndroidColor.WHITE)
                                page.render(
                                    bmp,
                                    null,
                                    null,
                                    PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY
                                )
                            }
                        } finally {
                            page.close()
                        }
                        withContext(Dispatchers.Main) {
                            pageBitmap = rendered.asImageBitmap()
                            isRenderingPage = false
                        }
                    }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: SecurityException) {
            errorPesan = errPassword
            isRenderingPage = false
        } catch (e: Exception) {
            errorPesan = e.message ?: errRender
            isRenderingPage = false
        } finally {
            withContext(NonCancellable + Dispatchers.IO) {
                runCatching { renderer?.close() }
                runCatching { pfd?.close() }
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(dimensionResource(R.dimen.spacing_sm)),
            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_lg)),
            color = colorResource(R.color.questify_dialog_surface),
            border = BorderStroke(
                dimensionResource(R.dimen.stroke_thin),
                colorResource(R.color.questify_glass_border)
            )
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = dimensionResource(R.dimen.spacing_md),
                            end = dimensionResource(R.dimen.spacing_sm),
                            top = dimensionResource(R.dimen.spacing_sm),
                            bottom = dimensionResource(R.dimen.spacing_sm)
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = judulModul,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colorResource(R.color.questify_text_primary),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = namaFile,
                            style = MaterialTheme.typography.bodySmall,
                            color = colorResource(R.color.questify_text_secondary),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.detail_modul_cd_close_preview),
                            tint = colorResource(R.color.questify_text_primary)
                        )
                    }
                }

                HorizontalDivider(color = colorResource(R.color.questify_glass_border))

                // Area render halaman PDF (mendukung pinch-to-zoom & ketuk 2x)
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(colorResource(R.color.questify_bg_top))
                        .clipToBounds()
                ) {
                    val containerMaxWidth = constraints.maxWidth.toFloat()
                    val containerMaxHeight = constraints.maxHeight.toFloat()

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(currentPageIndex) {
                                detectTapGestures(
                                    onDoubleTap = {
                                        if (scale > 1f) {
                                            scale = 1f
                                            offset = Offset.Zero
                                        } else {
                                            scale = DOUBLE_TAP_PREVIEW_ZOOM
                                        }
                                    }
                                )
                            }
                            .pointerInput(currentPageIndex, containerMaxWidth, containerMaxHeight) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    val newScale = (scale * zoom).coerceIn(1f, MAX_PREVIEW_ZOOM)
                                    if (newScale > 1f) {
                                        val maxX = (containerMaxWidth * (newScale - 1f)) / 2f
                                        val maxY = (containerMaxHeight * (newScale - 1f)) / 2f
                                        val nextOffset = offset + pan
                                        offset = Offset(
                                            x = nextOffset.x.coerceIn(-maxX, maxX),
                                            y = nextOffset.y.coerceIn(-maxY, maxY)
                                        )
                                    } else {
                                        offset = Offset.Zero
                                    }
                                    scale = newScale
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        val bitmap = pageBitmap
                        when {
                            errorPesan != null -> {
                                Text(
                                    text = errorPesan.orEmpty(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colorResource(R.color.questify_error_text),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(dimensionResource(R.dimen.spacing_lg))
                                )
                            }

                            bitmap != null -> {
                                Image(
                                    bitmap = bitmap,
                                    contentDescription = stringResource(
                                        R.string.detail_modul_preview_page_cd,
                                        currentPageIndex + 1,
                                        totalHalaman
                                    ),
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(dimensionResource(R.dimen.spacing_sm))
                                        .graphicsLayer(
                                            scaleX = scale,
                                            scaleY = scale,
                                            translationX = offset.x,
                                            translationY = offset.y
                                        )
                                )
                                if (isRenderingPage) {
                                    CircularProgressIndicator(
                                        color = colorResource(R.color.questify_primary)
                                    )
                                }
                            }

                            else -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(
                                        dimensionResource(R.dimen.spacing_sm)
                                    )
                                ) {
                                    CircularProgressIndicator(
                                        color = colorResource(R.color.questify_primary)
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.detail_modul_preview_preparing
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorResource(R.color.questify_text_secondary)
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = colorResource(R.color.questify_glass_border))

                // Footer navigasi halaman + tombol unduh luring
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = dimensionResource(R.dimen.spacing_md),
                            vertical = dimensionResource(R.dimen.spacing_sm)
                        ),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                ) {
                    if (totalHalaman > 0) {
                        val canPrev = currentPageIndex > 0 && !isRenderingPage
                        val canNext = currentPageIndex < totalHalaman - 1 && !isRenderingPage

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = { if (currentPageIndex > 0) currentPageIndex-- },
                                enabled = canPrev
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                    contentDescription = stringResource(
                                        R.string.detail_modul_cd_prev_page
                                    ),
                                    tint = colorResource(
                                        if (canPrev) R.color.questify_text_primary
                                        else R.color.questify_text_muted
                                    )
                                )
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = stringResource(
                                        R.string.detail_modul_preview_page_counter,
                                        currentPageIndex + 1,
                                        totalHalaman
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colorResource(R.color.questify_text_primary)
                                )
                                Text(
                                    text = stringResource(R.string.detail_modul_preview_zoom_hint),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colorResource(R.color.questify_text_muted)
                                )
                            }

                            IconButton(
                                onClick = {
                                    if (currentPageIndex < totalHalaman - 1) currentPageIndex++
                                },
                                enabled = canNext
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = stringResource(
                                        R.string.detail_modul_cd_next_page
                                    ),
                                    tint = colorResource(
                                        if (canNext) R.color.questify_text_primary
                                        else R.color.questify_text_muted
                                    )
                                )
                            }
                        }
                    }

                    if (isTersimpanLuring) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = colorResource(R.color.questify_success_bg),
                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                            border = BorderStroke(
                                dimensionResource(R.dimen.stroke_thin),
                                colorResource(R.color.questify_success_border)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = dimensionResource(R.dimen.spacing_sm)),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(dimensionResource(R.dimen.icon_sm)),
                                    tint = colorResource(R.color.questify_success_text)
                                )
                                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
                                Text(
                                    text = stringResource(R.string.modul_badge_offline_long),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colorResource(R.color.questify_success_text)
                                )
                            }
                        }
                    } else {
                        Button(
                            onClick = onUnduhModul,
                            enabled = !isDownloading,
                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorResource(R.color.questify_primary),
                                contentColor = colorResource(R.color.questify_text_primary),
                                disabledContainerColor = colorResource(
                                    R.color.questify_primary_disabled
                                ),
                                disabledContentColor = colorResource(R.color.questify_text_secondary)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(dimensionResource(R.dimen.button_height))
                        ) {
                            if (isDownloading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(
                                        dimensionResource(R.dimen.progress_inline_size)
                                    ),
                                    strokeWidth = dimensionResource(R.dimen.progress_stroke_width),
                                    color = colorResource(R.color.questify_text_primary)
                                )
                                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
                                Text(
                                    text = stringResource(R.string.detail_modul_btn_downloading),
                                    fontWeight = FontWeight.SemiBold
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = null,
                                    modifier = Modifier.size(dimensionResource(R.dimen.icon_sm))
                                )
                                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
                                Text(
                                    text = stringResource(R.string.detail_modul_btn_download_offline),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}