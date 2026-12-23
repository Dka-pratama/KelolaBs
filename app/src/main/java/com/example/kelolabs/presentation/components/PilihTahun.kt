package com.example.kelolabs.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Composable
fun PilihTahun(
    tahun: Int,
    pilihan: List<Int>,
    onPilih: (Int) -> Unit
) {
    var buka by remember { mutableStateOf(false) }

    Box {
        BidangPilihan(
            label = "Tahun Buku",
            nilai = tahun.toString(),
            onClick = { buka = true }
        )
        DropdownMenu(expanded = buka, onDismissRequest = { buka = false }) {
            pilihan.forEach { t ->
                DropdownMenuItem(
                    text = { Text(t.toString()) },
                    onClick = {
                        onPilih(t)
                        buka = false
                    }
                )
            }
        }
    }
}
