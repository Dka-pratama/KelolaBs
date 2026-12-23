package com.example.kelolabs.presentation.screens.keuangan

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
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
import com.example.kelolabs.presentation.components.ContextualHeader
import com.example.kelolabs.presentation.components.ErrorMessage
import com.example.kelolabs.presentation.components.KartuDaftar
import com.example.kelolabs.presentation.components.KartuRingkasan
import com.example.kelolabs.presentation.components.TombolPilihan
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ContextualHeader(
            title = "Keuangan",
            subtitle = "Ringkasan saldo dan kasbon",
            onBack = { navController.popBackStack() }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KartuRingkasan(
                        label = "Total penjualan",
                        nilai = CurrencyFormatter.format(state.totalPenjualan),
                        gayaNilai = MaterialTheme.typography.titleSmall,
                        padding = 12.dp,
                        modifier = Modifier.weight(1f)
                    )
                    KartuRingkasan(
                        label = "Total uang saat ini",
                        nilai = CurrencyFormatter.format(state.totalSaldoNasabah),
                        gayaNilai = MaterialTheme.typography.titleSmall,
                        padding = 12.dp,
                        modifier = Modifier.weight(1f)
                    )
                    KartuRingkasan(
                        label = "Kasbon di luar",
                        nilai = CurrencyFormatter.format(state.totalKasbonDiLuar),
                        gayaNilai = MaterialTheme.typography.titleSmall,
                        padding = 12.dp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            state.error?.let { msg -> item { ErrorMessage(msg) } }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TombolPilihan(
                        teks = "Uang nasabah",
                        aktif = tampilan == Tampilan.SALDO,
                        onClick = { tampilan = Tampilan.SALDO },
                        modifier = Modifier.weight(1f)
                    )
                    TombolPilihan(
                        teks = "Kasbon nasabah",
                        aktif = tampilan == Tampilan.KASBON,
                        onClick = { tampilan = Tampilan.KASBON },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Text(
                    text = if (tampilan == Tampilan.SALDO) {
                        "Daftar uang semua nasabah"
                    } else {
                        "Daftar kasbon semua nasabah"
                    },
                    style = MaterialTheme.typography.titleMedium
                )
            }

            val daftar = if (tampilan == Tampilan.SALDO) {
                state.daftarSaldo.map { it.id to (it.nama to it.saldo) }
            } else {
                state.daftarKasbon.map { it.id to (it.nama to it.hutang) }
            }
            val kosong = daftar.isEmpty() && !state.isLoading
            if (kosong) {
                item {
                    Text(
                        text = if (tampilan == Tampilan.SALDO) {
                            "Belum ada data nasabah."
                        } else {
                            "Tidak ada kasbon di luar."
                        },
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(daftar, key = { it.first }) { (_, data) ->
                    BarisNominal(nama = data.first, nominal = data.second)
                }
            }
        }
    }
}

@Composable
private fun BarisNominal(nama: String, nominal: Long) {
    KartuDaftar {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = nama,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = CurrencyFormatter.format(nominal),
                style = MaterialTheme.typography.titleLarge,
                color = if (nominal < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            )
        }
    }
}
