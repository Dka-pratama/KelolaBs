package com.example.kelolabs.presentation.screens.laporan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.kelolabs.presentation.components.AppTopBar
import com.example.kelolabs.presentation.components.PenjualanCard
import com.example.kelolabs.presentation.viewmodel.LaporanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaporanScreen(
    navController: NavHostController,
    viewModel: LaporanViewModel = viewModel()
) {
    val laporanPenjualan by viewModel.laporanPenjualan.collectAsState()

    Scaffold(
        topBar = { AppTopBar(title = "Laporan", onBack = { navController.popBackStack() }) }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(
                    text = "Riwayat Penjualan",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            items(laporanPenjualan) { penjualan ->
                PenjualanCard(
                    penjualan = penjualan,
                    onClick = {}
                )
            }
        }
    }
}