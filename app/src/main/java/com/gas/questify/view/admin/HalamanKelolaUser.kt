package com.gas.questify.view.admin

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gas.questify.modeldata.DataUser
import com.gas.questify.modeldata.DetailErrorImportUser
import com.gas.questify.modeldata.HasilImportUserCsv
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

@OptIn(ExperimentalMaterial3Api::class)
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
                viewModel.tampilkanFeedback(
                    error.message ?: "Gagal membaca file CSV yang dipilih."
                )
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
            viewModel.tampilkanFeedback("Template CSV berhasil disimpan.")
        }.onFailure { error ->
            viewModel.tampilkanFeedback(
                error.message ?: "Gagal menyimpan template CSV."
            )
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
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Mengimpor Pengguna") },
            text = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp))
                    Text("Sedang memproses dan memvalidasi file CSV…")
                }
            },
            confirmButton = {}
        )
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
        AlertDialog(
            onDismissRequest = { if (!uiState.isDeleting) viewModel.batalHapusUser() },
            title = { Text("Hapus Pengguna") },
            text = {
                Text(
                    "Apakah Anda yakin ingin menghapus akun " +
                            "\"${user.namaLengkap?.takeIf { it.isNotBlank() } ?: user.email}\"?"
                )
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.eksekusiHapusUser(idAkunAktif) },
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
                    onClick = viewModel::batalHapusUser,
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
                title = { Text("Kelola Pengguna") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.muatDaftarUser() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Muat ulang"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (!uiState.isImportingCsv) tampilkanPilihanTambah = true
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah pengguna")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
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

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = uiState.selectedRole == null,
                        onClick = { viewModel.onRoleFilterChange(null) },
                        label = { Text("Semua Peran") }
                    )
                }
                items(KelolaUserViewModel.LIST_ROLE_VALID) { role ->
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

            Spacer(modifier = Modifier.height(6.dp))

            when (val status = uiState.status) {
                is StatusKelolaUser.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                is StatusKelolaUser.Error -> {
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
                            Button(onClick = { viewModel.muatDaftarUser() }) {
                                Text("Coba Lagi")
                            }
                        }
                    }
                }

                is StatusKelolaUser.Empty -> {
                    val adaFilter = uiState.searchQuery.isNotBlank() || uiState.selectedRole != null
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (adaFilter) {
                                    "Tidak ada pengguna yang sesuai dengan filter."
                                } else {
                                    "Belum ada pengguna. Tekan tombol + untuk menambahkan."
                                },
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (adaFilter) {
                                Spacer(modifier = Modifier.height(8.dp))
                                TextButton(onClick = viewModel::resetFilter) {
                                    Text("Reset Filter")
                                }
                            }
                        }
                    }
                }

                is StatusKelolaUser.Success -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 4.dp,
                            bottom = 88.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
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
}

