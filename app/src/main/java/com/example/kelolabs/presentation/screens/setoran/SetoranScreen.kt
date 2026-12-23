package com.example.kelolabs.presentation.screens.setoran

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Recycling
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.kelolabs.presentation.components.ConfirmDialog
import com.example.kelolabs.presentation.components.ContextualHeader
import com.example.kelolabs.presentation.components.EmptyState
import com.example.kelolabs.presentation.components.TambahFab
import com.example.kelolabs.presentation.navigation.navigateToSetoranEdit
import com.example.kelolabs.presentation.navigation.navigateToSetoranForm
import com.example.kelolabs.presentation.viewmodel.SetoranViewModel
import com.example.kelolabs.utils.WeightFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetoranScreen(
    navController: NavHostController,
    viewModel: SetoranViewModel = viewModel()
) {
    val semua by viewModel.riwayat.collectAsState()
    var cari by rememberSaveable { mutableStateOf("") }

    val tampil = remember(semua, cari) {
        if (cari.isBlank()) semua
        else semua.filter { it.nasabah.nama.contains(cari.trim(), ignoreCase = true) }
    }
    val grup = remember(tampil) { kelompokkanPerTanggal(tampil, sisaDiAtas = false) }
    val totalSisa = remember(semua) { semua.sumOf { it.detail.sisaBeratGram } }
    var ubahTerbuka by remember { mutableStateOf(emptyMap<Long, Boolean>()) }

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
            TambahFab(onClick = { navController.navigateToSetoranForm() })
        },
        floatingActionButtonPosition = FabPosition.End
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            ContextualHeader(
                title = "Daftar Setoran",
                subtitle = "Total sisa ${WeightFormatter.format(totalSisa)}",
                onBack = { navController.popBackStack() }
            )

            OutlinedTextField(
                value = cari,
                onValueChange = { cari = it.replace("\n", " ") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                placeholder = { Text("Cari nama nasabah") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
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

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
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
                        val defaultTerbuka = g.kartu.any { it.status != StatusSetoran.TERJUAL }
                        val terbuka = ubahTerbuka[g.hari] ?: defaultTerbuka
                        item(key = "hari-${g.hari}") {
                            GrupHeader(
                                grup = g,
                                tampilkanSisa = false,
                                terbuka = terbuka,
                                onToggle = { ubahTerbuka = ubahTerbuka + (g.hari to !terbuka) }
                            )
                        }
                        if (terbuka) {
                            items(g.kartu, key = { it.key }) { kartu ->
                                val bisaUbah = kartu.status != StatusSetoran.TERJUAL
                                SetoranCard(
                                    kartu = kartu,
                                    tampilkanStatus = true,
                                    onEdit = if (bisaUbah) {
                                        { navController.navigateToSetoranEdit(kartu.sesiId, kartu.nasabahId) }
                                    } else null,
                                    onHapus = if (bisaUbah) {
                                        { hapusTarget = kartu.sesiId to kartu.nasabahId }
                                    } else null
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
