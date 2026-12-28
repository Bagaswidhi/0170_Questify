package com.gas.questify.view.admin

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gas.questify.modeldata.DataUser
import com.gas.questify.viewmodel.PenyediaViewModel
import com.gas.questify.viewmodel.admin.AnalitikAdminViewModel
import com.gas.questify.viewmodel.admin.RingkasanStatistikUser
import com.gas.questify.viewmodel.admin.StatusAnalitikAdmin

private val DAFTAR_ROLE_FILTER = listOf("ADMIN", "DOSEN", "MAHASISWA")

@OptIn(ExperimentalMaterial3Api::class)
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

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Analitik Pengguna") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.muatAnalitik(isRefresh = true) }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Muat ulang"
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
        ) {
            if (uiState.isRefreshing) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            when (val status = uiState.status) {
                is StatusAnalitikAdmin.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                is StatusAnalitikAdmin.Error -> {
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
                            Button(onClick = { viewModel.muatAnalitik() }) {
                                Text("Coba Lagi")
                            }
                        }
                    }
                }

                is StatusAnalitikAdmin.Empty -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Belum ada data pengguna di sistem.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                is StatusAnalitikAdmin.Success -> {
                    val adaFilterAktif = uiState.searchQuery.isNotBlank() ||
                            uiState.selectedRole != null ||
                            uiState.selectedKelas != null

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            GridRingkasanUser(ringkasan = status.ringkasan)
                        }

                        item {
                            KartuDistribusiBatang(
                                judul = "Komposisi Peran",
                                data = status.ringkasan.distribusiRole,
                                totalAcuan = status.ringkasan.totalPengguna.coerceAtLeast(1)
                            )
                        }

                        if (status.ringkasan.distribusiKelasMahasiswa.isNotEmpty()) {
                            item {
                                val maxKelas = status.ringkasan.distribusiKelasMahasiswa.values
                                    .maxOrNull()
                                    ?.coerceAtLeast(1) ?: 1
                                KartuDistribusiBatang(
                                    judul = "Sebaran Mahasiswa per Kelas",
                                    data = status.ringkasan.distribusiKelasMahasiswa.mapKeys { "Kelas ${it.key}" },
                                    totalAcuan = maxKelas
                                )
                            }
                        }

                        item {
                            KartuPenggunaTerbaru(
                                daftar = status.ringkasan.penggunaTerbaru,
                                onUserClick = onUserClick
                            )
                        }

                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Daftar Pengguna (${status.penggunaTersaring.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (adaFilterAktif) {
                                    TextButton(onClick = viewModel::resetFilter) {
                                        Text("Reset Filter")
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = uiState.searchQuery,
                                onValueChange = viewModel::onSearchQueryChange,
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Cari nama, email, atau nomor induk...") },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                trailingIcon = {
                                    if (uiState.searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                            Icon(Icons.Default.Close, contentDescription = "Hapus pencarian")
                                        }
                                    }
                                },
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item {
                                    FilterChip(
                                        selected = uiState.selectedRole == null,
                                        onClick = { viewModel.onRoleFilterChange(null) },
                                        label = { Text("Semua Peran") }
                                    )
                                }
                                items(DAFTAR_ROLE_FILTER) { role ->
                                    FilterChip(
                                        selected = uiState.selectedRole == role,
                                        onClick = {
                                            viewModel.onRoleFilterChange(
                                                if (uiState.selectedRole == role) null else role
                                            )
                                        },
                                        label = { Text(role) }
                                    )
                                }
                            }

                            val tampilkanFilterKelas =
                                (uiState.selectedRole == null || uiState.selectedRole == "MAHASISWA") &&
                                        status.kelasTersedia.isNotEmpty()
                            if (tampilkanFilterKelas) {
                                Spacer(modifier = Modifier.height(4.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    item {
                                        FilterChip(
                                            selected = uiState.selectedKelas == null,
                                            onClick = { viewModel.onKelasFilterChange(null) },
                                            label = { Text("Semua Kelas") }
                                        )
                                    }
                                    items(status.kelasTersedia) { kelas ->
                                        FilterChip(
                                            selected = uiState.selectedKelas == kelas,
                                            onClick = {
                                                viewModel.onKelasFilterChange(
                                                    if (uiState.selectedKelas == kelas) null else kelas
                                                )
                                            },
                                            label = { Text("Kelas $kelas") }
                                        )
                                    }
                                }
                            }
                        }

                        if (status.penggunaTersaring.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Tidak ada pengguna yang sesuai dengan filter.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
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

@Composable
private fun GridRingkasanUser(ringkasan: RingkasanStatistikUser) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            KartuAngkaRingkasan(
                label = "Total Pengguna",
                nilai = ringkasan.totalPengguna,
                modifier = Modifier.weight(1f),
                utama = true
            )
            KartuAngkaRingkasan(
                label = "Admin",
                nilai = ringkasan.totalAdmin,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            KartuAngkaRingkasan(
                label = "Dosen",
                nilai = ringkasan.totalDosen,
                modifier = Modifier.weight(1f)
            )
            KartuAngkaRingkasan(
                label = "Mahasiswa",
                nilai = ringkasan.totalMahasiswa,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun KartuAngkaRingkasan(
    label: String,
    nilai: Int,
    modifier: Modifier = Modifier,
    utama: Boolean = false
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = if (utama) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (utama) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = nilai.toString(),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = if (utama) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}

@Composable
private fun KartuDistribusiBatang(
    judul: String,
    data: Map<String, Int>,
    totalAcuan: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = judul,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            data.forEach { (label, jumlah) ->
                val rasio = (jumlah.toFloat() / totalAcuan.toFloat()).coerceIn(0f, 1f)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = label, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = jumlah.toString(),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        if (rasio > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(rasio)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(MaterialTheme.colorScheme.primary)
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
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Akun Terbaru",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            daftar.forEachIndexed { index, user ->
                if (index > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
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
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = user.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    BadgeRole(role = user.role)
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
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = user.namaLengkap?.takeIf { it.isNotBlank() } ?: user.email,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = user.email,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val infoTambahan = buildString {
                    if (!user.nomorInduk.isNullOrBlank()) append(user.nomorInduk)
                    if (!user.kelas.isNullOrBlank()) {
                        if (isNotEmpty()) append("  •  ")
                        append("Kelas ${user.kelas}")
                    }
                }
                if (infoTambahan.isNotEmpty()) {
                    Text(
                        text = infoTambahan,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            BadgeRole(role = user.role)
        }
    }
}

@Composable
private fun BadgeRole(role: String) {
    val (bg, fg) = when (role.uppercase()) {
        "ADMIN" -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
        "DOSEN" -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
    }
    Surface(color = bg, shape = MaterialTheme.shapes.small) {
        Text(
            text = role.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}