@Composable
private fun DialogPilihanTambahPengguna(
    onDismiss: () -> Unit,
    onPilihManual: () -> Unit,
    onPilihCsv: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Pengguna") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Pilih metode penambahan akun pengguna:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OpsiTambahUserCard(
                    ikon = Icons.Default.Person,
                    judul = "Tambah Manual",
                    deskripsi = "Input satu akun ADMIN, DOSEN, atau MAHASISWA lewat formulir.",
                    onClick = onPilihManual
                )
                OpsiTambahUserCard(
                    ikon = Icons.AutoMirrored.Filled.List,
                    judul = "Import dari File CSV",
                    deskripsi = "Tambahkan banyak pengguna sekaligus dari berkas .csv.",
                    onClick = onPilihCsv
                )
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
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
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(
                    imageVector = ikon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(8.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = judul,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = deskripsi,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
        title = { Text("Import Pengguna dari CSV") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Gunakan baris header wajib berikut (pemisah koma atau titik koma):",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = "role,email,password,nomor_induk,nama_lengkap,kelas",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "• Password awal wajib diisi pada file CSV.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "• Kolom role: ADMIN, DOSEN, atau MAHASISWA.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "• Kolom kelas wajib untuk MAHASISWA (kosongkan untuk ADMIN/DOSEN).",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "• Baris error atau duplikat hanya menggagalkan baris tersebut.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                OutlinedButton(
                    onClick = onUnduhTemplate,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Unduh Template CSV")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        },
        confirmButton = {
            Button(onClick = onPilihFile) {
                Text("Pilih File CSV")
            }
        }
    )
}

@Composable
private fun DialogHasilImportCsvUser(
    hasil: HasilImportUserCsv,
    pesanServer: String?,
    onDismiss: () -> Unit
) {
    val adaError = hasil.gagal > 0 || hasil.errors.isNotEmpty()
    val (judul, ikon, warnaAksen) = when {
        hasil.totalBaris == 0 -> Triple(
            "File CSV Kosong",
            Icons.Default.Info,
            MaterialTheme.colorScheme.primary
        )
        hasil.berhasil > 0 && !adaError -> Triple(
            "Import CSV Berhasil",
            Icons.Default.CheckCircle,
            MaterialTheme.colorScheme.primary
        )
        hasil.berhasil > 0 && adaError -> Triple(
            "Import Selesai dengan Peringatan",
            Icons.Default.Warning,
            MaterialTheme.colorScheme.tertiary
        )
        else -> Triple(
            "Semua Baris Gagal Diimpor",
            Icons.Default.Warning,
            MaterialTheme.colorScheme.error
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = ikon,
                contentDescription = null,
                tint = warnaAksen
            )
        },
        title = { Text(judul) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (!pesanServer.isNullOrBlank()) {
                    Text(
                        text = pesanServer,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatImportBox(
                        modifier = Modifier.weight(1f),
                        label = "Total",
                        nilai = hasil.totalBaris,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    StatImportBox(
                        modifier = Modifier.weight(1f),
                        label = "Berhasil",
                        nilai = hasil.berhasil,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    StatImportBox(
                        modifier = Modifier.weight(1f),
                        label = "Gagal",
                        nilai = hasil.gagal,
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    )
                }

                if (hasil.errors.isNotEmpty()) {
                    HorizontalDivider()
                    Text(
                        text = "Rincian baris yang gagal (${hasil.errors.size}):",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.error
                    )
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 220.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(
                            items = hasil.errors,
                            key = { "${it.baris}_${it.email.orEmpty()}_${it.pesan}" }
                        ) { err ->
                            ItemErrorImportCsv(err)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Tutup")
            }
        }
    )
}

@Composable
private fun StatImportBox(
    label: String,
    nilai: Int,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = containerColor,
        shape = MaterialTheme.shapes.small
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = nilai.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor
            )
        }
    }
}

@Composable
private fun ItemErrorImportCsv(error: DetailErrorImportUser) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            val identifier = listOfNotNull(
                error.email?.takeIf { it.isNotBlank() },
                error.nomorInduk?.takeIf { it.isNotBlank() }
            ).joinToString(" • ")

            Text(
                text = if (identifier.isNotEmpty()) {
                    "Baris ${error.baris} ($identifier)"
                } else {
                    "Baris ${error.baris}"
                },
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onErrorContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = error.pesan,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }
}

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

@Composable
private fun KartuItemKelolaUser(
    user: DataUser,
    isAkunSendiri: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user.namaLengkap?.takeIf { it.isNotBlank() } ?: user.email,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = user.email,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit pengguna",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(
                    onClick = onDelete,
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

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val info = buildString {
                    val labelId = labelNomorIndukUntukRole(user.role)
                    if (!user.nomorInduk.isNullOrBlank()) {
                        append("$labelId: ${user.nomorInduk}")
                    } else {
                        append("$labelId: -")
                    }
                    if (user.role.equals("MAHASISWA", ignoreCase = true) && !user.kelas.isNullOrBlank()) {
                        append("  •  Kelas ${user.kelas}")
                    }
                    if (isAkunSendiri) {
                        append("  •  Akun aktif")
                    }
                }
                Text(
                    text = info,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                BadgeRoleUser(role = user.role)
            }
        }
    }
}

@Composable
internal fun BadgeRoleUser(role: String) {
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