package com.gas.questify.view.dosen

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gas.questify.R
import com.gas.questify.view.QuestifyGradientBackground
import com.gas.questify.viewmodel.PenyediaViewModel
import com.gas.questify.viewmodel.dosen.EntryModulViewModel
import java.util.Locale

internal data class InfoFilePdf(
    val namaFile: String,
    val mimeType: String?,
    val ukuranBytes: Long?
)

internal fun bacaInfoFilePdf(context: Context, uri: Uri): InfoFilePdf {
    val resolver = context.contentResolver
    var displayName = context.getString(R.string.modul_default_filename)
    var fileSize: Long? = null

    resolver.query(
        uri,
        arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
        null,
        null,
        null
    )?.use { cursor ->
        if (cursor.moveToFirst()) {
            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIdx >= 0 && !cursor.isNull(nameIdx)) {
                cursor.getString(nameIdx)?.takeIf { it.isNotBlank() }?.let { displayName = it }
            }
            val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                fileSize = cursor.getLong(sizeIdx)
            }
        }
    }

    return InfoFilePdf(
        namaFile = displayName,
        mimeType = resolver.getType(uri),
        ukuranBytes = fileSize
    )
}

internal fun formatUkuranFile(bytes: Long): String {
    return when {
        bytes < 1024L -> "$bytes B"
        bytes < 1024L * 1024L -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
        else -> String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0))
    }
}

