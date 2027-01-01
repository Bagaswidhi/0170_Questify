package com.gas.questify.view.admin

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gas.questify.R
import com.gas.questify.view.QuestifyGradientBackground
import com.gas.questify.viewmodel.PenyediaViewModel
import com.gas.questify.viewmodel.admin.EntryUserViewModel
import com.gas.questify.viewmodel.admin.KelolaUserViewModel

internal val DAFTAR_KELAS_ADMIN = ('A'..'F').map { it.toString() }

// Dipertahankan untuk pemanggil non-composable (mis. HalamanKelolaUser sebelum Gelombang 2)
internal fun labelNomorIndukUntukRole(role: String): String {
    return when (role.uppercase()) {
        "ADMIN" -> "NIP TU"
        "DOSEN" -> "NIDN"
        "MAHASISWA" -> "NIM"
        else -> "Nomor Induk"
    }
}

@StringRes
internal fun labelNomorIndukResUntukRole(role: String): Int {
    return when (role.uppercase()) {
        "ADMIN" -> R.string.admin_user_label_nip_short
        "DOSEN" -> R.string.admin_user_label_nidn_short
        "MAHASISWA" -> R.string.admin_user_label_nim_short
        else -> R.string.admin_user_label_nomor_induk_default
    }
}

@Composable
internal fun questifyAdminInputColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = colorResource(R.color.questify_text_primary),
    unfocusedTextColor = colorResource(R.color.questify_text_primary),
    disabledTextColor = colorResource(R.color.questify_text_muted),
    focusedContainerColor = colorResource(R.color.questify_input_bg),
    unfocusedContainerColor = colorResource(R.color.questify_input_bg),
    disabledContainerColor = colorResource(R.color.questify_input_bg).copy(alpha = 0.5f),
    errorContainerColor = colorResource(R.color.questify_error_bg),
    focusedBorderColor = colorResource(R.color.questify_primary),
    unfocusedBorderColor = colorResource(R.color.questify_glass_border),
    disabledBorderColor = colorResource(R.color.questify_glass_border).copy(alpha = 0.5f),
    errorBorderColor = colorResource(R.color.questify_error_border),
    focusedLabelColor = colorResource(R.color.questify_text_primary),
    unfocusedLabelColor = colorResource(R.color.questify_text_secondary),
    disabledLabelColor = colorResource(R.color.questify_text_muted),
    errorLabelColor = colorResource(R.color.questify_error_text),
    focusedPlaceholderColor = colorResource(R.color.questify_text_muted),
    unfocusedPlaceholderColor = colorResource(R.color.questify_text_muted),
    focusedLeadingIconColor = colorResource(R.color.questify_text_primary),
    unfocusedLeadingIconColor = colorResource(R.color.questify_text_secondary),
    focusedTrailingIconColor = colorResource(R.color.questify_text_primary),
    unfocusedTrailingIconColor = colorResource(R.color.questify_text_secondary),
    focusedSupportingTextColor = colorResource(R.color.questify_text_muted),
    unfocusedSupportingTextColor = colorResource(R.color.questify_text_muted),
    errorSupportingTextColor = colorResource(R.color.questify_error_text),
    cursorColor = colorResource(R.color.questify_text_primary)
)

