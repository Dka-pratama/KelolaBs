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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.kelolabs.data.entity.PembagianDenganNasabah
import com.example.kelolabs.presentation.components.ConfirmDialog
import com.example.kelolabs.presentation.components.ContextualHeader
import com.example.kelolabs.presentation.components.ErrorMessage
import com.example.kelolabs.presentation.components.KartuDaftar
import com.example.kelolabs.presentation.components.PilihTahun
import com.example.kelolabs.presentation.components.StatusPembayaranBadge
import com.example.kelolabs.presentation.viewmodel.PembagianViewModel
import com.example.kelolabs.ui.theme.OnSuccessContainer
import com.example.kelolabs.ui.theme.SuccessContainer
import com.example.kelolabs.utils.CurrencyFormatter
import com.example.kelolabs.utils.WeightFormatter
import java.util.Calendar

@Composable
fun PembagianScreen(
    navController: NavHostController,
    viewModel: PembagianViewModel = viewModel()
) {
    val periodeList by viewModel.periodeList.collectAsState()
    val pembagianList by viewModel.pembagianList.collectAsState()
    val preview by viewModel.preview.collectAsState()
    val jumlahNasabah by viewModel.jumlahNasabah.collectAsState()
    val error by viewModel.error.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val tahun by viewModel.tahunDipilih.collectAsState()
    val tahunPenjualan by viewModel.tahunPenjualan.collectAsState()
    var showConfirmTutup by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(tahun) {
        viewModel.muatTahun()
    }

    val periode = periodeList.find { it.tahun == tahun }
    val tahunKosong = preview?.totalGross == 0L
    val tahunTersedia = remember(periodeList, tahunPenjualan) {
        (periodeList.map { it.tahun } + tahunPenjualan + Calendar.getInstance().get(Calendar.YEAR))
            .distinct()
            .sortedDescending()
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ContextualHeader(
            title = "Pembagian Hasil Tahunan",
            subtitle = "Periode Tahun Buku $tahun",
            onBack = { navController.popBackStack() }
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            error?.let { pesan ->
                item { ErrorMessage(pesan) }
            }

            item {
                PilihTahun(
                    tahun = tahun,
                    pilihan = tahunTersedia,
                    onPilih = { viewModel.pilihTahun(it) }
                )
            }

            preview?.takeIf { it.totalGross > 0L }?.let { p ->
                item {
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
                                text = "Total Pendapatan Penjualan $tahun",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                            )
                            Text(
                                text = CurrencyFormatter.format(p.totalGross),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Text(
                                text = "Dari $jumlahNasabah nasabah aktif",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                            )
                        }
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        KartuPorsi(
                            label = "Pengelola",
                            persen = "${p.persenPengelola}%",
                            nilai = p.bagianPengelola,
                            utama = false,
                            modifier = Modifier.weight(1f)
                        )
                        KartuPorsi(
                            label = "Nasabah",
                            persen = "${100 - p.persenPengelola}%",
                            nilai = p.bagianNasabah,
                            utama = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (periode?.status != "CLOSED") {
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
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Daftar Pembagian Hasil",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Status pembayaran",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (pembagianList.isEmpty()) {
                item {
                    Text(
                        text = if (tahunKosong) "Belum ada penjualan pada tahun $tahun."
                        else "Belum ada pembagian untuk tahun ini. Tekan Hitung & Simpan Pembagian.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                item {
                    KartuDaftar {
                        val urut = remember(pembagianList) {
                            pembagianList.sortedByDescending { it.pembagian.jumlahDiterima }
                        }
                        urut.forEachIndexed { index, item ->
                            if (index > 0) {
                                HorizontalDivider(
                                    thickness = 1.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                )
                            }
                            BarisPembagian(
                                item = item,
                                beratGram = item.pembagian.totalKontribusi,
                                terkunci = periode?.status == "CLOSED",
                                onBayar = { viewModel.catatPembayaran(item.pembagian.id) },
                                onBatal = { viewModel.batalkanPembayaran(item.pembagian.id) }
                            )
                        }
                    }
                }
            }

            periode?.let { p ->
                if (p.status != "CLOSED") {
                    item {
                        OutlinedButton(
                            onClick = { showConfirmTutup = p.id },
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

@Composable
private fun KartuPorsi(
    label: String,
    persen: String,
    nilai: Long,
    utama: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                PilihanBadge(persen, utama)
            }
            Text(
                text = CurrencyFormatter.format(nilai),
                style = MaterialTheme.typography.titleMedium,
                color = if (utama) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun PilihanBadge(teks: String, utama: Boolean) {
    Surface(
        color = if (utama) SuccessContainer
        else MaterialTheme.colorScheme.secondaryContainer,
        contentColor = if (utama) OnSuccessContainer
        else MaterialTheme.colorScheme.onSecondaryContainer,
        shape = CircleShape
    ) {
        Text(
            text = teks,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun BarisPembagian(
    item: PembagianDenganNasabah,
    beratGram: Long,
    terkunci: Boolean,
    onBayar: () -> Unit,
    onBatal: () -> Unit
) {
    val lunas = item.pembagian.statusPembayaran == "PAID"
    val nomor = "NSB-" + item.nasabah.id.toString().padStart(3, '0')
    val sub = if (beratGram > 0) {
        "$nomor • ${WeightFormatter.formatRingkas(beratGram)}"
    } else {
        nomor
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
                text = item.nasabah.nama,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = CurrencyFormatter.format(item.pembagian.jumlahDiterima),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            StatusPembayaranBadge(lunas = lunas)
            if (!terkunci) {
                if (!lunas) {
                    TextButton(onClick = onBayar) {
                        Text(
                            text = "Tandai lunas",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                } else {
                    TextButton(onClick = onBatal) {
                        Text(
                            text = "Batalkan lunas",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
