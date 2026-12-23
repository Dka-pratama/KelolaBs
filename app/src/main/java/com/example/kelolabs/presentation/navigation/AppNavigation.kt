
package com.example.kelolabs.presentation.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

import androidx.compose.material3.Scaffold
import androidx.compose.material3.NavigationBar
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.example.kelolabs.presentation.components.BottomNavigationBar


import com.example.kelolabs.presentation.screens.dashboard.DashboardScreen
import com.example.kelolabs.presentation.screens.nasabah.NasabahListScreen
import com.example.kelolabs.presentation.screens.nasabah.NasabahFormScreen
import com.example.kelolabs.presentation.screens.nasabah.NasabahDetailScreen
import com.example.kelolabs.presentation.screens.kategori.KategoriScreen
import com.example.kelolabs.presentation.screens.setoran.SetoranScreen
import com.example.kelolabs.presentation.screens.setoran.SetoranUtamaScreen
import com.example.kelolabs.presentation.screens.setoran.SetoranFormScreen
import com.example.kelolabs.presentation.screens.setoran.RiwayatSetoranScreen
import com.example.kelolabs.presentation.screens.setoran.RiwayatSetoranDetailScreen
import com.example.kelolabs.presentation.screens.penjualan.AturHargaJualScreen
import com.example.kelolabs.presentation.screens.penjualan.DetailPenjualanScreen
import com.example.kelolabs.presentation.screens.penjualan.KonfirmasiPenjualanScreen
import com.example.kelolabs.presentation.screens.penjualan.PenjualanScreen
import com.example.kelolabs.presentation.screens.penjualan.RiwayatPenjualanScreen
import com.example.kelolabs.presentation.screens.pembagian.PembagianScreen
import com.example.kelolabs.presentation.screens.pembagian.LaporanPembagianScreen
import com.example.kelolabs.presentation.screens.laporan.LaporanKeuanganScreen
import com.example.kelolabs.presentation.screens.laporan.LaporanScreen
import com.example.kelolabs.presentation.screens.more_menu.MoreMenuScreen
import com.example.kelolabs.presentation.screens.pengaturan.PengaturanScreen
import com.example.kelolabs.presentation.screens.keuangan.KeuanganScreen

import com.example.kelolabs.presentation.viewmodel.ViewModelFactory

object Routes {
    const val DASHBOARD = "dashboard"
    const val NASABAH_LIST = "nasabah_list"
    const val NASABAH_FORM = "nasabah_form"
    const val NASABAH_FORM_EDIT = "nasabah_form/{nasabahId}"
    const val NASABAH_DETAIL = "nasabah_detail/{nasabahId}"
    const val KATEGORI = "kategori"
    const val SETORAN_UTAMA = "setoran_utama"
    const val SETORAN = "setoran"
    const val SETORAN_FORM = "setoran_form"
    const val SETORAN_FORM_EDIT = "setoran_form/{sesiId}/{nasabahId}"
    const val SETORAN_RIWAYAT = "setoran_riwayat"
    const val SETORAN_RIWAYAT_DETAIL = "setoran_riwayat/{tanggal}"
    const val PENJUALAN = "penjualan"
    const val PENJUALAN_ATUR_HARGA = "penjualan_atur_harga"
    const val PENJUALAN_KONFIRMASI = "penjualan_konfirmasi"
    const val PENJUALAN_RIWAYAT = "penjualan_riwayat"
    const val PENJUALAN_RIWAYAT_DETAIL = "penjualan_riwayat/{penjualanId}"
    const val PEMBAGIAN = "pembagian"
    const val KEUANGAN = "keuangan"
    const val LAPORAN_PEMBAGIAN = "laporan_pembagian"
    const val LAPORAN_KEUANGAN = "laporan_keuangan"
    const val LAPORAN = "laporan"
    const val LAINNYA = "lainnya"
    const val PENGATURAN = "pengaturan"
}

