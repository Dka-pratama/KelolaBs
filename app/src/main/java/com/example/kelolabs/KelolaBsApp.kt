package com.example.kelolabs

import android.app.Application
import com.example.kelolabs.data.local.BankSampahDatabase
import com.example.kelolabs.data.repository.KategoriRepository
import com.example.kelolabs.data.repository.LaporanRepository
import com.example.kelolabs.data.repository.NasabahRepository
import com.example.kelolabs.data.repository.PembagianRepository
import com.example.kelolabs.data.repository.PengaturanRepository
import com.example.kelolabs.data.repository.PenjualanRepository
import com.example.kelolabs.data.repository.SetoranRepository
import com.example.kelolabs.domain.usecase.BackupManager
import com.example.kelolabs.domain.usecase.LaporanManager
import com.example.kelolabs.domain.usecase.PembagianManager
import com.example.kelolabs.domain.usecase.PenjualanManager
import com.example.kelolabs.domain.usecase.SetoranManager

class KelolaBsApp : Application() {

    // Database — dibuat sekali
    val database by lazy { BankSampahDatabase.getInstance(this) }

    // Repository
    val nasabahRepository by lazy {
        NasabahRepository(
            database.nasabahDao(),
            database.detailSetoranDao(),
            database.alokasiPenjualanDao(),
            database.pengaturanDao(),
            database.pembagianTahunanDao()
        )
    }
    val kategoriRepository by lazy { KategoriRepository(database.kategoriSampahDao()) }
    val setoranRepository by lazy {
        SetoranRepository(
            sesiDao = database.sesiSetoranDao(),
            detailDao = database.detailSetoranDao()
        )
    }
    val penjualanRepository by lazy {
        PenjualanRepository(
            db = database,
            penjualanDao = database.penjualanBsbDao(),
            detailPenjualanDao = database.detailPenjualanBsbDao(),
            alokasiDao = database.alokasiPenjualanDao(),
            detailSetoranDao = database.detailSetoranDao(),
            periodeDao = database.periodeTahunanDao(),
            kategoriDao = database.kategoriSampahDao()
        )
    }
    val pembagianRepository by lazy {
        PembagianRepository(
            periodeDao = database.periodeTahunanDao(),
            pembagianDao = database.pembagianTahunanDao(),
            penjualanDao = database.penjualanBsbDao(),
            alokasiDao = database.alokasiPenjualanDao(),
            nasabahDao = database.nasabahDao()
        )
    }
    val laporanRepository by lazy {
        LaporanRepository(
            detailSetoranDao = database.detailSetoranDao(),
            penjualanDao = database.penjualanBsbDao(),
            alokasiDao = database.alokasiPenjualanDao(),
            pembagianDao = database.pembagianTahunanDao()
        )
    }
    val pengaturanRepository by lazy {
        PengaturanRepository(database.pengaturanDao())
    }

    // UseCase / Manager
    val setoranManager by lazy {
        SetoranManager(database, setoranRepository, nasabahRepository)
    }
    val penjualanManager by lazy {
        PenjualanManager(penjualanRepository, setoranRepository)
    }
    val pembagianManager by lazy {
        PembagianManager(pembagianRepository, pengaturanRepository)
    }
    val laporanManager by lazy {
        LaporanManager(laporanRepository)
    }
    val backupManager by lazy {
        BackupManager(this, database)
    }
}