package com.example.kelolabs.presentation.screens.nasabah

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.kelolabs.presentation.components.ContextualHeader
import com.example.kelolabs.presentation.components.ErrorMessage
import com.example.kelolabs.presentation.viewmodel.NasabahViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NasabahFormScreen(
    navController: NavHostController,
    nasabahId: Long?,
    viewModel: NasabahViewModel = viewModel()
) {
    val isEdit = nasabahId != null
    val selectedNasabah by viewModel.selectedNasabah.collectAsState()
    val error by viewModel.error.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val saveSuccess by viewModel.saveSuccess.collectAsState()

    var nama by remember { mutableStateOf("") }
    var nik by remember { mutableStateOf("") }
    var rt by remember { mutableStateOf("") }
    var rw by remember { mutableStateOf("") }
    var alamat by remember { mutableStateOf("") }
    var noHp by remember { mutableStateOf("") }
    var dtks by remember { mutableStateOf(false) }
    var submitRequested by remember { mutableStateOf(false) }

    // Kalau edit, isi form dengan data lama
    LaunchedEffect(nasabahId) {
        if (nasabahId != null) {
            viewModel.pilihNasabah(nasabahId)
        }
    }

    LaunchedEffect(selectedNasabah) {
        selectedNasabah?.let { n ->
            nama = n.nama
            nik = n.nik.orEmpty()
            rt = n.rt.toString().padStart(3, '0')
            rw = n.rw.toString().padStart(3, '0')
            alamat = n.alamat ?: ""
            noHp = n.noHp ?: ""
            dtks = n.dtks
        }
    }

    LaunchedEffect(saveSuccess) {
        if (saveSuccess) {
            viewModel.consumeSaveSuccess()
            navController.popBackStack()
        }
    }

    LaunchedEffect(isLoading, error) {
        if (!isLoading && error != null) submitRequested = false
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ContextualHeader(
                title = if (isEdit) "Edit Nasabah" else "Tambah Nasabah",
                subtitle = if (isEdit) "Perbarui data nasabah" else "Daftarkan warga baru",
                onBack = { navController.popBackStack() }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            error?.let { item { ErrorMessage(message = it) } }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        OutlinedTextField(
                            value = nama,
                            onValueChange = { nama = it },
                            label = { Text("Nama Lengkap *") },
                            placeholder = { Text("Contoh: Ibu Siti Aminah") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = nik,
                            onValueChange = { input -> nik = input.filter { it.isDigit() }.take(16) },
                            label = { Text("NIK *") },
                            placeholder = { Text("16 digit NIK") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            supportingText = { Text("${nik.length}/16 digit") }
                        )

                        OutlinedTextField(
                            value = noHp,
                            onValueChange = { noHp = it },
                            label = { Text("Nomor Telepon / WhatsApp") },
                            placeholder = { Text("Contoh: 0812-3456-7890") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = rt,
                                onValueChange = { input -> rt = input.filter { it.isDigit() }.take(3) },
                                label = { Text("RT *") },
                                placeholder = { Text("004") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                supportingText = { Text("3 digit, contoh: 004") }
                            )
                            OutlinedTextField(
                                value = rw,
                                onValueChange = { input -> rw = input.filter { it.isDigit() }.take(3) },
                                label = { Text("RW *") },
                                placeholder = { Text("006") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                supportingText = { Text("3 digit, contoh: 006") }
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Status Kepesertaan",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                StatusPilihan(
                                    label = "DTKS",
                                    selected = dtks,
                                    onClick = { dtks = true },
                                    modifier = Modifier.weight(1f)
                                )
                                StatusPilihan(
                                    label = "Non-DTKS",
                                    selected = !dtks,
                                    onClick = { dtks = false },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        OutlinedTextField(
                            value = alamat,
                            onValueChange = { alamat = it },
                            label = { Text("Alamat / Catatan (Opsional)") },
                            placeholder = { Text("Contoh: Jl. Melati No. 12") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2,
                            maxLines = 4
                        )
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        if (submitRequested || isLoading) return@Button
                        submitRequested = true
                        val rtFix = rt.padStart(3, '0').toIntOrNull() ?: 0
                        val rwFix = rw.padStart(3, '0').toIntOrNull() ?: 0
                        val nikFix = nik.trim()
                        if (isEdit && nasabahId != null) {
                            viewModel.ubahNasabah(
                                id = nasabahId,
                                nama = nama,
                                nik = nikFix,
                                dtks = dtks,
                                rt = rtFix,
                                rw = rwFix,
                                alamat = alamat.ifBlank { null },
                                noHp = noHp.ifBlank { null }
                            )
                        } else {
                            viewModel.tambahNasabah(
                                nama = nama,
                                nik = nikFix,
                                dtks = dtks,
                                rt = rtFix,
                                rw = rwFix,
                                alamat = alamat.ifBlank { null },
                                noHp = noHp.ifBlank { null }
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading && !submitRequested
                ) {
                    if (isLoading || submitRequested) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (isEdit) "Simpan Perubahan" else "Simpan Nasabah")
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusPilihan(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val container = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow
    val content = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface
    val border = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = container,
        contentColor = content,
        border = BorderStroke(1.dp, border)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}