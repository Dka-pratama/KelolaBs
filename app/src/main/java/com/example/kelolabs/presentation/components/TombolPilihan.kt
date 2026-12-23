package com.example.kelolabs.presentation.components

import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun TombolPilihan(
    teks: String,
    aktif: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (aktif) {
        Button(onClick = onClick, modifier = modifier) { Text(teks) }
    } else {
        OutlinedButton(onClick = onClick, modifier = modifier) { Text(teks) }
    }
}
