package com.example.kelolabs.presentation.screens.setoran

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
import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.kelolabs.data.entity.DetailSetoranDenganInfo
import com.example.kelolabs.presentation.components.ContextualHeader
import com.example.kelolabs.presentation.components.DaftarBaris
import com.example.kelolabs.presentation.components.FilterRentangTanggal
import com.example.kelolabs.presentation.components.KartuDaftar
import com.example.kelolabs.presentation.components.KartuRingkasan
import com.example.kelolabs.presentation.components.TombolExportLaporan
import com.example.kelolabs.presentation.navigation.navigateToSetoranRiwayatDetail
import com.example.kelolabs.presentation.viewmodel.SetoranViewModel
import com.example.kelolabs.utils.BagianLaporan
import com.example.kelolabs.utils.DateFormatter
import com.example.kelolabs.utils.LaporanEkspor
import com.example.kelolabs.utils.WeightFormatter

private data class RiwayatTanggal(
    val hari: Long,
    val jumlahTransaksi: Int,
    val jumlahNasabah: Int,
    val totalGram: Long
)

@Composable
fun RiwayatSetoranScreen(
    navController: NavHostController,
    viewModel: SetoranViewModel = viewModel()
) {
    val semua by viewModel.riwayat.collectAsState()
    val hariIni = remember { DateFormatter.awalHari(System.currentTimeMillis()) }
    var dari by remember { mutableStateOf(DateFormatter.awalBulan(hariIni)) }
    var sampai by remember { mutableStateOf(hariIni) }

    val rows = remember(semua, dari, sampai) {
        val awal = minOf(dari, sampai)
        val akhir = maxOf(dari, sampai)
        semua.filter {
            val hari = DateFormatter.awalHari(it.detail.createdAt)
            hari in awal..akhir
        }
    }
    val perTanggal = remember(rows) { ringkasPerTanggal(rows) }
    val rekap = remember(rows) { rekapPerKategori(rows) }
    val totalGram = remember(rows) { rows.sumOf { it.detail.beratGram } }
    val totalTransaksi = remember(rows) { rows.map { it.detail.sesiId }.distinct().size }
    val periode = DateFormatter.labelPeriode(dari, sampai)
    val laporan = remember(periode, rekap, perTanggal, totalGram, totalTransaksi) {
        LaporanEkspor(
            judul = "Laporan Setoran",
            subjudul = "Periode $periode",
            namaFile = "laporan-setoran",
            ringkasan = listOf(
                "Total Berat Masuk" to WeightFormatter.format(totalGram),
                "Jumlah Transaksi" to totalTransaksi.toString()
            ),
            bagian = listOf(
                BagianLaporan(
                    judul = "Rekap Setoran per Kategori",
                    header = listOf("Kategori", "Berat"),
                    baris = rekap.map { listOf(it.first, WeightFormatter.format(it.second)) },
                    bobotKolom = listOf(3f, 1f)
                ),
                BagianLaporan(
                    judul = "Setoran per Tanggal",
                    header = listOf("Tanggal", "Transaksi", "Nasabah", "Total Berat"),
                    baris = perTanggal.map {
                        listOf(
                            DateFormatter.formatTanggal(it.hari),
                            it.jumlahTransaksi.toString(),
                            it.jumlahNasabah.toString(),
                            WeightFormatter.format(it.totalGram)
                        )
                    },
                    bobotKolom = listOf(2.2f, 1f, 1f, 1.4f)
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
            title = "Laporan Setoran",
            subtitle = "Periode $periode",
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
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KartuRingkasan(
                        label = "Total Berat Masuk",
                        nilai = WeightFormatter.format(totalGram),
                        warnaNilai = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    KartuRingkasan(
                        label = "Jumlah Transaksi",
                        nilai = totalTransaksi.toString(),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (rows.isEmpty()) {
                item {
                    Text(
                        text = "Tidak ada setoran pada periode ini",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp)
                    )
                }
            }

            if (rekap.isNotEmpty()) {
                item {
                    BagianRekap(rekap)
                }
            }

            if (perTanggal.isNotEmpty()) {
                item {
                    BagianTanggal(
                        daftar = perTanggal,
                        onClick = { navController.navigateToSetoranRiwayatDetail(it) }
                    )
                }
            }
        }
    }
}

@Composable
private fun BagianRekap(rekap: List<Pair<String, Long>>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Rekap Setoran per Kategori",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        KartuDaftar {
            rekap.forEachIndexed { index, (nama, gram) ->
                DaftarBaris(index) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = nama,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = WeightFormatter.format(gram),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BagianTanggal(daftar: List<RiwayatTanggal>, onClick: (Long) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Setoran per Tanggal",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        KartuDaftar {
            daftar.forEachIndexed { index, item ->
                DaftarBaris(index) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onClick(item.hari) }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = DateFormatter.formatTanggal(item.hari),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${item.jumlahTransaksi} transaksi • ${item.jumlahNasabah} nasabah",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = WeightFormatter.format(item.totalGram),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun ringkasPerTanggal(rows: List<DetailSetoranDenganInfo>): List<RiwayatTanggal> {
    return rows
        .groupBy { DateFormatter.awalHari(it.detail.createdAt) }
        .map { (hari, isi) ->
            RiwayatTanggal(
                hari = hari,
                jumlahTransaksi = isi.map { it.detail.sesiId }.distinct().size,
                jumlahNasabah = isi.map { it.detail.nasabahId }.distinct().size,
                totalGram = isi.sumOf { it.detail.beratGram }
            )
        }
        .sortedByDescending { it.hari }
}

private fun rekapPerKategori(rows: List<DetailSetoranDenganInfo>): List<Pair<String, Long>> {
    return rows
        .groupBy { it.kategori.id }
        .map { (_, isi) -> isi.first().kategori.namaKategori to isi.sumOf { it.detail.beratGram } }
        .sortedByDescending { it.second }
}
