package com.example.kelolabs.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kelolabs.ui.theme.OnSuccessContainer
import com.example.kelolabs.ui.theme.OnWarningContainer
import com.example.kelolabs.ui.theme.SuccessContainer
import com.example.kelolabs.ui.theme.WarningContainer

// Label status pembayaran pembagian hasil.
@Composable
fun StatusPembayaranBadge(lunas: Boolean) {
    Surface(
        color = if (lunas) SuccessContainer else WarningContainer,
        contentColor = if (lunas) OnSuccessContainer else OnWarningContainer,
        shape = CircleShape
    ) {
        Text(
            text = if (lunas) "Lunas" else "Menunggu",
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
        )
    }
}
