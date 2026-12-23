package com.example.kelolabs.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun BidangPilihan(
    label: String,
    nilai: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    ikon: ImageVector = Icons.Default.ArrowDropDown,
    ukuranIkon: Dp = 20.dp
) {
    Box(modifier) {
        OutlinedTextField(
            value = nilai,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
            trailingIcon = {
                Icon(
                    imageVector = ikon,
                    contentDescription = null,
                    modifier = Modifier.size(ukuranIkon)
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