@Composable
fun HalamanEntryModul(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryModulViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val pemilihPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val info = bacaInfoFilePdf(context, uri)
            viewModel.onFilePdfDipilih(
                uri = uri,
                namaFile = info.namaFile,
                mimeType = info.mimeType,
                ukuranBytes = info.ukuranBytes
            )
        }
    }

    LaunchedEffect(uiState.pesanErrorApi) {
        val pesan = uiState.pesanErrorApi ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(pesan)
        viewModel.bersihkanPesanErrorApi()
    }

    LaunchedEffect(uiState.isSimpanBerhasil) {
        if (uiState.isSimpanBerhasil) {
            viewModel.resetStatusSimpan()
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
                ModulFormTopBar(
                    title = stringResource(R.string.title_entry_modul),
                    subtitle = stringResource(R.string.modul_form_entry_subtitle),
                    backEnabled = !uiState.isSubmitting,
                    onNavigateBack = onNavigateBack
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .imePadding()
                        .verticalScroll(rememberScrollState())
                        .padding(dimensionResource(R.dimen.spacing_md)),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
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
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
                        ) {
                            OutlinedTextField(
                                value = uiState.judulModul,
                                onValueChange = viewModel::onJudulModulChange,
                                label = { Text(stringResource(R.string.modul_form_label_judul)) },
                                placeholder = {
                                    Text(stringResource(R.string.modul_form_placeholder_judul))
                                },
                                isError = uiState.fieldError.judulModul != null,
                                supportingText = {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(
                                            dimensionResource(R.dimen.spacing_sm)
                                        )
                                    ) {
                                        Text(
                                            text = uiState.fieldError.judulModul.orEmpty(),
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = stringResource(
                                                R.string.modul_form_char_counter,
                                                uiState.judulModul.length,
                                                EntryModulViewModel.MAX_JUDUL_LENGTH
                                            )
                                        )
                                    }
                                },
                                singleLine = true,
                                enabled = !uiState.isSubmitting,
                                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                                colors = entryModulInputColors(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = uiState.deskripsi,
                                onValueChange = viewModel::onDeskripsiChange,
                                label = { Text(stringResource(R.string.modul_form_label_deskripsi)) },
                                placeholder = {
                                    Text(stringResource(R.string.modul_form_placeholder_deskripsi))
                                },
                                isError = uiState.fieldError.deskripsi != null,
                                supportingText = uiState.fieldError.deskripsi?.let { pesan ->
                                    { Text(pesan) }
                                },
                                minLines = 4,
                                enabled = !uiState.isSubmitting,
                                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                                colors = entryModulInputColors(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Column(
                                verticalArrangement = Arrangement.spacedBy(
                                    dimensionResource(R.dimen.spacing_sm)
                                )
                            ) {
                                Text(
                                    text = stringResource(R.string.modul_form_pdf_section_entry),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colorResource(R.color.questify_text_primary)
                                )

                                if (uiState.fileUri != null) {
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
                                                .padding(dimensionResource(R.dimen.spacing_md)),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Description,
                                                contentDescription = null,
                                                tint = colorResource(R.color.questify_info_text)
                                            )
                                            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = uiState.namaFileDipilih,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Medium,
                                                    color = colorResource(R.color.questify_text_primary),
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                uiState.ukuranFileDipilihBytes?.let { bytes ->
                                                    Text(
                                                        text = stringResource(
                                                            R.string.modul_form_pdf_size_preview,
                                                            formatUkuranFile(bytes)
                                                        ),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = colorResource(R.color.questify_text_secondary)
                                                    )
                                                }
                                            }
                                            IconButton(
                                                onClick = viewModel::hapusFileDipilih,
                                                enabled = !uiState.isSubmitting
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = stringResource(
                                                        R.string.modul_form_pdf_remove_cd
                                                    ),
                                                    tint = colorResource(R.color.questify_text_secondary)
                                                )
                                            }
                                        }
                                    }
                                }

                                OutlinedButton(
                                    onClick = { pemilihPdfLauncher.launch(arrayOf("application/pdf")) },
                                    enabled = !uiState.isSubmitting,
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
                                        imageVector = Icons.Rounded.UploadFile,
                                        contentDescription = null,
                                        modifier = Modifier.size(dimensionResource(R.dimen.icon_sm))
                                    )
                                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
                                    Text(
                                        text = stringResource(
                                            if (uiState.fileUri == null) {
                                                R.string.modul_form_pdf_choose
                                            } else {
                                                R.string.modul_form_pdf_change
                                            }
                                        )
                                    )
                                }

                                uiState.fieldError.filePdf?.let { pesan ->
                                    Text(
                                        text = pesan,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorResource(R.color.questify_error_text)
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = viewModel::simpan,
                        enabled = !uiState.isSubmitting,
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorResource(R.color.questify_primary),
                            contentColor = colorResource(R.color.questify_text_primary),
                            disabledContainerColor = colorResource(R.color.questify_primary_disabled),
                            disabledContentColor = colorResource(R.color.questify_text_secondary)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dimensionResource(R.dimen.button_height))
                    ) {
                        if (uiState.isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(dimensionResource(R.dimen.progress_inline_size)),
                                strokeWidth = dimensionResource(R.dimen.progress_stroke_width),
                                color = colorResource(R.color.questify_text_primary)
                            )
                            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
                            Text(
                                text = stringResource(R.string.modul_form_submitting_entry),
                                fontWeight = FontWeight.SemiBold
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.modul_form_submit_entry),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ModulFormTopBar(
    title: String,
    subtitle: String,
    backEnabled: Boolean,
    onNavigateBack: () -> Unit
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
        IconButton(onClick = onNavigateBack, enabled = backEnabled) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.common_back),
                tint = colorResource(
                    if (backEnabled) R.color.questify_text_primary
                    else R.color.questify_text_muted
                )
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colorResource(R.color.questify_text_primary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colorResource(R.color.questify_text_secondary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun entryModulInputColors(): TextFieldColors =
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
        focusedLabelColor = colorResource(R.color.questify_info_text),
        unfocusedLabelColor = colorResource(R.color.questify_text_secondary),
        disabledLabelColor = colorResource(R.color.questify_text_muted),
        errorLabelColor = colorResource(R.color.questify_error_text),
        focusedPlaceholderColor = colorResource(R.color.questify_text_muted),
        unfocusedPlaceholderColor = colorResource(R.color.questify_text_muted),
        focusedSupportingTextColor = colorResource(R.color.questify_text_muted),
        unfocusedSupportingTextColor = colorResource(R.color.questify_text_muted),
        errorSupportingTextColor = colorResource(R.color.questify_error_text),
        cursorColor = colorResource(R.color.questify_primary),
        errorCursorColor = colorResource(R.color.questify_error_border)
    )