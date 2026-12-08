
package com.example.kelolabs.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

import androidx.compose.material3.Scaffold
import androidx.compose.material3.NavigationBar
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.kelolabs.presentation.components.BottomNavigationBar


import com.example.kelolabs.presentation.screens.dashboard.DashboardScreen
import com.example.kelolabs.presentation.screens.nasabah.NasabahListScreen
import com.example.kelolabs.presentation.screens.nasabah.NasabahFormScreen
import com.example.kelolabs.presentation.screens.nasabah.NasabahDetailScreen
import com.example.kelolabs.presentation.screens.kategori.KategoriScreen
import com.example.kelolabs.presentation.screens.setoran.SetoranScreen
import com.example.kelolabs.presentation.screens.setoran.SetoranFormScreen
import com.example.kelolabs.presentation.screens.penjualan.PenjualanScreen
import com.example.kelolabs.presentation.screens.stok.StokScreen
import com.example.kelolabs.presentation.screens.pembagian.PembagianScreen
import com.example.kelolabs.presentation.screens.laporan.LaporanScreen

import com.example.kelolabs.presentation.viewmodel.ViewModelFactory

object Routes {
    const val DASHBOARD = "dashboard"
    const val NASABAH_LIST = "nasabah_list"
    const val NASABAH_FORM = "nasabah_form"
    const val NASABAH_FORM_EDIT = "nasabah_form/{nasabahId}"
    const val NASABAH_DETAIL = "nasabah_detail/{nasabahId}"
    const val KATEGORI = "kategori"
    const val SETORAN = "setoran"
    const val SETORAN_FORM = "setoran_form/{sesiId}"
    const val PENJUALAN = "penjualan"
    const val STOK = "stok"
    const val PEMBAGIAN = "pembagian"
    const val LAPORAN = "laporan"
}

@Composable
fun AppNavigation(factory: ViewModelFactory) {
    val navController = rememberNavController()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomRoutes = listOf(
        Routes.DASHBOARD,
        Routes.NASABAH_LIST,
        Routes.SETORAN,
        Routes.LAPORAN
    )

    Scaffold(
        bottomBar = {
            if (currentRoute in bottomRoutes) {
                BottomNavigationBar(
                    selectedRoute = currentRoute ?: Routes.DASHBOARD,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(Routes.DASHBOARD) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { paddingValues ->

        NavHost(
            navController = navController,
            startDestination = Routes.DASHBOARD,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Routes.DASHBOARD) { entry ->
                DashboardScreen(
                    navController = navController,
                    viewModel = viewModel(
                        viewModelStoreOwner = entry,
                        factory = factory
                    )
                )
            }

            composable(Routes.NASABAH_LIST) { entry ->
                NasabahListScreen(
                    navController = navController,
                    viewModel = viewModel(
                        viewModelStoreOwner = entry,
                        factory = factory
                    )
                )
            }

            composable(Routes.NASABAH_FORM) { entry ->
                NasabahFormScreen(
                    navController = navController,
                    nasabahId = null,
                    viewModel = viewModel(
                        viewModelStoreOwner = entry,
                        factory = factory
                    )
                )
            }

            composable(Routes.NASABAH_FORM_EDIT) { entry ->
                val nasabahId = entry.arguments
                    ?.getString("nasabahId")
                    ?.toLongOrNull()

                NasabahFormScreen(
                    navController = navController,
                    nasabahId = nasabahId,
                    viewModel = viewModel(
                        viewModelStoreOwner = entry,
                        factory = factory
                    )
                )
            }

            composable(Routes.NASABAH_DETAIL) { entry ->
                val nasabahId = entry.arguments
                    ?.getString("nasabahId")
                    ?.toLongOrNull()

                NasabahDetailScreen(
                    navController = navController,
                    nasabahId = nasabahId,
                    viewModel = viewModel(
                        viewModelStoreOwner = entry,
                        factory = factory
                    )
                )
            }

            composable(Routes.KATEGORI) { entry ->
                KategoriScreen(
                    navController = navController,
                    viewModel = viewModel(
                        viewModelStoreOwner = entry,
                        factory = factory
                    )
                )
            }

            composable(Routes.SETORAN) { entry ->
                SetoranScreen(
                    navController = navController,
                    viewModel = viewModel(
                        viewModelStoreOwner = entry,
                        factory = factory
                    )
                )
            }

            composable(Routes.SETORAN_FORM) { entry ->
                val sesiId = entry.arguments
                    ?.getString("sesiId")
                    ?.toLongOrNull()

                SetoranFormScreen(
                    navController = navController,
                    sesiId = sesiId,
                    setoranViewModel = viewModel(
                        viewModelStoreOwner = entry,
                        factory = factory
                    ),
                    nasabahViewModel = viewModel(
                        viewModelStoreOwner = entry,
                        factory = factory
                    ),
                    kategoriViewModel = viewModel(
                        viewModelStoreOwner = entry,
                        factory = factory
                    )
                )
            }

            composable(Routes.PENJUALAN) { entry ->
                PenjualanScreen(
                    navController = navController,
                    viewModel = viewModel(
                        viewModelStoreOwner = entry,
                        factory = factory
                    )
                )
            }

            composable(Routes.STOK) { entry ->
                StokScreen(
                    navController = navController,
                    viewModel = viewModel(
                        viewModelStoreOwner = entry,
                        factory = factory
                    )
                )
            }

            composable(Routes.PEMBAGIAN) { entry ->
                PembagianScreen(
                    navController = navController,
                    viewModel = viewModel(
                        viewModelStoreOwner = entry,
                        factory = factory
                    )
                )
            }

            composable(Routes.LAPORAN) { entry ->
                LaporanScreen(
                    navController = navController,
                    viewModel = viewModel(
                        viewModelStoreOwner = entry,
                        factory = factory
                    )
                )
            }
        }
    }
}

fun NavHostController.navigateTo(route: String) {
    navigate(route)
}

fun NavHostController.navigateToNasabahDetail(nasabahId: Long) {
    navigate("nasabah_detail/$nasabahId")
}

fun NavHostController.navigateToNasabahEdit(nasabahId: Long) {
    navigate("nasabah_form/$nasabahId")
}

fun NavHostController.navigateToSetoranForm(sesiId: Long) {
    navigate("setoran_form/$sesiId")
}
