package com.example.kelolabs.presentation.screens.laporan

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.kelolabs.data.entity.MutasiKasbonDenganNasabah
import com.example.kelolabs.presentation.components.ContextualHeader
import com.example.kelolabs.presentation.components.DaftarBaris
import com.example.kelolabs.presentation.components.FilterRentangTanggal
import com.example.kelolabs.presentation.components.KartuDaftar
import com.example.kelolabs.presentation.components.TombolExportLaporan
import com.example.kelolabs.presentation.viewmodel.LaporanKeuanganViewModel
import com.example.kelolabs.utils.BagianLaporan
import com.example.kelolabs.utils.CurrencyFormatter
import com.example.kelolabs.utils.DateFormatter
import com.example.kelolabs.utils.LaporanEkspor

@Composable
fun LaporanKeuanganScreen(
    navController: NavHostController,
    viewModel: LaporanKeuanganViewModel = viewModel()
) {
    val semua by viewModel.mutasi.collectAsState()
    val hariIni = remember { DateFormatter.awalHari(System.currentTimeMillis()) }
    var dari by remember { mutableStateOf(DateFormatter.awalBulan(hariIni)) }
    var sampai by remember { mutableStateOf(hariIni) }

    val rows = remember(semua, dari, sampai) {
        val awal = minOf(dari, sampai)
        val akhir = maxOf(dari, sampai)
        semua.filter { DateFormatter.awalHari(it.mutasi.tanggal) in awal..akhir }
    }
    val totalKasbon = remember(rows) {
        rows.filter { it.mutasi.jenis == "PINJAM" }.sumOf { it.mutasi.nominal }
    }
    val totalBayar = remember(rows) {
        rows.filter { it.mutasi.jenis != "PINJAM" }.sumOf { it.mutasi.nominal }
    }
    val grup = remember(rows) {
        rows.groupBy { DateFormatter.awalHari(it.mutasi.tanggal) }
            .entries
            .sortedByDescending { it.key }
    }
    val periode = DateFormatter.labelPeriode(dari, sampai)
    val laporan = remember(periode, rows, totalKasbon, totalBayar) {
        LaporanEkspor(
            judul = "Laporan Keuangan",
            subjudul = "Riwayat Kasbon & Pembayaran • $periode",
            namaFile = "laporan-keuangan",
            ringkasan = listOf(
                "Total Kasbon" to CurrencyFormatter.format(totalKasbon),
                "Total Pembayaran" to CurrencyFormatter.format(totalBayar),
                "Jumlah Mutasi" to rows.size.toString()
            ),
            bagian = listOf(
                BagianLaporan(
                    judul = "Riwayat Kasbon dan Pembayaran",
                    header = listOf("Tanggal", "Nasabah", "Jenis", "Nominal", "Catatan"),
                    baris = rows.map { item ->
                        listOf(
                            DateFormatter.formatTanggal(item.mutasi.tanggal),
                            item.nasabah.nama,
                            labelJenis(item.mutasi.jenis),
                            CurrencyFormatter.format(item.mutasi.nominal),
                            item.mutasi.catatan.orEmpty()
                        )
                    },
                    bobotKolom = listOf(1.4f, 1.8f, 1.4f, 1.5f, 2f)
                )
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ContextualHeader(
            title = "Laporan Keuangan",
            subtitle = "Riwayat Kasbon & Pembayaran • $periode",
            onBack = { navController.popBackStack() }
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                FilterRentangTanggal(
                    dari = dari,
                    sampai = sampai,
                    onDariChange = { dari = it },
                    onSampaiChange = { sampai = it },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                TombolExportLaporan(laporan = laporan)
            }

            if (rows.isEmpty()) {
                item {
                    Text(
                        text = "Belum ada kasbon atau pembayaran pada periode ini",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp)
                    )
                }
            } else {
                item {
                    Text(
                        text = "Riwayat Kasbon dan Pembayaran",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                grup.forEach { (hari, isi) ->
                    item(key = "hari-$hari") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = DateFormatter.formatTanggal(hari),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            KartuDaftar {
                                isi.forEachIndexed { index, item ->
                                    DaftarBaris(index) { BarisMutasi(item = item) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BarisMutasi(item: MutasiKasbonDenganNasabah) {
    val pinjam = item.mutasi.jenis == "PINJAM"
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = item.nasabah.nama,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = labelJenis(item.mutasi.jenis) +
                    item.mutasi.catatan?.takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = (if (pinjam) "+" else "-") + CurrencyFormatter.format(item.mutasi.nominal),
            style = MaterialTheme.typography.titleMedium,
            color = if (pinjam) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.primary
        )
    }
}

private fun labelJenis(jenis: String): String = when (jenis) {
    "PINJAM" -> "Kasbon"
    "BAYAR_TUNAI" -> "Bayar Tunai"
    "POTONG_PEMBAGIAN" -> "Potong Bagi Hasil"
    else -> jenis
}
