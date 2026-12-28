package com.gas.questify.view.admin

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
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gas.questify.viewmodel.PenyediaViewModel
import com.gas.questify.viewmodel.admin.EditUserViewModel
import com.gas.questify.viewmodel.admin.KelolaUserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanEditUser(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditUserViewModel = viewModel(factory = PenyediaViewModel.Factory)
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
                title = { Text("Edit Pengguna") },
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
        when {
            uiState.isLoadingData -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            uiState.loadError != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = uiState.loadError.orEmpty(),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = viewModel::muatDetailUser) {
                            Text("Coba Lagi")
                        }
                    }
                }
            }

            else -> {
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

                    if (uiState.isRoleBerubah) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Peran akan diubah dari ${uiState.roleAwal} menjadi ${uiState.role}. " +
                                            "Lengkapi data profil sesuai peran baru.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = uiState.email,
                        onValueChange = viewModel::onEmailChange,
                        label = { Text("Email") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        isError = uiState.fieldError.email != null,
                        supportingText = uiState.fieldError.email?.let { pesan ->
                            { Text(pesan) }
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

                    OutlinedTextField(
                        value = uiState.password,
                        onValueChange = viewModel::onPasswordChange,
                        label = { Text("Password Baru (Opsional)") },
                        placeholder = { Text("Kosongkan jika tidak ingin mengganti password") },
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
                            Text(
                                uiState.fieldError.password
                                    ?: "Biarkan kosong bila tetap memakai password lama (min. 6 karakter jika diisi)."
                            )
                        },
                        singleLine = true,
                        enabled = !uiState.isSubmitting,
                        modifier = Modifier.fillMaxWidth()
                    )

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
                            Text("Simpan Perubahan")
                        }
                    }
                }
            }
        }
    }
}