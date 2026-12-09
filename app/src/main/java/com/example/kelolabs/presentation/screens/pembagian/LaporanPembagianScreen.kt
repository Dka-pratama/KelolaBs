package com.example.kelolabs.presentation.screens.pembagian

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.kelolabs.presentation.components.ContextualHeader
import com.example.kelolabs.presentation.components.KartuDaftar
import com.example.kelolabs.presentation.components.PilihTahun
import com.example.kelolabs.presentation.components.StatusPembayaranBadge
import com.example.kelolabs.presentation.viewmodel.PembagianViewModel
import com.example.kelolabs.utils.CurrencyFormatter
import java.util.Calendar

@Composable
fun LaporanPembagianScreen(
    navController: NavHostController,
    viewModel: PembagianViewModel = viewModel()
) {
    val periodeList by viewModel.periodeList.collectAsState()
    val pembagianList by viewModel.pembagianList.collectAsState()
    val preview by viewModel.preview.collectAsState()
    val tahun by viewModel.tahunDipilih.collectAsState()
    val tahunPenjualan by viewModel.tahunPenjualan.collectAsState()

    LaunchedEffect(tahun) {
        viewModel.muatTahun()
    }

    val periode = periodeList.find { it.tahun == tahun }
    val tahunTersedia = remember(periodeList, tahunPenjualan) {
        (periodeList.map { it.tahun } + tahunPenjualan + Calendar.getInstance().get(Calendar.YEAR))
            .distinct()
            .sortedDescending()
    }
    val totalGross = periode?.totalGross ?: preview?.totalGross ?: 0L
    val bagianPengelola = periode?.bagianPengelola ?: preview?.bagianPengelola ?: 0L
    val bagianNasabah = periode?.bagianNasabah ?: preview?.bagianNasabah ?: 0L

    val sudahDibayar = pembagianList.filter { it.pembagian.statusPembayaran == "PAID" }
    val belumDibayar = pembagianList.filter { it.pembagian.statusPembayaran != "PAID" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ContextualHeader(
            title = "Laporan Pembagian Hasil",
            subtitle = "Tahun Buku $tahun",
            onBack = { navController.popBackStack() }
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                PilihTahun(
                    tahun = tahun,
                    pilihan = tahunTersedia,
                    onPilih = { viewModel.pilihTahun(it) }
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Total Pendapatan Tahunan",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = CurrencyFormatter.format(totalGross),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            KolomNilai(
                                label = "Bagian Pengelola",
                                nilai = CurrencyFormatter.format(bagianPengelola),
                                utama = false,
                                modifier = Modifier.weight(1f)
                            )
                            KolomNilai(
                                label = "Bagian Nasabah",
                                nilai = CurrencyFormatter.format(bagianNasabah),
                                utama = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Rekap Penyaluran Nasabah",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    KartuDaftar {
                        BarisPenyaluran(
                            judul = "Sudah Dibayarkan",
                            jumlahNasabah = sudahDibayar.size,
                            nominal = sudahDibayar.sumOf { it.pembagian.jumlahDiterima },
                            lunas = true
                        )
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        )
                        BarisPenyaluran(
                            judul = "Menunggu Pembayaran",
                            jumlahNasabah = belumDibayar.size,
                            nominal = belumDibayar.sumOf { it.pembagian.jumlahDiterima },
                            lunas = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KolomNilai(
    label: String,
    nilai: String,
    utama: Boolean,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = nilai,
            style = MaterialTheme.typography.titleMedium,
            color = if (utama) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun BarisPenyaluran(
    judul: String,
    jumlahNasabah: Int,
    nominal: Long,
    lunas: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = judul,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "$jumlahNasabah nasabah",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = CurrencyFormatter.format(nominal),
                style = MaterialTheme.typography.titleMedium,
                color = if (lunas) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface
            )
            StatusPembayaranBadge(lunas = lunas)
        }
    }
}
