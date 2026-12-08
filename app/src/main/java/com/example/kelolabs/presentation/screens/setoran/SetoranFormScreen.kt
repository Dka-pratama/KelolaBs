package com.example.kelolabs.presentation.screens.setoran

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.kelolabs.presentation.components.AppTopBar
import com.example.kelolabs.presentation.components.ConfirmDialog
import com.example.kelolabs.presentation.components.ErrorMessage
import com.example.kelolabs.presentation.viewmodel.NasabahViewModel
import com.example.kelolabs.presentation.viewmodel.KategoriViewModel
import com.example.kelolabs.presentation.viewmodel.SetoranViewModel
import com.example.kelolabs.utils.WeightFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetoranFormScreen(
    navController: NavHostController,
    sesiId: Long?,
    setoranViewModel: SetoranViewModel = viewModel(),
    nasabahViewModel: NasabahViewModel = viewModel(),
    kategoriViewModel: KategoriViewModel = viewModel()
) {
    val detailList by setoranViewModel.detailList.collectAsState()
    val nasabahList by nasabahViewModel.nasabahList.collectAsState()
    val kategoriList by kategoriViewModel.kategoriList.collectAsState()
    val error by setoranViewModel.error.collectAsState()
    val isSelesai by setoranViewModel.isSelesai.collectAsState()

    var showForm by remember { mutableStateOf(false) }
    var showConfirmSelesai by remember { mutableStateOf(false) }
    var selectedNasabahId by remember { mutableStateOf<Long?>(null) }
    var selectedKategoriId by remember { mutableStateOf<Long?>(null) }
    var beratInput by remember { mutableStateOf("") }
    var nasabahExpanded by remember { mutableStateOf(false) }
    var kategoriExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(sesiId) {
        sesiId?.let { setoranViewModel.loadDetailSesi(it) }
    }

    LaunchedEffect(isSelesai) {
        if (isSelesai) {
            setoranViewModel.resetSelesai()
            navController.popBackStack()
            navController.popBackStack()
        }
    }

    if (showConfirmSelesai) {
        ConfirmDialog(
            title = "Selesaikan Sesi",
            message = "Pastikan semua setoran sudah benar. Sesi yang sudah selesai tidak bisa diubah.",
            onConfirm = {
                setoranViewModel.selesaikanSesi()
                showConfirmSelesai = false
            },
            onDismiss = { showConfirmSelesai = false },
            confirmText = "Selesaikan"
        )
    }

    if (showForm) {
        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text("Tambah Setoran") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

                    // Dropdown nasabah
                    ExposedDropdownMenuBox(
                        expanded = nasabahExpanded,
                        onExpandedChange = { nasabahExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = nasabahList.find { it.id == selectedNasabahId }?.nama ?: "",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Nasabah") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(nasabahExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = nasabahExpanded,
                            onDismissRequest = { nasabahExpanded = false }
                        ) {
                            nasabahList.forEach { nasabah ->
                                DropdownMenuItem(
                                    text = { Text(nasabah.nama) },
                                    onClick = {
                                        selectedNasabahId = nasabah.id
                                        nasabahExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Dropdown kategori
                    ExposedDropdownMenuBox(
                        expanded = kategoriExpanded,
                        onExpandedChange = { kategoriExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = kategoriList.find { it.id == selectedKategoriId }?.namaKategori ?: "",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Kategori") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(kategoriExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = kategoriExpanded,
                            onDismissRequest = { kategoriExpanded = false }
                        ) {
                            kategoriList.forEach { kategori ->
                                DropdownMenuItem(
                                    text = { Text(kategori.namaKategori) },
                                    onClick = {
                                        selectedKategoriId = kategori.id
                                        kategoriExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Input berat
                    OutlinedTextField(
                        value = beratInput,
                        onValueChange = { beratInput = it },
                        label = { Text("Berat (kg)") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        placeholder = { Text("contoh: 1.500") }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val nasabahId = selectedNasabahId ?: return@TextButton
                    val kategoriId = selectedKategoriId ?: return@TextButton
                    val kg = WeightFormatter.parseKg(beratInput) ?: return@TextButton
                    val gram = WeightFormatter.kgToGram(kg)

                    setoranViewModel.tambahSetoran(nasabahId, kategoriId, gram)
                    beratInput = ""
                    selectedNasabahId = null
                    selectedKategoriId = null
                    showForm = false
                }) { Text("Tambah") }
            },
            dismissButton = {
                TextButton(onClick = { showForm = false }) { Text("Batal") }
            }
        )
    }

    Scaffold(
        topBar = { AppTopBar(title = "Form Setoran", onBack = { navController.popBackStack() }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showForm = true }) {
                Icon(Icons.Default.Add, contentDescription = "Tambah")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            error?.let { item { ErrorMessage(it) } }

            items(detailList) { info ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = info.nasabah.nama,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = info.kategori.namaKategori,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = WeightFormatter.format(info.detail.beratGram),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            item {
                Button(
                    onClick = { showConfirmSelesai = true },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = detailList.isNotEmpty()
                ) {
                    Text("Selesaikan Sesi")
                }
            }
        }
    }
}