package com.example.kelolabs.presentation.screens.stok

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.kelolabs.domain.usecase.StokKategori
import com.example.kelolabs.presentation.components.AppTopBar
import com.example.kelolabs.presentation.components.EmptyState
import com.example.kelolabs.presentation.components.StokCard
import com.example.kelolabs.presentation.viewmodel.StokViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StokScreen(
    navController: NavHostController,
    viewModel: StokViewModel = viewModel()
) {
    val rekapBerat by viewModel.rekapBerat.collectAsState()

    Scaffold(
        topBar = { AppTopBar(title = "Stok Sampah", onBack = { navController.popBackStack() }) }
    ) { paddingValues ->
        // Pindahkan collectAsState ke sini — level Composable yang benar
        val stokList by viewModel.stokList.collectAsState()

        val stokPerKategori = stokList
            .groupBy { it.kategori.id }
            .map { (_, list) ->
                StokKategori(
                    kategoriId = list.first().kategori.id,
                    namaKategori = list.first().kategori.namaKategori,
                    totalBeratGram = list.sumOf { it.detail.beratGram },
                    jumlahNasabah = list.map { it.nasabah.id }.distinct().size,
                    setoranList = list
                )
            }

        if (stokPerKategori.isEmpty()) {
            EmptyState(
                message = "Tidak ada stok tersedia",
                icon = Icons.Default.ShoppingCart
            )
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(stokPerKategori) { stok ->
                StokCard(stok = stok)
            }
        }
    }
}