package com.example.kelolabs.presentation.screens.pembagian

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.kelolabs.presentation.components.AppTopBar
import com.example.kelolabs.presentation.components.ConfirmDialog
import com.example.kelolabs.presentation.components.ErrorMessage
import com.example.kelolabs.presentation.components.InfoRow
import com.example.kelolabs.presentation.viewmodel.PembagianViewModel
import com.example.kelolabs.utils.CurrencyFormatter
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PembagianScreen(
    navController: NavHostController,
    viewModel: PembagianViewModel = viewModel()
) {
    val periodeList by viewModel.periodeList.collectAsState()
    val pembagianList by viewModel.pembagianList.collectAsState()
    val preview by viewModel.preview.collectAsState()
    val error by viewModel.error.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val tahun by viewModel.tahunDipilih.collectAsState()
    var showConfirmTutup by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(tahun) {
        viewModel.previewPembagian()
    }

    showConfirmTutup?.let { periodeId ->
        ConfirmDialog(
            title = "Tutup Periode",
            message = "Periode $tahun akan ditutup permanen. Tidak bisa dihitung ulang.",
            onConfirm = {
                viewModel.tutupPeriode(periodeId)
                showConfirmTutup = null
            },
            onDismiss = { showConfirmTutup = null },
            confirmText = "Tutup Periode"
        )
    }

    Scaffold(
        topBar = { AppTopBar(title = "Pembagian Tahunan", onBack = { navController.popBackStack() }) }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            error?.let { item { ErrorMessage(it) } }

            // Preview pembagian tahun ini
            preview?.let { p ->
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Tahun $tahun",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Divider()
                            InfoRow("Total Penjualan", CurrencyFormatter.format(p.totalGross))
                            InfoRow("Bagian Pengelola (2%)", CurrencyFormatter.format(p.bagianPengelola))
                            InfoRow("Bagian Nasabah (98%)", CurrencyFormatter.format(p.bagianNasabah))
                        }
                    }
                }

                item {
                    Button(
                        onClick = { viewModel.hitungDanSimpan() },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading
                    ) {
                        Text("Hitung & Simpan Pembagian")
                    }
                }
            }

            // List pembagian per nasabah
            if (pembagianList.isNotEmpty()) {
                item {
                    Text(
                        text = "Detail Pembagian",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                items(pembagianList) { item ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = item.nasabah.nama,
                                style = MaterialTheme.typography.titleSmall
                            )
                            InfoRow(
                                "Kontribusi",
                                CurrencyFormatter.format(item.pembagian.totalKontribusi)
                            )
                            InfoRow(
                                "Diterima",
                                CurrencyFormatter.format(item.pembagian.jumlahDiterima)
                            )
                            InfoRow("Status", item.pembagian.statusPembayaran)

                            if (item.pembagian.statusPembayaran == "UNPAID") {
                                OutlinedButton(
                                    onClick = { viewModel.catatPembayaran(item.pembagian.id) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Catat Sudah Dibayar")
                                }
                            }
                        }
                    }
                }

                // Tombol tutup periode
                periodeList.find { it.tahun == tahun && it.status != "CLOSED" }?.let { periode ->
                    item {
                        Button(
                            onClick = { showConfirmTutup = periode.id },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !isLoading
                        ) {
                            Text("Tutup Periode $tahun")
                        }
                    }
                }
            }
        }
    }
}