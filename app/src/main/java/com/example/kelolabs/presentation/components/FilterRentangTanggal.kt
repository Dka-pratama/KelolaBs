package com.example.kelolabs.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kelolabs.utils.DateFormatter

// Dua field tanggal + dialog pemilih; menandai filter "Dari" dan "Sampai".
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterRentangTanggal(
    dari: Long,
    sampai: Long,
    onDariChange: (Long) -> Unit,
    onSampaiChange: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var picker by remember { mutableStateOf<Int?>(null) }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TanggalField(
            label = "Dari Tanggal",
            value = dari,
            modifier = Modifier.weight(1f),
            onClick = { picker = 0 }
        )
        TanggalField(
            label = "Sampai Tanggal",
            value = sampai,
            modifier = Modifier.weight(1f),
            onClick = { picker = 1 }
        )
    }

    picker?.let { mana ->
        key(mana) {
            val awal = if (mana == 0) dari else sampai
            val state = rememberDatePickerState(
                initialSelectedDateMillis = DateFormatter.awalHariUtc(awal)
            )
            DatePickerDialog(
                onDismissRequest = { picker = null },
                confirmButton = {
                    TextButton(onClick = {
                        state.selectedDateMillis?.let { dipilih ->
                            val hari = DateFormatter.dariHariUtc(dipilih)
                            if (mana == 0) onDariChange(hari) else onSampaiChange(hari)
                        }
                        picker = null
                    }) { Text("Pilih") }
                },
                dismissButton = {
                    TextButton(onClick = { picker = null }) { Text("Batal") }
                }
            ) {
                DatePicker(state = state)
            }
        }
    }
}

@Composable
private fun TanggalField(
    label: String,
    value: Long,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(modifier) {
        OutlinedTextField(
            value = DateFormatter.formatTanggal(value),
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            },
            textStyle = MaterialTheme.typography.bodyMedium,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable(onClick = onClick)
        )
    }
}
