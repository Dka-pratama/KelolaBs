package com.example.kelolabs.presentation.screens.penjualan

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.kelolabs.domain.usecase.StokKategori
import com.example.kelolabs.presentation.components.ContextualHeader
import com.example.kelolabs.presentation.components.KartuDaftar
import com.example.kelolabs.presentation.navigation.Routes
import com.example.kelolabs.presentation.viewmodel.PenjualanViewModel
import com.example.kelolabs.utils.DateFormatter
import com.example.kelolabs.utils.WeightFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AturHargaJualScreen(
    navController: NavHostController,
    viewModel: PenjualanViewModel = viewModel()
) {
    val stokPerKategori by viewModel.stokPerKategori.collectAsState()
    val kategoriTerpilih by viewModel.kategoriTerpilih.collectAsState()
    val beratInput by viewModel.beratInput.collectAsState()
    val hargaInput by viewModel.hargaInput.collectAsState()
    val preview by viewModel.preview.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    val items = stokPerKategori.filter { stok ->
        stok.kategoriId in kategoriTerpilih && (beratInput[stok.kategoriId] ?: 0L) > 0L
    }
    val semuaHargaValid = items.isNotEmpty() && items.all { (hargaInput[it.kategoriId] ?: 0L) > 0L }
    val bisaLanjut = semuaHargaValid && preview != null && !isLoading

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ContextualHeader(
                title = "Atur Harga Jual",
                subtitle = DateFormatter.formatTanggal(System.currentTimeMillis()),
                onBack = { navController.popBackStack() }
            )
        }
    ) { paddingValues ->
        if (items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Tidak ada item penjualan. Kembali dan pilih kategori.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items, key = { it.kategoriId }) { stok ->
                HargaJualCard(
                    stok = stok,
                    beratGram = beratInput[stok.kategoriId] ?: 0L,
                    hargaAwal = hargaInput[stok.kategoriId] ?: stok.hargaPerKg,
                    onHarga = { viewModel.setHarga(stok.kategoriId, it) }
                )
            }
            item {
                Button(
                    onClick = { navController.navigate(Routes.PENJUALAN_KONFIRMASI) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = bisaLanjut
                ) {
                    Text("Lanjut ke Konfirmasi")
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HargaJualCard(
    stok: StokKategori,
    beratGram: Long,
    hargaAwal: Long,
    onHarga: (Long) -> Unit
) {
    var teksHarga by remember(stok.kategoriId) {
        mutableStateOf(if (hargaAwal > 0L) hargaAwal.toString() else "")
    }

    KartuDaftar {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stok.namaKategori,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = WeightFormatter.format(beratGram),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            OutlinedTextField(
                value = teksHarga,
                onValueChange = { input ->
                    val bersih = input.filter { it.isDigit() }
                    teksHarga = bersih
                    onHarga(bersih.toLongOrNull() ?: 0L)
                },
                label = { Text("Harga Jual (Rp/kg)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
        }
    }
}
