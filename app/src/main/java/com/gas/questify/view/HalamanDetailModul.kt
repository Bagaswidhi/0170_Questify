package com.gas.questify.view

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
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
        "Tidak ditemukan aplikasi pembaca PDF di perangkat ini."
    } catch (_: IllegalArgumentException) {
        "Konfigurasi FileProvider belum sesuai untuk folder modul/."
    } catch (_: Exception) {
        "Gagal membuka berkas PDF."
    }
}

@OptIn(ExperimentalMaterial3Api::class)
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
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    val modulAktif = (uiState.status as? StatusDetailModul.Success)?.modul
    val isPemilik = userRole.equals("DOSEN", ignoreCase = true) &&
            nidnDosenAktif.isNotBlank() &&
            modulAktif?.nidn == nidnDosenAktif

    // Muat ulang detail bila baru kembali dari HalamanEditModul
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (uiState.status is StatusDetailModul.Success) {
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

    if (uiState.tampilkanDialogHapus && modulAktif != null) {
        AlertDialog(
            onDismissRequest = { if (!uiState.isDeleting) viewModel.batalHapus() },
            title = { Text("Hapus Modul") },
            text = {
                Text(
                    "Apakah Anda yakin ingin menghapus modul \"${modulAktif.judulModul}\"? " +
                            "Berkas PDF terkait juga akan dihapus dari server."
                )
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.eksekusiHapus(nidnDosenAktif) },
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

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Detail Modul") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                actions = {
                    if (modulAktif != null) {
                        IconButton(onClick = { viewModel.muatDetail(isRefresh = true) }) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Muat ulang"
                            )
                        }
                    }
                    if (isPemilik && modulAktif != null) {
                        IconButton(onClick = { onNavigateToEdit(modulAktif.idModul) }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit modul"
                            )
                        }
                        IconButton(onClick = { viewModel.konfirmasiHapus(nidnDosenAktif) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Hapus modul",
                                tint = MaterialTheme.colorScheme.error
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
                is StatusDetailModul.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                is StatusDetailModul.Error -> {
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

                is StatusDetailModul.Success -> {
                    val modul = status.modul
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = modul.judulModul,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = MaterialTheme.shapes.small
                                ) {
                                    Text(
                                        text = "${modul.jumlahChallenge} Challenge",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                if (uiState.isTersimpanLuring) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        shape = MaterialTheme.shapes.small
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                modifier = Modifier.size(14.dp),
                                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Tersimpan Luring",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }
                                    }
                                }
                            }
                            Text(
                                text = "Pengampu: ${modul.namaDosen ?: "-"} (NIDN: ${modul.nidn})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        HorizontalDivider()

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Deskripsi",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = modul.deskripsi,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = modul.namaFile,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = if (uiState.isTersimpanLuring) {
                                                "Siap dibaca tanpa koneksi internet."
                                            } else {
                                                "Unduh PDF untuk membaca secara luring."
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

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
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Buka PDF")
                                    }
                                    OutlinedButton(
                                        onClick = viewModel::bukaPreviewModul,
                                        enabled = !uiState.isLoadingPreview,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Visibility,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Pratinjau di Aplikasi")
                                    }
                                    OutlinedButton(
                                        onClick = viewModel::hapusFileLokal,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Hapus Salinan Luring")
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = viewModel::bukaPreviewModul,
                                        enabled = !uiState.isLoadingPreview && !uiState.isDownloading,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        if (uiState.isLoadingPreview) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                strokeWidth = 2.dp
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Memuat pratinjau...")
                                        } else {
                                            Icon(
                                                imageVector = Icons.Default.Visibility,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Pratinjau PDF")
                                        }
                                    }
                                    Button(
                                        onClick = viewModel::unduhModul,
                                        enabled = !uiState.isDownloading,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        if (uiState.isDownloading) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                strokeWidth = 2.dp,
                                                color = MaterialTheme.colorScheme.onPrimary
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Mengunduh PDF...")
                                        } else {
                                            Icon(
                                                imageVector = Icons.Default.Download,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Unduh PDF")
                                        }
                                    }
                                }
                            }
                        }

                        if (onNavigateToChallenge != null) {
                            OutlinedButton(
                                onClick = { onNavigateToChallenge(modul.idModul) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Lihat Challenge Terkait (${modul.jumlahChallenge})")
                            }
                        }
                    }
                }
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
    var totalHalaman by remember { mutableIntStateOf(0) }
    var currentPageIndex by remember { mutableIntStateOf(0) }
    var pageBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    var isRenderingPage by remember { mutableStateOf(true) }
    var errorPesan by remember { mutableStateOf<String?>(null) }

    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    LaunchedEffect(currentPageIndex) {
        scale = 1f
        offset = Offset.Zero
    }

    LaunchedEffect(file.absolutePath, file.length(), file.lastModified()) {
        errorPesan = null
        isRenderingPage = true

        var pfd: ParcelFileDescriptor? = null
        var renderer: PdfRenderer? = null
        try {
            withContext(Dispatchers.IO) {
                if (!file.exists() || file.length() <= 0L) {
                    throw IOException("Berkas PDF pratinjau tidak ditemukan atau kosong.")
                }
                val openedPfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
                pfd = openedPfd
                val openedRenderer = PdfRenderer(openedPfd)
                renderer = openedRenderer
                if (openedRenderer.pageCount <= 0) {
                    throw IOException("Dokumen PDF tidak memiliki halaman.")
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
                            val maxWidth = 1440
                            val maxHeight = 2560
                            val scaleByWidth = maxWidth.toFloat() / page.width.coerceAtLeast(1)
                            val scaleByHeight = maxHeight.toFloat() / page.height.coerceAtLeast(1)
                            val renderScale = minOf(scaleByWidth, scaleByHeight, 3f)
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
            errorPesan = "Dokumen PDF dilindungi kata sandi dan tidak dapat dipratinjau."
            isRenderingPage = false
        } catch (e: Exception) {
            errorPesan = e.message ?: "Gagal merender pratinjau dokumen PDF."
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
                .padding(12.dp),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = judulModul,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = namaFile,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup pratinjau"
                        )
                    }
                }

                HorizontalDivider()

                // Area render halaman PDF (mendukung pinch-to-zoom & ketuk 2x)
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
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
                                            scale = 2f
                                        }
                                    }
                                )
                            }
                            .pointerInput(currentPageIndex, containerMaxWidth, containerMaxHeight) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    val newScale = (scale * zoom).coerceIn(1f, 3f)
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
                                    color = MaterialTheme.colorScheme.error,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(24.dp)
                                )
                            }

                            bitmap != null -> {
                                Image(
                                    bitmap = bitmap,
                                    contentDescription = "Halaman ${currentPageIndex + 1} dari $totalHalaman",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(8.dp)
                                        .graphicsLayer(
                                            scaleX = scale,
                                            scaleY = scale,
                                            translationX = offset.x,
                                            translationY = offset.y
                                        )
                                )
                                if (isRenderingPage) {
                                    CircularProgressIndicator()
                                }
                            }

                            else -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator()
                                    Text(
                                        text = "Menyiapkan pratinjau...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider()

                // Footer navigasi halaman + tombol unduh luring
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (totalHalaman > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = { if (currentPageIndex > 0) currentPageIndex-- },
                                enabled = currentPageIndex > 0 && !isRenderingPage
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = "Halaman sebelumnya"
                                )
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Halaman ${currentPageIndex + 1} / $totalHalaman",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Cubit atau ketuk 2x untuk zoom",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            IconButton(
                                onClick = {
                                    if (currentPageIndex < totalHalaman - 1) currentPageIndex++
                                },
                                enabled = currentPageIndex < totalHalaman - 1 && !isRenderingPage
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Halaman berikutnya"
                                )
                            }
                        }
                    }

                    if (isTersimpanLuring) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Tersimpan Luring",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    } else {
                        Button(
                            onClick = onUnduhModul,
                            enabled = !isDownloading,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (isDownloading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Mengunduh PDF...")
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Download,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Unduh untuk Luring")
                            }
                        }
                    }
                }
            }
        }
    }
}