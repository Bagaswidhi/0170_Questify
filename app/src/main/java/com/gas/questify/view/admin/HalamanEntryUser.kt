package com.gas.questify.view.admin

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gas.questify.viewmodel.PenyediaViewModel
import com.gas.questify.viewmodel.admin.EntryUserViewModel
import com.gas.questify.viewmodel.admin.KelolaUserViewModel

internal val DAFTAR_KELAS_ADMIN = ('A'..'Z').map { it.toString() }

internal fun labelNomorIndukUntukRole(role: String): String {
    return when (role.uppercase()) {
        "ADMIN" -> "NIP TU"
        "DOSEN" -> "NIDN"
        "MAHASISWA" -> "NIM"
        else -> "Nomor Induk"
    }
}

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
                value = if (selectedKelas.isNotBlank()) "Kelas $selectedKelas" else "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Kelas") },
                placeholder = { Text("Pilih kelas (A–Z)") },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Pilih kelas"
                    )
                },
                isError = error != null,
                enabled = enabled,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(enabled = enabled) { expanded = true }
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                DAFTAR_KELAS_ADMIN.forEach { huruf ->
                    DropdownMenuItem(
                        text = { Text("Kelas $huruf") },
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
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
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

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Tambah Pengguna") },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        enabled = !uiState.isSubmitting
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Peran Pengguna",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KelolaUserViewModel.LIST_ROLE_VALID.forEach { role ->
                        FilterChip(
                            selected = uiState.role.equals(role, ignoreCase = true),
                            onClick = { viewModel.onRoleChange(role) },
                            enabled = !uiState.isSubmitting,
                            label = { Text(role) }
                        )
                    }
                }
                uiState.fieldError.role?.let { pesan ->
                    Text(
                        text = pesan,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            OutlinedTextField(
                value = uiState.email,
                onValueChange = viewModel::onEmailChange,
                label = { Text("Email") },
                placeholder = { Text("contoh@questify.ac.id") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                isError = uiState.fieldError.email != null,
                supportingText = uiState.fieldError.email?.let { pesan ->
                    { Text(pesan) }
                },
                singleLine = true,
                enabled = !uiState.isSubmitting,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.password,
                onValueChange = viewModel::onPasswordChange,
                label = { Text("Password") },
                visualTransformation = if (tampilkanPassword) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    TextButton(onClick = { tampilkanPassword = !tampilkanPassword }) {
                        Text(if (tampilkanPassword) "Tutup" else "Lihat")
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                isError = uiState.fieldError.password != null,
                supportingText = {
                    Text(uiState.fieldError.password ?: "Minimal 6 karakter.")
                },
                singleLine = true,
                enabled = !uiState.isSubmitting,
                modifier = Modifier.fillMaxWidth()
            )

            when (uiState.role.uppercase()) {
                "ADMIN" -> {
                    OutlinedTextField(
                        value = uiState.nip,
                        onValueChange = viewModel::onNipChange,
                        label = { Text("NIP TU / Admin") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = uiState.fieldError.nip != null,
                        supportingText = {
                            Text(uiState.fieldError.nip ?: "Hanya angka, maks. 18 digit.")
                        },
                        singleLine = true,
                        enabled = !uiState.isSubmitting,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = uiState.namaTu,
                        onValueChange = viewModel::onNamaTuChange,
                        label = { Text("Nama TU / Admin") },
                        isError = uiState.fieldError.namaTu != null,
                        supportingText = uiState.fieldError.namaTu?.let { pesan ->
                            { Text(pesan) }
                        },
                        singleLine = true,
                        enabled = !uiState.isSubmitting,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                "DOSEN" -> {
                    OutlinedTextField(
                        value = uiState.nidn,
                        onValueChange = viewModel::onNidnChange,
                        label = { Text("NIDN") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = uiState.fieldError.nidn != null,
                        supportingText = {
                            Text(uiState.fieldError.nidn ?: "Hanya angka, maks. 10 digit.")
                        },
                        singleLine = true,
                        enabled = !uiState.isSubmitting,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = uiState.namaDosen,
                        onValueChange = viewModel::onNamaDosenChange,
                        label = { Text("Nama Dosen") },
                        isError = uiState.fieldError.namaDosen != null,
                        supportingText = uiState.fieldError.namaDosen?.let { pesan ->
                            { Text(pesan) }
                        },
                        singleLine = true,
                        enabled = !uiState.isSubmitting,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                "MAHASISWA" -> {
                    OutlinedTextField(
                        value = uiState.nim,
                        onValueChange = viewModel::onNimChange,
                        label = { Text("NIM") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = uiState.fieldError.nim != null,
                        supportingText = {
                            Text(uiState.fieldError.nim ?: "Hanya angka, maks. 15 digit.")
                        },
                        singleLine = true,
                        enabled = !uiState.isSubmitting,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = uiState.namaMhs,
                        onValueChange = viewModel::onNamaMhsChange,
                        label = { Text("Nama Mahasiswa") },
                        isError = uiState.fieldError.namaMhs != null,
                        supportingText = uiState.fieldError.namaMhs?.let { pesan ->
                            { Text(pesan) }
                        },
                        singleLine = true,
                        enabled = !uiState.isSubmitting,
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

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = viewModel::simpan,
                enabled = !uiState.isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                if (uiState.isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Menyimpan...")
                } else {
                    Text("Simpan Pengguna")
                }
            }
        }
    }
}