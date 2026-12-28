package com.gas.questify.view.mahasiswa

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanHomeMahasiswa(
    nomorInduk: String,
    onNavigateToModul: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    namaPengguna: String = "",
    kelas: String? = null,
    onNavigateToChallenge: (() -> Unit)? = null,
    onNavigateToHasil: (() -> Unit)? = null
) {
    var tampilkanDialogLogout by remember { mutableStateOf(false) }

    if (tampilkanDialogLogout) {
        AlertDialog(
            onDismissRequest = { tampilkanDialogLogout = false },
            title = { Text("Konfirmasi Keluar") },
            text = { Text("Apakah Anda yakin ingin keluar dari akun Mahasiswa ini?") },
            confirmButton = {
                Button(
                    onClick = {
                        tampilkanDialogLogout = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Keluar")
                }
            },
            dismissButton = {
                TextButton(onClick = { tampilkanDialogLogout = false }) {
                    Text("Batal")
                }
            }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Beranda Mahasiswa") },
                actions = {
                    TextButton(onClick = { tampilkanDialogLogout = true }) {
                        Text("Keluar", color = MaterialTheme.colorScheme.error)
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
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (namaPengguna.isNotBlank()) "Halo, $namaPengguna" else "Selamat Datang",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = buildString {
                                append("NIM: ${nomorInduk.ifBlank { "-" }}")
                                if (!kelas.isNullOrBlank()) append("  •  Kelas $kelas")
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            Text(
                text = "Menu Pembelajaran",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            KartuMenuMahasiswa(
                judul = "Modul Pembelajaran",
                deskripsi = "Baca daftar modul, lihat detail, dan unduh PDF untuk akses luring.",
                ikon = Icons.AutoMirrored.Filled.List,
                aktif = true,
                onClick = onNavigateToModul
            )

            KartuMenuMahasiswa(
                judul = "Challenge",
                deskripsi = if (onNavigateToChallenge != null) {
                    "Kerjakan soal latihan pilihan ganda dari tiap modul."
                } else {
                    "Tersedia setelah layar Challenge disambungkan."
                },
                ikon = Icons.Default.Star,
                aktif = onNavigateToChallenge != null,
                onClick = { onNavigateToChallenge?.invoke() }
            )

            KartuMenuMahasiswa(
                judul = "Hasil & Progres",
                deskripsi = if (onNavigateToHasil != null) {
                    "Pantau riwayat skor, percobaan, dan predikat A–E Anda."
                } else {
                    "Tersedia setelah layar Hasil Challenge disambungkan."
                },
                ikon = Icons.Default.Info,
                aktif = onNavigateToHasil != null,
                onClick = { onNavigateToHasil?.invoke() }
            )
        }
    }
}

@Composable
private fun KartuMenuMahasiswa(
    judul: String,
    deskripsi: String,
    ikon: ImageVector,
    aktif: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (aktif) Modifier.clickable(onClick = onClick) else Modifier),
        elevation = CardDefaults.cardElevation(defaultElevation = if (aktif) 2.dp else 0.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (aktif) {
                MaterialTheme.colorScheme.surface
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = if (aktif) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                }
            ) {
                Icon(
                    imageVector = ikon,
                    contentDescription = null,
                    modifier = Modifier.padding(12.dp),
                    tint = if (aktif) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = judul,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (aktif) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = deskripsi,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (aktif) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}