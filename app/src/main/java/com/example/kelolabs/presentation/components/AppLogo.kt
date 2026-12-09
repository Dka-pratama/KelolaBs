package com.example.kelolabs.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.kelolabs.R

/** Logo aplikasi dalam tile. Latar ikut tema aplikasi, bukan tema sistem. */
@Composable
fun AppLogo(size: Dp = 40.dp, corner: Dp = 12.dp) {
    val gelap = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(corner))
            .background(
                if (gelap) Color(0xFF1B201A) else colorResource(R.color.ic_launcher_background)
            ),
        contentAlignment = Alignment.Center
    ) {
        // Logo hanya menempati ~45% kanvas adaptive icon, jadi diskalakan agar mengisi tile.
        Image(
            painter = painterResource(R.mipmap.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .scale(1.55f)
        )
    }
}