@Composable
fun AppNavigation(factory: ViewModelFactory) {
    val navController = rememberNavController()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomRoutes = listOf(
        Routes.DASHBOARD,
        Routes.NASABAH_LIST,
        Routes.SETORAN_UTAMA,
        Routes.PENJUALAN,
        Routes.LAINNYA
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
            modifier = Modifier.padding(paddingValues),
            enterTransition = { masukSharedAxis() },
            exitTransition = { keluarSharedAxis() },
            popEnterTransition = { masukSharedAxis(mundur = true) },
            popExitTransition = { keluarSharedAxis(mundur = true) }
        ) {
            tabTujuan(Routes.DASHBOARD) { entry ->
                DashboardScreen(
                    navController = navController,
                    viewModel = viewModel(
                        viewModelStoreOwner = entry,
                        factory = factory
                    )
                )
            }

            tabTujuan(Routes.NASABAH_LIST) { entry ->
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

            tabTujuan(Routes.SETORAN_UTAMA) { entry ->
                SetoranUtamaScreen(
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
                SetoranFormScreen(
                    navController = navController,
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

            composable(Routes.SETORAN_FORM_EDIT) { entry ->
                SetoranFormScreen(
                    navController = navController,
                    sesiId = entry.arguments?.getString("sesiId")?.toLongOrNull(),
                    nasabahId = entry.arguments?.getString("nasabahId")?.toLongOrNull(),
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

            composable(Routes.SETORAN_RIWAYAT) { entry ->
                RiwayatSetoranScreen(
                    navController = navController,
                    viewModel = viewModel(
                        viewModelStoreOwner = entry,
                        factory = factory
                    )
                )
            }

            composable(Routes.SETORAN_RIWAYAT_DETAIL) { entry ->
                RiwayatSetoranDetailScreen(
                    navController = navController,
                    tanggal = entry.arguments?.getString("tanggal")?.toLongOrNull(),
                    viewModel = viewModel(
                        viewModelStoreOwner = entry,
                        factory = factory
                    )
                )
            }

            tabTujuan(Routes.PENJUALAN) { entry ->
                PenjualanScreen(
                    navController = navController,
                    viewModel = viewModel(
                        viewModelStoreOwner = entry,
                        factory = factory
                    )
                )
            }

            composable(Routes.PENJUALAN_ATUR_HARGA) { entry ->
                val parentEntry = remember(entry) { navController.getBackStackEntry(Routes.PENJUALAN) }
                AturHargaJualScreen(
                    navController = navController,
                    viewModel = viewModel(
                        viewModelStoreOwner = parentEntry,
                        factory = factory
                    )
                )
            }

            composable(Routes.PENJUALAN_KONFIRMASI) { entry ->
                val parentEntry = remember(entry) { navController.getBackStackEntry(Routes.PENJUALAN) }
                KonfirmasiPenjualanScreen(
                    navController = navController,
                    viewModel = viewModel(
                        viewModelStoreOwner = parentEntry,
                        factory = factory
                    )
                )
            }

            composable(Routes.PENJUALAN_RIWAYAT) { entry ->
                RiwayatPenjualanScreen(
                    navController = navController,
                    viewModel = viewModel(
                        viewModelStoreOwner = entry,
                        factory = factory
                    )
                )
            }

            composable(Routes.PENJUALAN_RIWAYAT_DETAIL) { entry ->
                DetailPenjualanScreen(
                    navController = navController,
                    penjualanId = entry.arguments?.getString("penjualanId")?.toLongOrNull(),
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

            composable(Routes.KEUANGAN) { entry ->
                KeuanganScreen(
                    navController = navController,
                    viewModel = viewModel(
                        viewModelStoreOwner = entry,
                        factory = factory
                    )
                )
            }

            composable(Routes.LAPORAN_PEMBAGIAN) { entry ->
                LaporanPembagianScreen(
                    navController = navController,
                    viewModel = viewModel(
                        viewModelStoreOwner = entry,
                        factory = factory
                    )
                )
            }

            composable(Routes.LAPORAN_KEUANGAN) { entry ->
                LaporanKeuanganScreen(
                    navController = navController,
                    viewModel = viewModel(
                        viewModelStoreOwner = entry,
                        factory = factory
                    )
                )
            }

            tabTujuan(Routes.LAINNYA) {
                MoreMenuScreen(navController = navController)
            }

            composable(Routes.PENGATURAN) { entry ->
                PengaturanScreen(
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

fun NavHostController.navigateToSetoranDaftar() {
    navigate(Routes.SETORAN)
}

fun NavHostController.navigateToSetoranForm() {
    navigate(Routes.SETORAN_FORM)
}

fun NavHostController.navigateToSetoranEdit(sesiId: Long, nasabahId: Long) {
    navigate("setoran_form/$sesiId/$nasabahId")
}

fun NavHostController.navigateToSetoranRiwayat() {
    navigate(Routes.SETORAN_RIWAYAT)
}

fun NavHostController.navigateToSetoranRiwayatDetail(tanggal: Long) {
    navigate("setoran_riwayat/$tanggal")
}

fun NavHostController.navigateToPenjualanKonfirmasi() {
    navigate(Routes.PENJUALAN_KONFIRMASI)
}

fun NavHostController.navigateToPenjualanDetail(penjualanId: Long) {
    navigate("penjualan_riwayat/$penjualanId")
}

private const val DURASI_TRANSISI = 300
private const val GESER_SHARED_AXIS = 8

// Urutan tab menentukan arah geser kiri/kanan.
private fun urutanTab(route: String?): Int = when (route) {
    Routes.DASHBOARD -> 0
    Routes.NASABAH_LIST -> 1
    Routes.SETORAN_UTAMA -> 2
    Routes.PENJUALAN -> 3
    Routes.LAINNYA -> 4
    else -> -1
}

// Detail / menu lanjutan: Shared Axis X — geser sedikit + fade.
private fun masukSharedAxis(mundur: Boolean = false): EnterTransition =
    slideInHorizontally(animationSpec = tween(DURASI_TRANSISI)) { lebar ->
        if (mundur) -lebar / GESER_SHARED_AXIS else lebar / GESER_SHARED_AXIS
    } + fadeIn(animationSpec = tween(DURASI_TRANSISI, delayMillis = 60))

private fun keluarSharedAxis(mundur: Boolean = false): ExitTransition =
    slideOutHorizontally(animationSpec = tween(DURASI_TRANSISI)) { lebar ->
        if (mundur) lebar / GESER_SHARED_AXIS else -lebar / GESER_SHARED_AXIS
    } + fadeOut(animationSpec = tween(DURASI_TRANSISI / 2))

// Antar tab: geser penuh ke arah tab tujuan + fade.
private fun AnimatedContentTransitionScope<NavBackStackEntry>.masukTab(): EnterTransition {
    if (urutanTab(initialState.destination.route) < 0) return masukSharedAxis()
    val maju = urutanTab(targetState.destination.route) >= urutanTab(initialState.destination.route)
    return slideInHorizontally(animationSpec = tween(DURASI_TRANSISI)) { lebar ->
        if (maju) lebar else -lebar
    } + fadeIn(animationSpec = tween(DURASI_TRANSISI))
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.keluarTab(): ExitTransition {
    if (urutanTab(targetState.destination.route) < 0) return keluarSharedAxis()
    val maju = urutanTab(targetState.destination.route) >= urutanTab(initialState.destination.route)
    return slideOutHorizontally(animationSpec = tween(DURASI_TRANSISI)) { lebar ->
        if (maju) -lebar else lebar
    } + fadeOut(animationSpec = tween(DURASI_TRANSISI))
}

// Tab bawah memakai geser antar tab; saat masuk/keluar detail tetap Shared Axis.
private fun NavGraphBuilder.tabTujuan(
    route: String,
    content: @Composable (NavBackStackEntry) -> Unit
) {
    composable(
        route = route,
        enterTransition = { masukTab() },
        exitTransition = { keluarTab() },
        popEnterTransition = { masukSharedAxis(mundur = true) },
        popExitTransition = { keluarSharedAxis(mundur = true) }
    ) { entry ->
        content(entry)
    }
}
