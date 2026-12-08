package com.example.kelolabs.presentation.screens.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.kelolabs.presentation.components.AppTopBar
import com.example.kelolabs.presentation.components.LoadingIndicator
import com.example.kelolabs.presentation.navigation.Routes
import com.example.kelolabs.presentation.viewmodel.DashboardViewModel
import com.example.kelolabs.utils.CurrencyFormatter
import com.example.kelolabs.utils.WeightFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavHostController,
    viewModel: DashboardViewModel = viewModel()
) {
    // Ambil state dari ViewModel
    val rekapStok by viewModel.rekapStok.collectAsState()
    val totalPenjualan by viewModel.totalPenjualanTahunIni.collectAsState()
    val statusPeriode by viewModel.statusPeriode.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Scaffold(
        topBar = {
            AppTopBar(title = "KelolaBS")
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(Routes.SETORAN) }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Setoran")
            }
        }
    ) { paddingValues ->

        if (isLoading) {
            LoadingIndicator()
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Kartu total penjualan tahun ini
            item {
                SummaryCard(
                    title = "Penjualan Tahun Ini",
                    value = CurrencyFormatter.format(totalPenjualan),
                    subtitle = statusPeriode?.let { "Status periode: $it" } ?: ""
                )
            }

            // Kartu rekap stok per kategori
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Stok Belum Terjual",
                                style = MaterialTheme.typography.titleMedium
                            )
                            TextButton(
                                onClick = { navController.navigate(Routes.STOK) }
                            ) {
                                Text("Lihat semua")
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        if (rekapStok.isEmpty()) {
                            Text(
                                text = "Tidak ada stok",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.outline
                            )
                        } else {
                            rekapStok.forEach { rekap ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Kategori ${rekap.kategoriId}",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = WeightFormatter.format(rekap.totalBerat),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Menu navigasi cepat
            item {
                Text(
                    text = "Menu",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MenuCard(
                        modifier = Modifier.weight(1f),
                        title = "Nasabah",
                        onClick = { navController.navigate(Routes.NASABAH_LIST) }
                    )
                    MenuCard(
                        modifier = Modifier.weight(1f),
                        title = "Kategori",
                        onClick = { navController.navigate(Routes.KATEGORI) }
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MenuCard(
                        modifier = Modifier.weight(1f),
                        title = "Penjualan",
                        onClick = { navController.navigate(Routes.PENJUALAN) }
                    )
                    MenuCard(
                        modifier = Modifier.weight(1f),
                        title = "Pembagian",
                        onClick = { navController.navigate(Routes.PEMBAGIAN) }
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MenuCard(
                        modifier = Modifier.weight(1f),
                        title = "Laporan",
                        onClick = { navController.navigate(Routes.LAPORAN) }
                    )
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

// Kartu ringkasan angka
@Composable
private fun SummaryCard(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            if (subtitle.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

// Kartu menu navigasi
@Composable
private fun MenuCard(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall
            )
        }
    }
}