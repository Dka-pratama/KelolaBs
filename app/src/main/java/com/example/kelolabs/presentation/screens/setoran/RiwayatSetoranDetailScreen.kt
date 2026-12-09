package com.example.kelolabs.presentation.screens.setoran

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.kelolabs.presentation.components.ContextualHeader
import com.example.kelolabs.presentation.components.EmptyState
import com.example.kelolabs.presentation.viewmodel.SetoranViewModel
import com.example.kelolabs.utils.DateFormatter
import com.example.kelolabs.utils.WeightFormatter

@Composable
fun RiwayatSetoranDetailScreen(
    navController: NavHostController,
    tanggal: Long?,
    viewModel: SetoranViewModel = viewModel()
) {
    val semua by viewModel.riwayat.collectAsState()
    val rows = remember(semua, tanggal) {
        if (tanggal == null) emptyList()
        else semua.filter { DateFormatter.awalHari(it.detail.createdAt) == tanggal }
    }
    val kartu = remember(rows) { kelompokkanSetoran(rows) }
    val totalGram = rows.sumOf { it.detail.beratGram }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ContextualHeader(
            title = if (tanggal != null) DateFormatter.formatTanggal(tanggal) else "Detail Setoran",
            subtitle = "${kartu.size} nasabah • ${WeightFormatter.formatRingkas(totalGram)}",
            onBack = { navController.popBackStack() }
        )

        if (kartu.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize()) {
                EmptyState(
                    message = "Tidak ada setoran di tanggal ini",
                    icon = Icons.Default.History
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(kartu, key = { it.key }) {
                    SetoranCard(it, tampilkanStatus = true)
                }
            }
        }
    }
}
