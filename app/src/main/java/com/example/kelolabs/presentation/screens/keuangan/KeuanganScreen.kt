package com.example.kelolabs.presentation.screens.keuangan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.kelolabs.presentation.components.AppHeader
import com.example.kelolabs.presentation.components.ErrorMessage
import com.example.kelolabs.presentation.components.KartuDaftar
import com.example.kelolabs.presentation.navigation.Routes
import com.example.kelolabs.presentation.viewmodel.KeuanganViewModel
import com.example.kelolabs.utils.CurrencyFormatter

private enum class Tampilan { SALDO, KASBON }

@Composable
fun KeuanganScreen(
    navController: NavHostController,
    viewModel: KeuanganViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()
    var tampilan by rememberSaveable { mutableStateOf(Tampilan.SALDO) }

    Column(modifier = Modifier.fillMaxSize()) {
        AppHeader()

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Keuangan",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Ringkasan saldo nasabah dan kasbon.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KartuRingkas(
                        label = "Total uang saat ini",
                        nilai = state.totalSaldoNasabah,
                        modifier = Modifier.weight(1f)
                    )
                    KartuRingkas(
                        label = "Kasbon di luar",
                        nilai = state.totalKasbonDiLuar,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            state.error?.let { msg -> item { ErrorMessage(msg) } }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (tampilan == Tampilan.SALDO) {
                        Button(onClick = { tampilan = Tampilan.SALDO }, modifier = Modifier.weight(1f)) {
                            Text("Uang nasabah")
                        }
                    } else {
                        OutlinedButton(onClick = { tampilan = Tampilan.SALDO }, modifier = Modifier.weight(1f)) {
                            Text("Uang nasabah")
                        }
                    }
                    if (tampilan == Tampilan.KASBON) {
                        Button(onClick = { tampilan = Tampilan.KASBON }, modifier = Modifier.weight(1f)) {
                            Text("Kasbon nasabah")
                        }
                    } else {
                        OutlinedButton(onClick = { tampilan = Tampilan.KASBON }, modifier = Modifier.weight(1f)) {
                            Text("Kasbon nasabah")
                        }
                    }
                }
            }

            item {
                val judul = if (tampilan == Tampilan.SALDO) "Daftar uang semua nasabah" else "Daftar kasbon semua nasabah"
                Text(judul, style = MaterialTheme.typography.titleMedium)
            }

            if (tampilan == Tampilan.SALDO) {
                if (state.daftarSaldo.isEmpty() && !state.isLoading) {
                    item { Text("Belum ada data nasabah.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                } else {
                    item {
                        KartuDaftar {
                            state.daftarSaldo.forEachIndexed { i, n ->
                                if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                BarisNominal(nama = n.nama, nominal = n.saldo)
                            }
                        }
                    }
                }
            } else {
                if (state.daftarKasbon.isEmpty() && !state.isLoading) {
                    item { Text("Tidak ada kasbon di luar.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                } else {
                    item {
                        KartuDaftar {
                            state.daftarKasbon.forEachIndexed { i, n ->
                                if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                BarisNominal(nama = n.nama, nominal = n.hutang)
                            }
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = { navController.navigate(Routes.PEMBAGIAN) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Pembagian Hasil Tahunan")
                }
            }
        }
    }
}

@Composable
private fun KartuRingkas(label: String, nilai: Long, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                CurrencyFormatter.format(nilai),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun BarisNominal(nama: String, nominal: Long) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(nama, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Text(
            CurrencyFormatter.format(nominal),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
