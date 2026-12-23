package com.example.kelolabs.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.kelolabs.KelolaBsApp

class ViewModelFactory(private val app: KelolaBsApp) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return when {
            modelClass.isAssignableFrom(NasabahViewModel::class.java) ->
                NasabahViewModel(app.nasabahRepository, app.database.mutasiKasbonDao()) as T

            modelClass.isAssignableFrom(KategoriViewModel::class.java) ->
                KategoriViewModel(app.kategoriRepository) as T

            modelClass.isAssignableFrom(SetoranViewModel::class.java) ->
                SetoranViewModel(app.setoranManager) as T

            modelClass.isAssignableFrom(PenjualanViewModel::class.java) ->
                PenjualanViewModel(app.penjualanManager) as T

            modelClass.isAssignableFrom(PembagianViewModel::class.java) ->
                PembagianViewModel(app.pembagianManager) as T

            modelClass.isAssignableFrom(KeuanganViewModel::class.java) ->
                KeuanganViewModel(
                    app.nasabahRepository,
                    app.database.mutasiKasbonDao(),
                    app.pengaturanRepository,
                    app.database.alokasiPenjualanDao(),
                    app.database.pembagianTahunanDao(),
                    app.database.penjualanBsbDao()
                ) as T

            modelClass.isAssignableFrom(LaporanViewModel::class.java) ->
                LaporanViewModel(app.laporanManager) as T

            modelClass.isAssignableFrom(LaporanKeuanganViewModel::class.java) ->
                LaporanKeuanganViewModel(app.database.mutasiKasbonDao()) as T

            modelClass.isAssignableFrom(DashboardViewModel::class.java) ->
                DashboardViewModel(
                    app.laporanManager,
                    app.pembagianManager,
                    app.nasabahRepository
                ) as T

            modelClass.isAssignableFrom(PengaturanViewModel::class.java) ->
                PengaturanViewModel(
                    app.pengaturanRepository,
                    app.backupManager
                ) as T

            else -> throw IllegalArgumentException("ViewModel tidak dikenal: ${modelClass.name}")
        }
    }
}