@Composable
internal fun DropdownKelas(
    selectedKelas: String,
    onKelasChange: (String) -> Unit,
    error: String?,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = if (selectedKelas.isNotBlank()) {
                    stringResource(R.string.admin_user_kelas_item, selectedKelas)
                } else {
                    ""
                },
                onValueChange = {},
                readOnly = true,
                label = { Text(text = stringResource(R.string.admin_user_label_kelas)) },
                placeholder = { Text(text = stringResource(R.string.admin_user_placeholder_kelas)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.School,
                        contentDescription = null
                    )
                },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.ArrowDropDown,
                        contentDescription = stringResource(R.string.admin_user_cd_pick_kelas)
                    )
                },
                isError = error != null,
                enabled = enabled,
                singleLine = true,
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                colors = questifyAdminInputColors(),
                modifier = Modifier.fillMaxWidth()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(enabled = enabled) { expanded = true }
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(colorResource(R.color.questify_dialog_surface))
            ) {
                DAFTAR_KELAS_ADMIN.forEach { huruf ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.admin_user_kelas_item, huruf),
                                fontWeight = if (huruf == selectedKelas) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        colors = MenuDefaults.itemColors(
                            textColor = if (huruf == selectedKelas) {
                                colorResource(R.color.questify_primary)
                            } else {
                                colorResource(R.color.questify_text_primary)
                            }
                        ),
                        onClick = {
                            onKelasChange(huruf)
                            expanded = false
                        }
                    )
                }
            }
        }
        if (error != null) {
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = colorResource(R.color.questify_error_text),
                modifier = Modifier.padding(
                    start = dimensionResource(R.dimen.spacing_md),
                    top = dimensionResource(R.dimen.spacing_xs)
                )
            )
        }
    }
}

