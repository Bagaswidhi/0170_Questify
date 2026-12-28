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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gas.questify.viewmodel.PenyediaViewModel
import com.gas.questify.viewmodel.admin.DetailUserViewModel
import com.gas.questify.viewmodel.admin.StatusDetailUser

@OptIn(ExperimentalMaterial3Api::class)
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
        AlertDialog(
            onDismissRequest = { if (!uiState.isDeleting) viewModel.batalHapus() },
            title = { Text("Hapus Pengguna") },
            text = {
                Text(
                    "Apakah Anda yakin ingin menghapus akun " +
                            "\"${userAktif.namaLengkap?.takeIf { it.isNotBlank() } ?: userAktif.email}\"?"
                )
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.eksekusiHapus(idAkunAktif) },
                    enabled = !uiState.isDeleting,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    if (uiState.isDeleting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onError
                        )
                    } else {
                        Text("Hapus")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = viewModel::batalHapus,
                    enabled = !uiState.isDeleting
                ) {
                    Text("Batal")
                }
            }
        )
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Detail Pengguna") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                actions = {
                    if (userAktif != null) {
                        IconButton(onClick = { viewModel.muatDetail(isRefresh = true) }) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Muat ulang"
                            )
                        }
                        IconButton(onClick = { onNavigateToEdit(userAktif.idAkun) }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit pengguna"
                            )
                        }
                        IconButton(
                            onClick = { viewModel.konfirmasiHapus(idAkunAktif) },
                            enabled = !isAkunSendiri
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Hapus pengguna",
                                tint = if (isAkunSendiri) {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                                } else {
                                    MaterialTheme.colorScheme.error
                                }
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.isRefreshing) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            when (val status = uiState.status) {
                is StatusDetailUser.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                is StatusDetailUser.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = status.pesan,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(onClick = { viewModel.muatDetail() }) {
                                Text("Coba Lagi")
                            }
                        }
                    }
                }

                is StatusDetailUser.Success -> {
                    val user = status.user
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccountCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(56.dp),
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = user.namaLengkap?.takeIf { it.isNotBlank() } ?: user.email,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    BadgeRoleUser(role = user.role)
                                }
                            }
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Informasi Akun",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                HorizontalDivider()
                                BarisInfoDetailUser(label = "ID Akun", nilai = "#${user.idAkun}")
                                BarisInfoDetailUser(
                                    label = "Nama Lengkap",
                                    nilai = user.namaLengkap?.takeIf { it.isNotBlank() } ?: "-"
                                )
                                BarisInfoDetailUser(label = "Email", nilai = user.email)
                                BarisInfoDetailUser(label = "Peran", nilai = user.role.uppercase())
                                BarisInfoDetailUser(
                                    label = labelNomorIndukUntukRole(user.role),
                                    nilai = user.nomorInduk?.takeIf { it.isNotBlank() } ?: "-"
                                )
                                if (user.role.equals("MAHASISWA", ignoreCase = true)) {
                                    BarisInfoDetailUser(
                                        label = "Kelas",
                                        nilai = user.kelas?.takeIf { it.isNotBlank() } ?: "-"
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = { onNavigateToEdit(user.idAkun) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Edit Pengguna")
                        }

                        OutlinedButton(
                            onClick = { viewModel.konfirmasiHapus(idAkunAktif) },
                            enabled = !isAkunSendiri,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Hapus Pengguna")
                        }

                        if (isAkunSendiri) {
                            Text(
                                text = "Anda tidak dapat menghapus akun Anda sendiri yang sedang aktif digunakan.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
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
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = nilai,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )
    }
}