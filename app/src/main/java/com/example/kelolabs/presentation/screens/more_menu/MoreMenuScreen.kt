package com.example.kelolabs.presentation.screens.more_menu

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.kelolabs.presentation.components.AppHeader
import com.example.kelolabs.presentation.components.DaftarBaris
import com.example.kelolabs.presentation.components.KartuDaftar
import com.example.kelolabs.presentation.navigation.Routes

private data class MenuItem(
    val title: String,
    val icon: ImageVector,
    val route: String
)

@Composable
fun MoreMenuScreen(navController: NavHostController) {
    val items = listOf(
        MenuItem(
            title = "Kategori Sampah",
            icon = Icons.Outlined.Category,
            route = Routes.KATEGORI
        ),
        MenuItem(
            title = "Keuangan",
            icon = Icons.Outlined.PieChart,
            route = Routes.KEUANGAN
        ),
        MenuItem(
            title = "Pembagian Hasil Tahunan",
            icon = Icons.Outlined.CalendarMonth,
            route = Routes.PEMBAGIAN
        ),
        MenuItem(
            title = "Laporan",
            icon = Icons.Outlined.Assessment,
            route = Routes.LAPORAN
        ),
        MenuItem(
            title = "Pengaturan",
            icon = Icons.Default.Settings,
            route = Routes.PENGATURAN
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppHeader()

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Text(
                    text = "Menu Lainnya",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            item {
                MenuCard(items = items, onNavigate = { navController.navigate(it) })
            }
        }
    }
}

@Composable
private fun MenuCard(items: List<MenuItem>, onNavigate: (String) -> Unit) {
    KartuDaftar {
        items.forEachIndexed { index, item ->
            DaftarBaris(index) {
                MenuRow(item = item, onClick = { onNavigate(item.route) })
            }
        }
    }
}

@Composable
private fun MenuRow(item: MenuItem, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(20.dp)
            )
        }
        Text(
            text = item.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}
