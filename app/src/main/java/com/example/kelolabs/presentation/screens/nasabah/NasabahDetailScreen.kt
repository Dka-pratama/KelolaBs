package com.example.kelolabs.presentation.screens.nasabah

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.kelolabs.data.entity.DetailSetoranDenganInfo
import com.example.kelolabs.data.entity.NasabahEntity
import com.example.kelolabs.presentation.components.ConfirmDialog
import com.example.kelolabs.presentation.components.ContextualHeader
import com.example.kelolabs.presentation.components.DaftarBaris
import com.example.kelolabs.presentation.components.ErrorMessage
import com.example.kelolabs.presentation.components.InfoRow
import com.example.kelolabs.presentation.components.KartuDaftar
import com.example.kelolabs.presentation.components.PemisahDaftar
import com.example.kelolabs.presentation.components.TombolFab
import com.example.kelolabs.presentation.navigation.navigateToNasabahEdit
import com.example.kelolabs.presentation.viewmodel.NasabahDetailState
import com.example.kelolabs.presentation.viewmodel.NasabahViewModel
import com.example.kelolabs.utils.CurrencyFormatter
import com.example.kelolabs.utils.DateFormatter
import com.example.kelolabs.utils.WeightFormatter


private data class TransaksiSetoran(
    val waktu: Long,
    val beratGram: Long,
    val kategori: String,
    val nilaiRupiah: Long,
    val jumlahTerjual: Int,
    val jumlahTotal: Int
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
    val error by viewModel.error.collectAsState()
    var showConfirmNonaktif by remember { mutableStateOf(false) }
    var showConfirmHapus by remember { mutableStateOf(false) }
    var showKasbon by remember { mutableStateOf(false) }
    var kasbonText by remember { mutableStateOf("") }
    var showBayar by remember { mutableStateOf(false) }
    var bayarText by remember { mutableStateOf("") }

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

    if (showConfirmHapus) {
        ConfirmDialog(
            title = "Hapus Nasabah",
            message = "Nasabah ${nasabah?.nama} akan dihapus permanen. Hanya bisa jika tidak ada transaksi sama sekali.",
            onConfirm = {
                nasabahId?.let { id ->
                    viewModel.hapusNasabah(id) { navController.popBackStack() }
                }
                showConfirmHapus = false
            },
            onDismiss = { showConfirmHapus = false }
        )
    }

    if (showKasbon && nasabahId != null) {
        val nominal = kasbonText.toLongOrNull() ?: 0L
        NominalSheet(
            judul = "Isi Kasbon",
            nilai = kasbonText,
            onNilaiChange = { kasbonText = it },
            onDismiss = { showKasbon = false; kasbonText = "" },
            onSimpan = {
                if (nominal > 0L) {
                    viewModel.tambahKasbon(nasabahId, nominal)
                    showKasbon = false
                    kasbonText = ""
                }
            },
            enabled = nominal > 0L
        )
    }

    if (showBayar && nasabahId != null) {
        val nominal = bayarText.toLongOrNull() ?: 0L
        NominalSheet(
            judul = "Bayar Hutang",
            info = "Sisa hutang: ${CurrencyFormatter.format(detail.kasbon)}",
            nilai = bayarText,
            onNilaiChange = { bayarText = it },
            onDismiss = { showBayar = false; bayarText = "" },
            onSimpan = {
                if (nominal in 1..detail.kasbon) {
                    viewModel.bayarHutang(nasabahId, nominal)
                    showBayar = false
                    bayarText = ""
                }
            },
            enabled = nominal in 1..detail.kasbon
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            if (nasabahId != null) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TombolFab(
                        onClick = { showBayar = true },
                        text = "Bayar Hutang",
                        icon = Icons.Default.CheckCircle
                    )
                    TombolFab(
                        onClick = { showKasbon = true },
                        text = "Kasbon",
                        icon = Icons.Default.Payments
                    )
                    TombolFab(
                        onClick = { navController.navigateToNasabahEdit(nasabahId) },
                        text = "Edit",
                        icon = Icons.Default.Edit,
                        containerColor = Color(0xFF1565C0),
                        contentColor = Color.White
                    )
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
                val transaksi = kelompokkanSetoran(detail.setoran, detail.nilaiPerSetoran)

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
                    error?.let { item { ErrorMessage(it) } }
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
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        nasabahId?.let { viewModel.aktifkanNasabah(it) }
                                        navController.popBackStack()
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Aktifkan Nasabah")
                                }
                                OutlinedButton(
                                    onClick = { showConfirmHapus = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.error
                                    )
                                ) {
                                    Text("Hapus Nasabah")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NominalSheet(
    judul: String,
    nilai: String,
    onNilaiChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSimpan: () -> Unit,
    enabled: Boolean,
    info: String? = null
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = judul,
                style = MaterialTheme.typography.titleMedium
            )
            if (info != null) {
                Text(
                    text = info,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            OutlinedTextField(
                value = nilai,
                onValueChange = { input -> onNilaiChange(input.filter(Char::isDigit)) },
                label = { Text("Nominal (Rp)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            Button(
                onClick = onSimpan,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Simpan")
            }
        }
    }
}

@Composable
private fun ProfileCard(nasabah: NasabahEntity, detail: NasabahDetailState) {
    KartuDaftar {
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
                            "RT ${"%03d".format(nasabah.rt)} / RW ${"%03d".format(nasabah.rw)}"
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

            PemisahDaftar()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatColumn(
                    label = "Total Berat Setoran",
                    value = WeightFormatter.format(detail.totalBeratGram),
                    modifier = Modifier.weight(1f)
                )
                StatColumn(
                    label = "Saldo tersedia",
                    value = CurrencyFormatter.format(detail.tabunganBersih),
                    modifier = Modifier.weight(1f)
                )
                StatColumn(
                    label = "Kasbon",
                    value = CurrencyFormatter.format(detail.kasbon),
                    modifier = Modifier.weight(1f)
                )
            }

            PemisahDaftar()

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                InfoRow(
                    "Tabungan",
                    CurrencyFormatter.format(detail.totalTabungan - detail.potongan)
                )
                InfoRow("Sisa bawa belum terpakai", CurrencyFormatter.format(detail.sisaBawa))
                InfoRow("NIK", nasabah.nik.orEmpty().ifBlank { "-" })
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
    KartuDaftar {
        if (transaksi.isEmpty()) {
            Text(
                text = "Belum ada setoran",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp)
            )
        } else {
            transaksi.forEachIndexed { index, item ->
                DaftarBaris(index) {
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
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "+${WeightFormatter.format(item.beratGram)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = when {
                                    item.jumlahTerjual == 0 -> "Belum dijual"
                                    item.jumlahTerjual < item.jumlahTotal ->
                                        "${CurrencyFormatter.format(item.nilaiRupiah)} (sebagian)"
                                    else -> CurrencyFormatter.format(item.nilaiRupiah)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun kelompokkanSetoran(
    setoran: List<DetailSetoranDenganInfo>,
    nilai: Map<Long, Long>
): List<TransaksiSetoran> {
    return setoran
        .groupBy { it.detail.sesiId }
        .values
        .map { rows ->
            val terjual = rows.filter { it.detail.id in nilai }
            TransaksiSetoran(
                waktu = rows.maxOf { it.detail.createdAt },
                beratGram = rows.sumOf { it.detail.beratGram },
                kategori = rows.map { it.kategori.namaKategori }.distinct().joinToString(", "),
                nilaiRupiah = terjual.sumOf { nilai[it.detail.id] ?: 0L },
                jumlahTerjual = terjual.size,
                jumlahTotal = rows.size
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