@Composable
internal fun PemilihRoleAdminPills(
    selectedRole: String,
    enabled: Boolean,
    error: String?,
    onSelectRole: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))) {
        Text(
            text = stringResource(R.string.admin_user_label_peran_pengguna),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = colorResource(R.color.questify_text_primary)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
        ) {
            KelolaUserViewModel.LIST_ROLE_VALID.forEach { role ->
                val isSelected = selectedRole.equals(role, ignoreCase = true)
                val accent = when (role.uppercase()) {
                    "ADMIN" -> colorResource(R.color.questify_badge_admin)
                    "DOSEN" -> colorResource(R.color.questify_badge_dosen)
                    else -> colorResource(R.color.questify_badge_mhs)
                }
                Surface(
                    onClick = { onSelectRole(role) },
                    enabled = enabled,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                    color = if (isSelected) {
                        accent.copy(alpha = 0.24f)
                    } else {
                        colorResource(R.color.questify_chip_bg)
                    },
                    border = BorderStroke(
                        width = dimensionResource(R.dimen.stroke_thin),
                        color = if (isSelected) {
                            accent.copy(alpha = 0.85f)
                        } else {
                            colorResource(R.color.questify_glass_border)
                        }
                    )
                ) {
                    Box(
                        modifier = Modifier.padding(
                            horizontal = dimensionResource(R.dimen.spacing_xs),
                            vertical = dimensionResource(R.dimen.spacing_sm) + dimensionResource(R.dimen.spacing_xxs)
                        ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = role,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) {
                                colorResource(R.color.questify_text_primary)
                            } else {
                                colorResource(R.color.questify_text_secondary)
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
        error?.let { pesan ->
            Text(
                text = pesan,
                style = MaterialTheme.typography.bodySmall,
                color = colorResource(R.color.questify_error_text)
            )
        }
    }
}

@Composable
fun HalamanEntryUser(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryUserViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var tampilkanPassword by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.pesanErrorApi) {
        uiState.pesanErrorApi?.let { pesan ->
            snackbarHostState.showSnackbar(pesan)
            viewModel.bersihkanPesanErrorApi()
        }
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
                    IconButton(
                        onClick = onNavigateBack,
                        enabled = !uiState.isSubmitting
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = colorResource(R.color.questify_text_primary)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.title_entry_user),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colorResource(R.color.questify_text_primary),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.admin_user_entry_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = colorResource(R.color.questify_text_secondary),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .imePadding()
                        .padding(dimensionResource(R.dimen.spacing_md)),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
                ) {
                    // Kartu pilih role
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_lg)),
                        color = colorResource(R.color.questify_glass_surface),
                        border = BorderStroke(
                            width = dimensionResource(R.dimen.stroke_thin),
                            color = colorResource(R.color.questify_glass_border)
                        )
                    ) {
                        Box(modifier = Modifier.padding(dimensionResource(R.dimen.spacing_md))) {
                            PemilihRoleAdminPills(
                                selectedRole = uiState.role,
                                enabled = !uiState.isSubmitting,
                                error = uiState.fieldError.role,
                                onSelectRole = viewModel::onRoleChange
                            )
                        }
                    }

                    // Kartu kredensial login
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
                                text = stringResource(R.string.admin_user_form_section_credential),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colorResource(R.color.questify_text_primary)
                            )

                            OutlinedTextField(
                                value = uiState.email,
                                onValueChange = viewModel::onEmailChange,
                                label = { Text(text = stringResource(R.string.label_email)) },
                                placeholder = { Text(text = stringResource(R.string.admin_user_placeholder_email)) },
                                leadingIcon = {
                                    Icon(imageVector = Icons.Rounded.Email, contentDescription = null)
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                isError = uiState.fieldError.email != null,
                                supportingText = uiState.fieldError.email?.let { pesan ->
                                    { Text(pesan) }
                                },
                                singleLine = true,
                                enabled = !uiState.isSubmitting,
                                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                                colors = questifyAdminInputColors(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = uiState.password,
                                onValueChange = viewModel::onPasswordChange,
                                label = { Text(text = stringResource(R.string.label_password)) },
                                leadingIcon = {
                                    Icon(imageVector = Icons.Rounded.Lock, contentDescription = null)
                                },
                                visualTransformation = if (tampilkanPassword) {
                                    VisualTransformation.None
                                } else {
                                    PasswordVisualTransformation()
                                },
                                trailingIcon = {
                                    IconButton(onClick = { tampilkanPassword = !tampilkanPassword }) {
                                        Icon(
                                            imageVector = if (tampilkanPassword) {
                                                Icons.Rounded.VisibilityOff
                                            } else {
                                                Icons.Rounded.Visibility
                                            },
                                            contentDescription = stringResource(R.string.cd_toggle_password)
                                        )
                                    }
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                isError = uiState.fieldError.password != null,
                                supportingText = {
                                    Text(
                                        text = uiState.fieldError.password
                                            ?: stringResource(R.string.admin_user_password_helper)
                                    )
                                },
                                singleLine = true,
                                enabled = !uiState.isSubmitting,
                                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                                colors = questifyAdminInputColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // Kartu data profil sesuai peran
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
                                text = stringResource(R.string.admin_user_form_section_profile),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colorResource(R.color.questify_text_primary)
                            )

                            when (uiState.role.uppercase()) {
                                "ADMIN" -> {
                                    OutlinedTextField(
                                        value = uiState.nip,
                                        onValueChange = viewModel::onNipChange,
                                        label = { Text(text = stringResource(R.string.admin_user_label_nip)) },
                                        leadingIcon = {
                                            Icon(imageVector = Icons.Rounded.Badge, contentDescription = null)
                                        },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        isError = uiState.fieldError.nip != null,
                                        supportingText = {
                                            Text(
                                                text = uiState.fieldError.nip
                                                    ?: stringResource(R.string.admin_user_nip_helper)
                                            )
                                        },
                                        singleLine = true,
                                        enabled = !uiState.isSubmitting,
                                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                                        colors = questifyAdminInputColors(),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    OutlinedTextField(
                                        value = uiState.namaTu,
                                        onValueChange = viewModel::onNamaTuChange,
                                        label = { Text(text = stringResource(R.string.admin_user_label_nama_tu)) },
                                        leadingIcon = {
                                            Icon(imageVector = Icons.Rounded.Person, contentDescription = null)
                                        },
                                        isError = uiState.fieldError.namaTu != null,
                                        supportingText = uiState.fieldError.namaTu?.let { pesan ->
                                            { Text(pesan) }
                                        },
                                        singleLine = true,
                                        enabled = !uiState.isSubmitting,
                                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                                        colors = questifyAdminInputColors(),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                "DOSEN" -> {
                                    OutlinedTextField(
                                        value = uiState.nidn,
                                        onValueChange = viewModel::onNidnChange,
                                        label = { Text(text = stringResource(R.string.admin_user_label_nidn)) },
                                        leadingIcon = {
                                            Icon(imageVector = Icons.Rounded.Badge, contentDescription = null)
                                        },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        isError = uiState.fieldError.nidn != null,
                                        supportingText = {
                                            Text(
                                                text = uiState.fieldError.nidn
                                                    ?: stringResource(R.string.admin_user_nidn_helper)
                                            )
                                        },
                                        singleLine = true,
                                        enabled = !uiState.isSubmitting,
                                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                                        colors = questifyAdminInputColors(),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    OutlinedTextField(
                                        value = uiState.namaDosen,
                                        onValueChange = viewModel::onNamaDosenChange,
                                        label = { Text(text = stringResource(R.string.admin_user_label_nama_dosen)) },
                                        leadingIcon = {
                                            Icon(imageVector = Icons.Rounded.Person, contentDescription = null)
                                        },
                                        isError = uiState.fieldError.namaDosen != null,
                                        supportingText = uiState.fieldError.namaDosen?.let { pesan ->
                                            { Text(pesan) }
                                        },
                                        singleLine = true,
                                        enabled = !uiState.isSubmitting,
                                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                                        colors = questifyAdminInputColors(),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                "MAHASISWA" -> {
                                    OutlinedTextField(
                                        value = uiState.nim,
                                        onValueChange = viewModel::onNimChange,
                                        label = { Text(text = stringResource(R.string.admin_user_label_nim)) },
                                        leadingIcon = {
                                            Icon(imageVector = Icons.Rounded.Badge, contentDescription = null)
                                        },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        isError = uiState.fieldError.nim != null,
                                        supportingText = {
                                            Text(
                                                text = uiState.fieldError.nim
                                                    ?: stringResource(R.string.admin_user_nim_helper)
                                            )
                                        },
                                        singleLine = true,
                                        enabled = !uiState.isSubmitting,
                                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                                        colors = questifyAdminInputColors(),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    OutlinedTextField(
                                        value = uiState.namaMhs,
                                        onValueChange = viewModel::onNamaMhsChange,
                                        label = { Text(text = stringResource(R.string.admin_user_label_nama_mhs)) },
                                        leadingIcon = {
                                            Icon(imageVector = Icons.Rounded.Person, contentDescription = null)
                                        },
                                        isError = uiState.fieldError.namaMhs != null,
                                        supportingText = uiState.fieldError.namaMhs?.let { pesan ->
                                            { Text(pesan) }
                                        },
                                        singleLine = true,
                                        enabled = !uiState.isSubmitting,
                                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                                        colors = questifyAdminInputColors(),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    DropdownKelas(
                                        selectedKelas = uiState.kelas,
                                        onKelasChange = viewModel::onKelasChange,
                                        error = uiState.fieldError.kelas,
                                        enabled = !uiState.isSubmitting,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = viewModel::simpan,
                        enabled = !uiState.isSubmitting,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dimensionResource(R.dimen.button_height)),
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_md)),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorResource(R.color.questify_primary),
                            contentColor = colorResource(R.color.questify_text_primary),
                            disabledContainerColor = colorResource(R.color.questify_primary_disabled),
                            disabledContentColor = colorResource(R.color.questify_text_secondary)
                        )
                    ) {
                        if (uiState.isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(dimensionResource(R.dimen.progress_inline_size)),
                                strokeWidth = dimensionResource(R.dimen.progress_stroke_width),
                                color = colorResource(R.color.questify_text_primary)
                            )
                            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
                            Text(text = stringResource(R.string.admin_user_saving))
                        } else {
                            Text(
                                text = stringResource(R.string.admin_user_btn_save),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_sm)))
                }
            }
        }
    }
}