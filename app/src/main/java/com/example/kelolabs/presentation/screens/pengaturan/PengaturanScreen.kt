package com.example.kelolabs.presentation.screens.pengaturan

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.kelolabs.presentation.components.ContextualHeader
import com.example.kelolabs.presentation.components.KartuDaftar
import com.example.kelolabs.presentation.components.PemisahDaftar
import com.example.kelolabs.presentation.components.TombolPilihan
import com.example.kelolabs.presentation.viewmodel.PengaturanViewModel
import com.example.kelolabs.utils.DateFormatter
import com.example.kelolabs.utils.restartAplikasi

private const val TEMA_TERANG = "TERANG"
private const val TEMA_GELAP = "GELAP"
private const val TEMA_SISTEM = "SISTEM"

@Composable
fun PengaturanScreen(
    navController: NavHostController,
    viewModel: PengaturanViewModel = viewModel()
) {
    val pengaturan by viewModel.pengaturan.collectAsState()
    val pesan by viewModel.pesan.collectAsState()
    val sedangProses by viewModel.sedangProses.collectAsState()
    val context = LocalContext.current

    var showProfil by remember { mutableStateOf(false) }
    var showBagiHasil by remember { mutableStateOf(false) }
    var pendingRestoreUri by remember { mutableStateOf<Uri?>(null) }
    val restoreSelesai by viewModel.restoreSelesai.collectAsState()

    val backupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri -> uri?.let { viewModel.ekspor(it) } }

    val imporLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let { pendingRestoreUri = it } }

    LaunchedEffect(pesan) {
        pesan?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearPesan()
        }
    }

    if (showProfil) {
        EditProfilDialog(
            namaAwal = pengaturan?.namaBankSampah ?: "",
            alamatAwal = pengaturan?.alamat ?: "",
            onDismiss = { showProfil = false },
            onSimpan = { nama, alamat ->
                viewModel.ubahProfil(nama, alamat)
                showProfil = false
            }
        )
    }

    if (showBagiHasil) {
        EditPersentaseDialog(
            persenAwal = pengaturan?.persentasePengelola ?: 10,
            onDismiss = { showBagiHasil = false },
            onSimpan = { persen ->
                viewModel.ubahPersentase(persen)
                showBagiHasil = false
            }
        )
    }

    pendingRestoreUri?.let { uri ->
        AlertDialog(
            onDismissRequest = { if (!sedangProses) pendingRestoreUri = null },
            title = { Text("Restore dari File") },
            text = {
                Text(
                    "Data saat ini akan diganti dengan file backup yang dipilih. Cadangan pengaman dibuat " +
                        "otomatis. Setelah restore berhasil, aplikasi akan ditutup lalu dibuka kembali."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val target = uri
                        pendingRestoreUri = null
                        viewModel.restoreDari(target)
                    },
                    enabled = !sedangProses
                ) { Text("OK, Restore") }
            },
            dismissButton = {
                TextButton(onClick = { pendingRestoreUri = null }, enabled = !sedangProses) { Text("Batal") }
            }
        )
    }

    if (restoreSelesai) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Restore Berhasil") },
            text = { Text("Data berhasil dipulihkan. Aplikasi akan dibuka kembali.") },
            confirmButton = {
                TextButton(onClick = { restartAplikasi(context) }) { Text("OK") }
            }
        )
    }

    val temaAktif = pengaturan?.themeMode ?: TEMA_SISTEM

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ContextualHeader(
            title = "Pengaturan",
            subtitle = "Profil unit, tampilan, & cadangan data",
            onBack = { navController.popBackStack() }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                SettingsCard(
                    title = "Profil Bank Sampah",
                    onAction = { showProfil = true }
                ) {
                    PemisahDaftar()
                    InfoField("Nama Unit", pengaturan?.namaBankSampah ?: "-")
                    InfoField("Alamat", pengaturan?.alamat ?: "-")
                }
            }

            item {
                SettingsCard(
                    title = "Bagi Hasil",
                    subtitle = "Persentase bagian pengelola dari pendapatan",
                    onAction = { showBagiHasil = true }
                ) {
                    PemisahDaftar()
                    InfoField("Bagian Pengelola", "${pengaturan?.persentasePengelola ?: 10}%")
                    InfoField(
                        "Bagian Nasabah",
                        "${100 - (pengaturan?.persentasePengelola ?: 10)}%"
                    )
                }
            }

            item {
                SettingsCard(
                    title = "Tampilan & Tema",
                    subtitle = "Pilih mode warna aplikasi"
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeOption(
                            icon = Icons.Default.LightMode,
                            label = "Terang",
                            selected = temaAktif == TEMA_TERANG,
                            modifier = Modifier.weight(1f)
                        ) { viewModel.ubahTema(TEMA_TERANG) }
                        ThemeOption(
                            icon = Icons.Default.DarkMode,
                            label = "Gelap",
                            selected = temaAktif == TEMA_GELAP,
                            modifier = Modifier.weight(1f)
                        ) { viewModel.ubahTema(TEMA_GELAP) }
                        ThemeOption(
                            icon = Icons.Default.SettingsBrightness,
                            label = "Sistem",
                            selected = temaAktif == TEMA_SISTEM,
                            modifier = Modifier.weight(1f)
                        ) { viewModel.ubahTema(TEMA_SISTEM) }
                    }
                }
            }

            item {
                val skalaAktif = pengaturan?.skalaUkuran ?: 1f
                SettingsCard(
                    title = "Atur Ukuran",
                    subtitle = "Perbesar atau perkecil ukuran font dan ikon"
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "Kecil" to 0.85f,
                            "Normal" to 1f,
                            "Besar" to 1.15f
                        ).forEach { (label, skala) ->
                            TombolPilihan(
                                teks = label,
                                aktif = kotlin.math.abs(skalaAktif - skala) < 0.01f,
                                onClick = { viewModel.ubahSkalaUkuran(skala) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            item {
                SettingsCard(
                    title = "Backup & Restore Data",
                    subtitle = "Cadangkan, kirim, atau pulihkan data transaksi & nasabah"
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = { backupLauncher.launch("kelolabs-backup.kbs") },
                            enabled = !sedangProses,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudUpload,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Backup")
                        }
                        FilledTonalButton(
                            onClick = { imporLauncher.launch(arrayOf("*/*")) },
                            enabled = !sedangProses,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudDownload,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Restore")
                        }
                    }
                    FilledTonalButton(
                        onClick = { viewModel.kirimKeWhatsApp() },
                        enabled = !sedangProses,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Kirim ke WhatsApp")
                    }
                    Text(
                        text = pengaturan?.lastBackupAt?.let {
                            "Backup terakhir: ${DateFormatter.formatTanggalWaktu(it)} WIB"
                        } ?: "Belum ada backup",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "File backup berformat .kbs. Backup menyimpan ke lokasi pilihan " +
                            "(Downloads/Drive); Restore memulihkan dari file .kbs; Kirim ke WhatsApp " +
                            "membagikan file .kbs yang bisa dibuka langsung oleh aplikasi KelolaBS.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    subtitle: String? = null,
    onAction: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    KartuDaftar {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (onAction != null) {
                    TextButton(onClick = onAction) {
                        Text("Ubah")
                    }
                }
            }
            content()
        }
    }
}

@Composable
private fun InfoField(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ThemeOption(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = MaterialTheme.shapes.medium
    Column(
        modifier = modifier
            .clip(shape)
            .background(
                if (selected) MaterialTheme.colorScheme.secondaryContainer
                else MaterialTheme.colorScheme.surfaceContainerLow
            )
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outlineVariant,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) MaterialTheme.colorScheme.onSecondaryContainer
            else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) MaterialTheme.colorScheme.onSecondaryContainer
            else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EditProfilDialog(
    namaAwal: String,
    alamatAwal: String,
    onDismiss: () -> Unit,
    onSimpan: (String, String) -> Unit
) {
    var nama by remember { mutableStateOf(namaAwal) }
    var alamat by remember { mutableStateOf(alamatAwal) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Profil Bank Sampah") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text("Nama Unit") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = alamat,
                    onValueChange = { alamat = it },
                    label = { Text("Alamat") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSimpan(nama, alamat) }) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
private fun EditPersentaseDialog(
    persenAwal: Int,
    onDismiss: () -> Unit,
    onSimpan: (Int) -> Unit
) {
    var teks by remember { mutableStateOf(persenAwal.toString()) }
    val persen = teks.toIntOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Bagi Hasil") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = teks,
                    onValueChange = { input ->
                        if (input.length <= 3) teks = input.filter(Char::isDigit)
                    },
                    label = { Text("Bagian Pengelola (%)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Contoh: 10 berarti pengelola menerima 10%, nasabah 90%.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { persen?.let(onSimpan) },
                enabled = persen != null && persen in 0..100
            ) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}


