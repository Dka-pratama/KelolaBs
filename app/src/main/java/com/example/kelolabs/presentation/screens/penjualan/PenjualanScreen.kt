package com.example.kelolabs.presentation.screens.penjualan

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.kelolabs.presentation.components.AppHeader
import com.example.kelolabs.presentation.components.EmptyState
import com.example.kelolabs.presentation.components.ErrorMessage
import com.example.kelolabs.presentation.components.KartuDaftar
import com.example.kelolabs.presentation.navigation.Routes
import com.example.kelolabs.presentation.viewmodel.PenjualanViewModel
import com.example.kelolabs.utils.WeightFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PenjualanScreen(
    navController: NavHostController,
    viewModel: PenjualanViewModel = viewModel()
) {
    val stokPerKategori by viewModel.stokPerKategori.collectAsState()
    val kategoriTerpilih by viewModel.kategoriTerpilih.collectAsState()
    val beratInput by viewModel.beratInput.collectAsState()
    val resetTeksBerat by viewModel.resetTeksBerat.collectAsState()
    val error by viewModel.error.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    val totalBerat = kategoriTerpilih.sumOf { beratInput[it] ?: 0L }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { AppHeader() },
        bottomBar = {
            if (stokPerKategori.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(16.dp)
                ) {
                    TotalBeratPenjualanSection(
                        totalBerat = totalBerat,
                        bisaLanjut = totalBerat > 0L && !isLoading,
                        onJualSemua = { viewModel.jualSemua() },
                        onLanjut = { navController.navigate(Routes.PENJUALAN_ATUR_HARGA) }
                    )
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Penjualan ke BSB",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            error?.let { item { ErrorMessage(it) } }

            if (stokPerKategori.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillParentMaxHeight(0.6f)
                    ) {
                        EmptyState(
                            message = "Tidak ada stok untuk dijual. Tambah setoran dulu.",
                            icon = Icons.Default.ShoppingCart
                        )
                    }
                }
            } else {
                items(stokPerKategori, key = { it.kategoriId }) { stok ->
                    val dipilih = stok.kategoriId in kategoriTerpilih

                    KategoriPenjualanCard(
                        stok = stok,
                        dipilih = dipilih,
                        beratGram = beratInput[stok.kategoriId] ?: 0L,
                        resetTeks = resetTeksBerat,
                        onToggle = { viewModel.toggleKategori(stok.kategoriId) },
                        onBerat = { viewModel.setBerat(stok.kategoriId, it) }
                    )
                }
            }
        }
    }
}

@Composable
private fun KategoriPenjualanCard(
    stok: StokKategori,
    dipilih: Boolean,
    beratGram: Long,
    resetTeks: Int,
    onToggle: () -> Unit,
    onBerat: (Long) -> Unit
) {
    var teksBerat by remember(stok.kategoriId, resetTeks) {
        mutableStateOf(if (beratGram > 0L) WeightFormatter.formatAngka(beratGram) else "")
    }

    Card(
        onClick = onToggle,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(
            width = if (dipilih) 2.dp else 1.dp,
            color = if (dipilih) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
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
                    text = "Tersedia: ${WeightFormatter.format(stok.totalBeratGram)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (dipilih) {
                OutlinedTextField(
                    value = teksBerat,
                    onValueChange = {
                        teksBerat = it
                        onBerat(WeightFormatter.kgToGram(WeightFormatter.parseKg(it) ?: 0.0))
                    },
                    label = { Text("Berat (kg)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            }
        }
    }
}

@Composable
private fun TotalBeratPenjualanSection(
    totalBerat: Long,
    bisaLanjut: Boolean,
    onJualSemua: () -> Unit,
    onLanjut: () -> Unit
) {
    KartuDaftar {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total Berat Dijual",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = WeightFormatter.format(totalBerat),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onJualSemua,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Text("Jual Semua")
                }
                Button(
                    onClick = onLanjut,
                    modifier = Modifier.weight(1f),
                    enabled = bisaLanjut,
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Text("Lanjut Atur Harga")
                }
            }
        }
    }
}
