package com.example.kelolabs.presentation.screens.nasabah

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.kelolabs.data.entity.DetailSetoranDenganInfo
import com.example.kelolabs.data.entity.NasabahEntity
import com.example.kelolabs.presentation.components.ConfirmDialog
import com.example.kelolabs.presentation.components.ContextualHeader
import com.example.kelolabs.presentation.components.InfoRow
import com.example.kelolabs.presentation.navigation.navigateToNasabahEdit
import com.example.kelolabs.presentation.viewmodel.NasabahDetailState
import com.example.kelolabs.presentation.viewmodel.NasabahViewModel
import com.example.kelolabs.utils.DateFormatter
import com.example.kelolabs.utils.WeightFormatter

private data class TransaksiSetoran(
    val waktu: Long,
    val beratGram: Long,
    val kategori: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NasabahDetailScreen(
    navController: NavHostController,
    nasabahId: Long?,
    viewModel: NasabahViewModel = viewModel()
) {
    val nasabah by viewModel.selectedNasabah.collectAsState()
    val detail by viewModel.detail.collectAsState()
    var showConfirmNonaktif by remember { mutableStateOf(false) }

    LaunchedEffect(nasabahId) {
        nasabahId?.let { viewModel.pilihNasabah(it) }
    }

    if (showConfirmNonaktif) {
        ConfirmDialog(
            title = "Nonaktifkan Nasabah",
            message = "Nasabah ${nasabah?.nama} akan dinonaktifkan. Riwayat transaksi tetap tersimpan.",
            onConfirm = {
                nasabahId?.let { viewModel.nonaktifkanNasabah(it) }
                showConfirmNonaktif = false
                navController.popBackStack()
            },
            onDismiss = { showConfirmNonaktif = false }
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            if (nasabahId != null) {
                FloatingActionButton(
                    onClick = { navController.navigateToNasabahEdit(nasabahId) }
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit")
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            ContextualHeader(
                title = "Detail Nasabah",
                subtitle = nasabah?.let { "NSB-%03d".format(it.id) } ?: "-",
                onBack = { navController.popBackStack() }
            )

            nasabah?.let { n ->
                val transaksi = kelompokkanSetoran(detail.setoran)

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 16.dp,
                        bottom = 96.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    item { ProfileCard(nasabah = n, detail = detail) }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Riwayat Setoran",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (transaksi.isNotEmpty()) {
                                Text(
                                    text = "${transaksi.size} transaksi terakhir",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    item {
                        RiwayatCard(transaksi = transaksi)
                    }

                    if (n.isActive) {
                        item {
                            Button(
                                onClick = { showConfirmNonaktif = true },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error
                                )
                            ) {
                                Text("Nonaktifkan Nasabah")
                            }
                        }
                    } else {
                        item {
                            Button(
                                onClick = {
                                    nasabahId?.let { viewModel.aktifkanNasabah(it) }
                                    navController.popBackStack()
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Aktifkan Nasabah")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileCard(nasabah: NasabahEntity, detail: NasabahDetailState) {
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
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = inisial(nasabah.nama),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = nasabah.nama,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = listOfNotNull(
                            nasabah.alamat?.takeIf { it.isNotBlank() },
                            "RT ${nasabah.rt} / RW ${nasabah.rw}"
                        ).joinToString(", "),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = listOfNotNull(
                            nasabah.noHp,
                            "Bergabung ${DateFormatter.formatBulanTahunSingkat(nasabah.createdAt)}"
                        ).joinToString(" • "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
            )

            StatColumn(
                label = "Total Berat Setoran",
                value = WeightFormatter.formatRingkas(detail.totalBeratGram)
            )

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                InfoRow("NIK", nasabah.nik?.toString() ?: "-")
                InfoRow("DTKS", if (nasabah.dtks) "Ya" else "Tidak")
                InfoRow("Status", if (nasabah.isActive) "Aktif" else "Nonaktif")
            }
        }
    }
}

@Composable
private fun StatColumn(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RiwayatCard(transaksi: List<TransaksiSetoran>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        if (transaksi.isEmpty()) {
            Text(
                text = "Belum ada setoran",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp)
            )
        } else {
            Column {
                transaksi.forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = DateFormatter.formatTanggal(item.waktu),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = item.kategori,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "+${WeightFormatter.formatRingkas(item.beratGram)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (index != transaksi.lastIndex) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        )
                    }
                }
            }
        }
    }
}

// Satu transaksi = satu sesi setoran (bisa berisi beberapa kategori).
private fun kelompokkanSetoran(setoran: List<DetailSetoranDenganInfo>): List<TransaksiSetoran> {
    return setoran
        .groupBy { it.detail.sesiId }
        .values
        .map { rows ->
            TransaksiSetoran(
                waktu = rows.maxOf { it.detail.createdAt },
                beratGram = rows.sumOf { it.detail.beratGram },
                kategori = rows.map { it.kategori.namaKategori }.distinct().joinToString(", ")
            )
        }
        .sortedByDescending { it.waktu }
        .take(3)
}

private fun inisial(nama: String): String {
    return nama.split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .map { it.first().uppercaseChar() }
        .joinToString("")
}
