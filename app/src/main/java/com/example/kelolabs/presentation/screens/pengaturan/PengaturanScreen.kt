package com.example.kelolabs.presentation.screens.pengaturan

import android.app.Activity
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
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
import com.example.kelolabs.presentation.viewmodel.PengaturanViewModel
import com.example.kelolabs.utils.DateFormatter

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
    var showPengelola by remember { mutableStateOf(false) }
    var showBagiHasil by remember { mutableStateOf(false) }
    var showRestore by remember { mutableStateOf(false) }
    var pendingRestoreUri by remember { mutableStateOf<android.net.Uri?>(null) }
    val restoreSelesai by viewModel.restoreSelesai.collectAsState()

    val eksporLauncher = rememberLauncherForActivityResult(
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

    fun restartApp() {
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        if (intent != null) context.startActivity(intent)
        (context as? Activity)?.finishAffinity()
        Runtime.getRuntime().exit(0)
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

    if (showPengelola) {
        EditPengelolaDialog(
            namaAwal = pengaturan?.namaPengelola ?: "",
            noHpAwal = pengaturan?.noHp ?: "",
            onDismiss = { showPengelola = false },
            onSimpan = { nama, noHp ->
                viewModel.ubahPengelola(nama, noHp)
                showPengelola = false
            }
        )
    }

    if (showBagiHasil) {
        EditPersentaseDialog(
            persenAwal = pengaturan?.persentasePengelola ?: 2,
            onDismiss = { showBagiHasil = false },
            onSimpan = { persen ->
                viewModel.ubahPersentase(persen)
                showBagiHasil = false
            }
        )
    }

    if (showRestore) {
        AlertDialog(
            onDismissRequest = { if (!sedangProses) showRestore = false },
            title = { Text("Restore Data") },
            text = {
                Text(
                    "Data saat ini akan diganti dengan backup terakhir. Cadangan pengaman dibuat " +
                        "otomatis sebelum data ditimpa. Setelah restore berhasil, aplikasi akan ditutup lalu dibuka kembali."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRestore = false
                        viewModel.restoreLokal()
                    },
                    enabled = !sedangProses
                ) { Text("OK, Restore") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { showRestore = false }, enabled = !sedangProses) { Text("Batal") }
                    TextButton(onClick = {
                        showRestore = false
                        imporLauncher.launch(arrayOf("*/*"))
                    }, enabled = !sedangProses) { Text("Pilih file") }
                }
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
                TextButton(onClick = { restartApp() }) { Text("OK") }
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
            subtitle = "Profil unit, pengelola, & cadangan data",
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
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    )
                    InfoField("Nama Unit", pengaturan?.namaBankSampah ?: "-")
                    InfoField("Alamat", pengaturan?.alamat ?: "-")
                }
            }

            item {
                SettingsCard(
                    title = "Informasi Pengelola",
                    onAction = { showPengelola = true }
                ) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    )
                    InfoField("Petugas Utama", pengaturan?.namaPengelola ?: "-")
                    InfoField("Nomor Kontak", pengaturan?.noHp ?: "-")
                }
            }

            item {
                SettingsCard(
                    title = "Bagi Hasil",
                    subtitle = "Persentase bagian pengelola dari pendapatan",
                    onAction = { showBagiHasil = true }
                ) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    )
                    InfoField("Bagian Pengelola", "${pengaturan?.persentasePengelola ?: 2}%")
                    InfoField(
                        "Bagian Nasabah",
                        "${100 - (pengaturan?.persentasePengelola ?: 2)}%"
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
                SettingsCard(
                    title = "Backup & Restore Data",
                    subtitle = "Cadangkan, ekspor, atau pulihkan data transaksi & nasabah"
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = { viewModel.backup() },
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
                            onClick = { eksporLauncher.launch("kelolabs-backup.db") },
                            enabled = !sedangProses,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ekspor")
                        }
                    }
                    FilledTonalButton(
                        onClick = {
                            if (viewModel.adaBackup()) showRestore = true
                            else imporLauncher.launch(arrayOf("*/*"))
                        },
                        enabled = !sedangProses,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudDownload,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Restore")
                    }
                    Text(
                        text = pengaturan?.lastBackupAt?.let {
                            "Backup terakhir: ${DateFormatter.formatTanggalWaktu(it)} WIB"
                        } ?: "Belum ada backup",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Backup lokal tersimpan di folder aplikasi (maks 5 terakhir). " +
                            "Pakai Ekspor untuk menyimpan ke Downloads/Drive.",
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
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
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
                    text = "Contoh: 2 berarti pengelola menerima 2%, nasabah 98%.",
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

@Composable
private fun EditPengelolaDialog(
    namaAwal: String,
    noHpAwal: String,
    onDismiss: () -> Unit,
    onSimpan: (String, String) -> Unit
) {
    var nama by remember { mutableStateOf(namaAwal) }
    var noHp by remember { mutableStateOf(noHpAwal) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Informasi Pengelola") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text("Nama Pengelola") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = noHp,
                    onValueChange = { noHp = it },
                    label = { Text("Nomor Kontak") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSimpan(nama, noHp) }) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
