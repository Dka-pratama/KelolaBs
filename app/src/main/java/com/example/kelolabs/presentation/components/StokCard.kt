package com.example.kelolabs.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kelolabs.domain.usecase.StokKategori
import com.example.kelolabs.utils.WeightFormatter

@Composable
fun StokCard(
    stok: StokKategori,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stok.namaKategori,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            InfoRow(
                label = "Total berat",
                value = WeightFormatter.format(stok.totalBeratGram)
            )
            InfoRow(
                label = "Jumlah nasabah",
                value = "${stok.jumlahNasabah} orang"
            )
        }
    }
}