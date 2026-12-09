package com.example.kelolabs.domain.usecase

import com.example.kelolabs.data.entity.DetailSetoranDenganInfo
import com.example.kelolabs.data.entity.PembagianDenganNasabah
import com.example.kelolabs.data.entity.PenjualanDenganDetail
import com.example.kelolabs.data.entity.RekapBeratKategori
import com.example.kelolabs.data.repository.LaporanRepository
import kotlinx.coroutines.flow.Flow

class LaporanManager(
    private val laporanRepo: LaporanRepository
) {

    // Semua setoran (untuk ringkasan dashboard)
    fun getSemuaSetoran(): Flow<List<DetailSetoranDenganInfo>> {
        return laporanRepo.getSemuaSetoran()
    }

    // Rekap berat per kategori
    fun getRekapBeratKategori(): Flow<List<RekapBeratKategori>> {
        return laporanRepo.getRekapBeratKategori()
    }

    // Laporan semua penjualan
    fun getLaporanPenjualan(): Flow<List<PenjualanDenganDetail>> {
        return laporanRepo.getLaporanPenjualan()
    }

    // Laporan pembagian satu periode
    fun getLaporanPembagian(periodeId: Long): Flow<List<PembagianDenganNasabah>> {
        return laporanRepo.getLaporanPembagian(periodeId)
    }

    // Laporan setoran satu nasabah
    fun getLaporanNasabah(nasabahId: Long): Flow<List<DetailSetoranDenganInfo>> {
        return laporanRepo.getLaporanNasabah(nasabahId)
    }

    // Total kontribusi satu nasabah dalam satu tahun
    suspend fun getKontribusiNasabah(nasabahId: Long, tahun: Int): Long {
        return laporanRepo.getTotalKontribusiNasabah(nasabahId, tahun.toString())
    }
}