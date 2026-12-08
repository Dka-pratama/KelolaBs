package com.example.kelolabs.presentation.screens.penjualan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.kelolabs.presentation.components.ConfirmDialog
import com.example.kelolabs.presentation.components.ErrorMessage
import com.example.kelolabs.presentation.components.InfoRow
import com.example.kelolabs.presentation.viewmodel.PenjualanViewModel
import com.example.kelolabs.utils.CurrencyFormatter
import com.example.kelolabs.utils.WeightFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PenjualanScreen(
    navController: NavHostController,
    viewModel: PenjualanViewModel = viewModel()
) {
    val stokPerKategori by viewModel.stokPerKategori.collectAsState()
    val kategoriTerpilih by viewModel.kategoriTerpilih.collectAsState()
    val hargaInput by viewModel.hargaInput.collectAsState()
    val preview by viewModel.preview.collectAsState()
    val error by viewModel.error.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isBerhasil by viewModel.isSimpanBerhasil.collectAsState()
    var showConfirm by remember { mutableStateOf(false) }

    if (isBerhasil) {
        viewModel.resetBerhasil()
        navController.popBackStack()
    }

    if (showConfirm) {
        ConfirmDialog(
            title = "Simpan Penjualan",
            message = "Total penjualan ${CurrencyFormatter.format(preview?.totalPenjualan ?: 0)}. Lanjutkan?",
            onConfirm = {
                viewModel.simpanPenjualan()
                showConfirm = false
            },
            onDismiss = { showConfirm = false },
            confirmText = "Simpan"
        )
    }

    Scaffold(
        topBar = { AppTopBar(title = "Penjualan ke BSB", onBack = { navController.popBackStack() }) }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            error?.let { item { ErrorMessage(it) } }

            item {
                Text(
                    text = "Pilih Kategori",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            items(stokPerKategori) { stok ->
                val dipilih = stok.kategoriId in kategoriTerpilih
                val harga = hargaInput[stok.kategoriId]?.toString() ?: ""

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Checkbox(
                                checked = dipilih,
                                onCheckedChange = { viewModel.toggleKategori(stok.kategoriId) }
                            )
                            Column {
                                Text(
                                    text = stok.namaKategori,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = WeightFormatter.format(stok.totalBeratGram),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                        }

                        if (dipilih) {
                            OutlinedTextField(
                                value = harga,
                                onValueChange = {
                                    val h = it.toLongOrNull() ?: 0L
                                    viewModel.setHarga(stok.kategoriId, h)
                                },
                                label = { Text("Harga BSB (Rp/kg)") },
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                        }
                    }
                }
            }

            // Preview total
            preview?.let { p ->
                item { Divider() }
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Ringkasan",
                                style = MaterialTheme.typography.titleMedium
                            )
                            p.items.forEach { item ->
                                InfoRow(
                                    label = item.namaKategori,
                                    value = CurrencyFormatter.format(item.subtotal)
                                )
                            }
                            Divider()
                            InfoRow(
                                label = "Total",
                                value = CurrencyFormatter.format(p.totalPenjualan)
                            )
                        }
                    }
                }

                item {
                    Button(
                        onClick = { showConfirm = true },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading
                    ) {
                        Text("Simpan Penjualan")
                    }
                }
            }
        }
    }
}