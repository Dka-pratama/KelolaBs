package com.example.kelolabs.presentation.screens.setoran

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Recycling
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.kelolabs.presentation.components.AppHeader
import com.example.kelolabs.presentation.components.EmptyState
import com.example.kelolabs.presentation.navigation.Routes
import com.example.kelolabs.presentation.navigation.navigateToSetoranEdit
import com.example.kelolabs.presentation.navigation.navigateToSetoranForm
import com.example.kelolabs.presentation.navigation.navigateToSetoranRiwayat
import com.example.kelolabs.presentation.viewmodel.SetoranViewModel
import com.example.kelolabs.utils.WeightFormatter
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.kelolabs.presentation.components.ConfirmDialog
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.text.input.ImeAction

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetoranScreen(
    navController: NavHostController,
    viewModel: SetoranViewModel = viewModel()
) {
    val setoran by viewModel.setoranList.collectAsState()
    var cari by rememberSaveable { mutableStateOf("") }

// Hanya untuk tampilan daftar
    val setoranTampil = remember(setoran, cari) {
        if (cari.isBlank()) setoran
        else setoran.filter { it.nasabah.nama.contains(cari.trim(), ignoreCase = true) }
    }
    val grup = remember(setoranTampil) { kelompokkanPerTanggal(setoranTampil, sisaDiAtas = true) }

    val jumlahNasabah = remember(setoran) {
        kelompokkanPerTanggal(setoran, sisaDiAtas = true).sumOf { it.kartu.size }
    }
    val totalGram = setoran.sumOf { it.detail.beratGram }
    var hapusTarget by remember { mutableStateOf<Pair<Long, Long>?>(null) }

    hapusTarget?.let { (sesiId, nasabahId) ->
        ConfirmDialog(
            title = "Hapus Setoran",
            message = "Semua setoran nasabah ini di sesi tersebut akan dihapus. Lanjutkan?",
            onConfirm = {
                viewModel.hapusSetoranNasabah(sesiId, nasabahId)
                hapusTarget = null
            },
            onDismiss = { hapusTarget = null },
            confirmText = "Hapus"
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigateToSetoranForm() }) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Setoran")
            }
        },
        bottomBar = {
            if (setoran.isNotEmpty()) {
                JualBar(
                    totalGram = totalGram,
                    jumlahNasabah = jumlahNasabah,
                    onJual = { navController.navigate(Routes.PENJUALAN) }
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            AppHeader()

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 16.dp,
                    bottom = 96.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Setoran Sampah",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Tumpukan setoran yang belum dijual ke BSB.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { navController.navigateToSetoranRiwayat() }) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = "Riwayat setoran",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = cari,
                        onValueChange = { cari = it.replace("\n", " ") },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Cari nama nasabah") },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null)
                        },
                        trailingIcon = {
                            if (cari.isNotEmpty()) {
                                IconButton(onClick = { cari = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Hapus pencarian")
                                }
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        shape = MaterialTheme.shapes.medium
                    )
                }

                if (grup.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillParentMaxHeight(0.6f)
                        ) {
                            EmptyState(
                                message = if (cari.isBlank())
                                    "Belum ada setoran. Tambah setoran nasabah dulu."
                                else
                                    "Tidak ada setoran atas nama \"${cari.trim()}\".",
                                icon = if (cari.isBlank()) Icons.Default.Recycling else Icons.Default.Search
                            )
                        }
                    }
                } else {
                    grup.forEach { g ->
                        item(key = "hari-${g.hari}") {
                            GrupHeader(g, tampilkanSisa = true)
                        }
                        items(g.kartu, key = { it.key }) { kartu ->
                            SetoranCard(
                                kartu = kartu,
                                onEdit = {
                                    navController.navigateToSetoranEdit(kartu.sesiId, kartu.nasabahId)
                                },
                                onHapus = { hapusTarget = kartu.sesiId to kartu.nasabahId }
                            )
                        }
                    }
                }
            }
        }
    }

}

@Composable
private fun JualBar(
    totalGram: Long,
    jumlahNasabah: Int,
    onJual: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Belum dijual",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "$jumlahNasabah nasabah",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = WeightFormatter.formatRingkas(totalGram),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Button(
                onClick = onJual,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Jual ke BSB")
            }
        }
    }
}
