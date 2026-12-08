
package com.example.kelolabs.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector

data class BottomNavItem(
    val title: String,
    val route: String,
    val icon: ImageVector
)

@Composable
fun BottomNavigationBar(
    selectedRoute: String,
    onNavigate: (String) -> Unit
) {
    val items = listOf(
        BottomNavItem(
            "Beranda", "dashboard", Icons.Default.Home
        ),
        BottomNavItem(
            "Nasabah", "nasabah_list", Icons.Default.People
        ),
        BottomNavItem(
            "Setoran", "setoran", Icons.Default.Recycling
        ),
        BottomNavItem(
            "Laporan", "laporan", Icons.Default.Assessment
        )
    )

    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                selected = selectedRoute == item.route,
                onClick = { onNavigate(item.route) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title
                    )
                },
                label = {
                    Text(item.title)
                }
            )
        }
    }
}
