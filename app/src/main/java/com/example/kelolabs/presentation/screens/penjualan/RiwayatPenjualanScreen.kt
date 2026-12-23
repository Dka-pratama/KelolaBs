package com.example.kelolabs.presentation.screens.penjualan

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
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
import com.example.kelolabs.data.entity.PenjualanDenganDetail
import com.example.kelolabs.presentation.components.ContextualHeader
import com.example.kelolabs.presentation.components.DaftarBaris
import com.example.kelolabs.presentation.components.FilterRentangTanggal
import com.example.kelolabs.presentation.components.KartuDaftar
import com.example.kelolabs.presentation.components.KartuUtama
import com.example.kelolabs.presentation.components.TombolExportLaporan
import com.example.kelolabs.presentation.navigation.navigateToPenjualanDetail
import com.example.kelolabs.presentation.viewmodel.LaporanViewModel
import com.example.kelolabs.utils.BagianLaporan
import com.example.kelolabs.utils.CurrencyFormatter
import com.example.kelolabs.utils.DateFormatter
import com.example.kelolabs.utils.LaporanEkspor
import com.example.kelolabs.utils.WeightFormatter

@Composable
fun RiwayatPenjualanScreen(
    navController: NavHostController,
    viewModel: LaporanViewModel = viewModel()
) {
    val semua by viewModel.laporanPenjualan.collectAsState()
    val hariIni = remember { DateFormatter.awalHari(System.currentTimeMillis()) }
    var dari by remember { mutableStateOf(DateFormatter.awalBulan(hariIni)) }
    var sampai by remember { mutableStateOf(hariIni) }

    val rows = remember(semua, dari, sampai) {
        val awal = minOf(dari, sampai)
        val akhir = maxOf(dari, sampai)
        semua.filter { DateFormatter.awalHari(it.penjualan.tanggal) in awal..akhir }
    }
    val selesai = remember(rows) {
        rows.filter { it.penjualan.status == "COMPLETED" }
    }
    val totalRp = remember(selesai) { selesai.sumOf { it.penjualan.totalPenjualan } }
    val totalGram = remember(selesai) { selesai.sumOf { p -> p.details.sumOf { it.totalBerat } } }
    val periode = DateFormatter.labelPeriode(dari, sampai)
    val laporan = remember(periode, rows, selesai, totalRp, totalGram) {
        LaporanEkspor(
            judul = "Laporan Penjualan",
            subjudul = "Penjualan ke BSB • $periode",
            namaFile = "laporan-penjualan",
            ringkasan = listOf(
                "Total Penjualan" to CurrencyFormatter.format(totalRp),
                "Jumlah Transaksi" to selesai.size.toString(),
                "Total Berat Terjual" to WeightFormatter.format(totalGram)
            ),
            bagian = listOf(
                BagianLaporan(
                    judul = "Riwayat Penjualan ke BSB",
                    header = listOf("Tanggal", "Kategori", "Berat", "Total", "Status"),
                    baris = rows.map { item ->
                        val dibatalkan = item.penjualan.status != "COMPLETED"
                        listOf(
                            DateFormatter.formatTanggal(item.penjualan.tanggal),
                            item.details.joinToString(" & ") { it.namaKategoriSnapshot },
                            WeightFormatter.format(item.details.sumOf { it.totalBerat }),
                            CurrencyFormatter.format(item.penjualan.totalPenjualan),
                            if (dibatalkan) "Dibatalkan" else "Selesai"
                        )
                    },
                    bobotKolom = listOf(1.4f, 2.2f, 1.1f, 1.5f, 1.1f)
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
            title = "Laporan Penjualan",
            subtitle = "Penjualan ke BSB • $periode",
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

            item {
                KartuUtama(
                    label = "Total Penjualan $periode",
                    nilai = CurrencyFormatter.format(totalRp),
                    sub = "${selesai.size} transaksi • ${WeightFormatter.format(totalGram)} terjual ke BSB"
                )
            }

            if (rows.isEmpty()) {
                item {
                    Text(
                        text = "Belum ada penjualan pada periode ini",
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
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Riwayat Penjualan ke BSB",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        KartuDaftar {
                            rows.forEachIndexed { index, item ->
                                DaftarBaris(index) {
                                    BarisPenjualan(
                                        item = item,
                                        onClick = { navController.navigateToPenjualanDetail(item.penjualan.id) }
                                    )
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
private fun BarisPenjualan(item: PenjualanDenganDetail, onClick: () -> Unit) {
    val kategori = item.details.joinToString(" & ") { it.namaKategoriSnapshot }
    val berat = item.details.sumOf { it.totalBerat }
    val dibatalkan = item.penjualan.status != "COMPLETED"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = DateFormatter.formatTanggal(item.penjualan.tanggal),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "$kategori • ${WeightFormatter.format(berat)}" +
                    if (dibatalkan) " • Dibatalkan" else "",
                style = MaterialTheme.typography.labelSmall,
                color = if (dibatalkan) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = CurrencyFormatter.format(item.penjualan.totalPenjualan),
            style = MaterialTheme.typography.titleMedium,
            color = if (dibatalkan) MaterialTheme.colorScheme.onSurfaceVariant
            else MaterialTheme.colorScheme.primary
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}
