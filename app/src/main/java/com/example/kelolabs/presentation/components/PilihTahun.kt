package com.example.kelolabs.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PilihTahun(
    tahun: Int,
    pilihan: List<Int>,
    onPilih: (Int) -> Unit
) {
    var buka by remember { mutableStateOf(false) }

    Box {
        OutlinedTextField(
            value = tahun.toString(),
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text("Tahun Buku", style = MaterialTheme.typography.labelSmall) },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            },
            textStyle = MaterialTheme.typography.bodyMedium,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { buka = true }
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
