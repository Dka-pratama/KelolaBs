package com.example.kelolabs.presentation.screens.laporan

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Recycling
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.kelolabs.presentation.components.ContextualHeader
import com.example.kelolabs.presentation.components.KartuDaftar
import com.example.kelolabs.presentation.navigation.navigateTo
import com.example.kelolabs.presentation.navigation.navigateToSetoranRiwayat
import com.example.kelolabs.presentation.navigation.Routes
import com.example.kelolabs.presentation.viewmodel.LaporanViewModel
import com.example.kelolabs.utils.CurrencyFormatter
import com.example.kelolabs.utils.DateFormatter
import com.example.kelolabs.utils.WeightFormatter

@Composable
fun LaporanScreen(
    navController: NavHostController,
    viewModel: LaporanViewModel = viewModel()
) {
    val setoran by viewModel.laporanSetoran.collectAsState()
    val penjualan by viewModel.laporanPenjualan.collectAsState()
    val penjualanSelesai = remember(penjualan) {
        penjualan.filter { it.penjualan.status == "COMPLETED" }
    }

    val jumlahSesi = remember(setoran) { setoran.map { it.detail.sesiId }.distinct().size }
    val totalGram = remember(setoran) { setoran.sumOf { it.detail.beratGram } }
    val totalPenjualan = remember(penjualanSelesai) {
        penjualanSelesai.sumOf { it.penjualan.totalPenjualan }
    }
    val tahun = remember { DateFormatter.getTahun(System.currentTimeMillis()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ContextualHeader(
            title = "Laporan Operasional",
            subtitle = "Periode ${DateFormatter.formatBulanTahun(System.currentTimeMillis())}",
            onBack = { navController.popBackStack() }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                KartuLaporan(
                    icon = Icons.Outlined.Recycling,
                    title = "Laporan Setoran",
                    subtitle = "$jumlahSesi transaksi • ${WeightFormatter.format(totalGram)} masuk",
                    onClick = { navController.navigateToSetoranRiwayat() }
                )
            }
            item {
                KartuLaporan(
                    icon = Icons.Outlined.Storefront,
                    title = "Laporan Penjualan",
                    subtitle = "${penjualanSelesai.size} penjualan BSB • ${CurrencyFormatter.format(totalPenjualan)}",
                    onClick = { navController.navigateTo(Routes.PENJUALAN_RIWAYAT) }
                )
            }
            item {
                KartuLaporan(
                    icon = Icons.Outlined.AccountBalanceWallet,
                    title = "Laporan Keuangan",
                    subtitle = "Riwayat kasbon dan pembayaran",
                    onClick = { navController.navigateTo(Routes.LAPORAN_KEUANGAN) }
                )
            }
            item {
                KartuLaporan(
                    icon = Icons.Outlined.PieChart,
                    title = "Laporan Pembagian Hasil Tahunan",
                    subtitle = "Tahun $tahun • rekap pembagian hasil",
                    onClick = { navController.navigateTo(Routes.LAPORAN_PEMBAGIAN) }
                )
            }
        }
    }
}

@Composable
private fun KartuLaporan(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    KartuDaftar(modifier = Modifier.clickable { onClick() }) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        MaterialTheme.colorScheme.secondaryContainer,
                        MaterialTheme.shapes.medium
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
