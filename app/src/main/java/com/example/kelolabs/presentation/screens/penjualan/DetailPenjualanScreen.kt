package com.example.kelolabs.presentation.screens.penjualan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.kelolabs.data.entity.PenjualanDenganDetail
import com.example.kelolabs.presentation.components.ConfirmDialog
import com.example.kelolabs.presentation.components.ContextualHeader
import com.example.kelolabs.presentation.components.ErrorMessage
import com.example.kelolabs.presentation.components.KartuDaftar
import com.example.kelolabs.presentation.viewmodel.PenjualanViewModel
import com.example.kelolabs.ui.theme.OnSuccessContainer
import com.example.kelolabs.ui.theme.SuccessContainer
import com.example.kelolabs.utils.CurrencyFormatter
import com.example.kelolabs.utils.DateFormatter
import com.example.kelolabs.utils.WeightFormatter

@Composable
fun DetailPenjualanScreen(
    navController: NavHostController,
    penjualanId: Long?,
    viewModel: PenjualanViewModel = viewModel()
) {
    val semua by viewModel.riwayat.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    var showConfirmBatal by remember { mutableStateOf(false) }
    val item = remember(semua, penjualanId) {
        semua.firstOrNull { it.penjualan.id == penjualanId }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ContextualHeader(
            title = "Detail Penjualan",
            subtitle = item?.let { DateFormatter.formatTanggal(it.penjualan.tanggal) } ?: "",
            onBack = { navController.popBackStack() }
        )

        if (item == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "Penjualan tidak ditemukan",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            return@Column
        }

        val totalGram = remember(item) { item.details.sumOf { it.totalBerat } }

        if (showConfirmBatal) {
            ConfirmDialog(
                title = "Batalkan Penjualan",
                message = "Penjualan ${item.penjualan.nomorTransaksi} akan dibatalkan dan sampahnya kembali tersedia untuk dijual.",
                confirmText = "Batalkan",
                onConfirm = {
                    showConfirmBatal = false
                    viewModel.batalkanPenjualan(item.penjualan.id)
                },
                onDismiss = { showConfirmBatal = false }
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            error?.let { pesan ->
                item { ErrorMessage(pesan) }
            }
            item {
                KartuTotal(item = item, totalGram = totalGram)
            }
            item {
                KartuInfo(item)
            }
            item {
                BagianRincian(item)
            }
            if (item.penjualan.status == "COMPLETED") {
                item {
                    OutlinedButton(
                        onClick = { showConfirmBatal = true },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading
                    ) {
                        Text(
                            text = "Batalkan Penjualan",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KartuTotal(item: PenjualanDenganDetail, totalGram: Long) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Total Penjualan ke BSB",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
            )
            Text(
                text = CurrencyFormatter.format(item.penjualan.totalPenjualan),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Text(
                text = "${WeightFormatter.formatRingkas(totalGram)} • ${item.details.size} kategori sampah",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
            )
        }
    }
}

@Composable
private fun KartuInfo(item: PenjualanDenganDetail) {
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
            BarisInfo("Tanggal", DateFormatter.formatTanggal(item.penjualan.tanggal))
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
            )
            BarisInfo("Tujuan", "Bank Sampah Induk (BSB)")
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Status Pembayaran",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                val status = item.penjualan.status
                Surface(
                    color = if (status == "COMPLETED") SuccessContainer
                    else MaterialTheme.colorScheme.errorContainer,
                    contentColor = if (status == "COMPLETED") OnSuccessContainer
                    else MaterialTheme.colorScheme.onErrorContainer,
                    shape = CircleShape
                ) {
                    Text(
                        text = when (status) {
                            "COMPLETED" -> "Lunas"
                            "VOID" -> "Dibatalkan"
                            else -> status
                        },
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BarisInfo(label: String, nilai: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = nilai,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun BagianRincian(item: PenjualanDenganDetail) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Rincian Kategori Terjual",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        KartuDaftar {
            item.details.forEachIndexed { index, detail ->
                if (index > 0) {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    )
                }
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
                            text = detail.namaKategoriSnapshot,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = WeightFormatter.formatRingkas(detail.totalBerat),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = CurrencyFormatter.format(detail.subtotal),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
