package com.example.kelolabs.presentation.screens.nasabah

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.kelolabs.presentation.components.AppTopBar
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

    var nama by remember { mutableStateOf("") }
    var nik by remember { mutableStateOf("") }
    var rt by remember { mutableStateOf("") }
    var rw by remember { mutableStateOf("") }
    var alamat by remember { mutableStateOf("") }
    var noHp by remember { mutableStateOf("") }
    var dtks by remember { mutableStateOf(false) }

    // Kalau edit, isi form dengan data lama
    LaunchedEffect(nasabahId) {
        if (nasabahId != null) {
            viewModel.pilihNasabah(nasabahId)
        }
    }

    LaunchedEffect(selectedNasabah) {
        selectedNasabah?.let { n ->
            nama = n.nama
            nik = n.nik?.toString() ?: ""
            rt = n.rt.toString()
            rw = n.rw.toString()
            alamat = n.alamat ?: ""
            noHp = n.noHp ?: ""
            dtks = n.dtks
        }
    }

    // Kalau simpan berhasil, kembali
    LaunchedEffect(isLoading) {
        if (!isLoading && error == null && (nama.isNotBlank())) {
            navController.popBackStack()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (isEdit) "Edit Nasabah" else "Tambah Nasabah",
                onBack = { navController.popBackStack() }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            error?.let { ErrorMessage(message = it) }

            OutlinedTextField(
                value = nama,
                onValueChange = { nama = it },
                label = { Text("Nama *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = nik,
                onValueChange = { nik = it },
                label = { Text("NIK") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = rt,
                    onValueChange = { rt = it },
                    label = { Text("RT *") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = rw,
                    onValueChange = { rw = it },
                    label = { Text("RW *") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }

            OutlinedTextField(
                value = alamat,
                onValueChange = { alamat = it },
                label = { Text("Alamat") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 4
            )

            OutlinedTextField(
                value = noHp,
                onValueChange = { noHp = it },
                label = { Text("No. HP") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true
            )

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = dtks,
                    onCheckedChange = { dtks = it }
                )
                Text("Terdaftar DTKS")
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (isEdit && nasabahId != null) {
                        viewModel.ubahNasabah(
                            id = nasabahId,
                            nama = nama,
                            nik = nik.toLongOrNull(),
                            dtks = dtks,
                            rt = rt.toIntOrNull() ?: 0,
                            rw = rw.toIntOrNull() ?: 0,
                            alamat = alamat.ifBlank { null },
                            noHp = noHp.ifBlank { null }
                        )
                    } else {
                        viewModel.tambahNasabah(
                            nama = nama,
                            nik = nik.toLongOrNull(),
                            dtks = dtks,
                            rt = rt.toIntOrNull() ?: 0,
                            rw = rw.toIntOrNull() ?: 0,
                            alamat = alamat.ifBlank { null },
                            noHp = noHp.ifBlank { null }
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(if (isEdit) "Simpan Perubahan" else "Tambah Nasabah")
                }
            }
        }
    }
}