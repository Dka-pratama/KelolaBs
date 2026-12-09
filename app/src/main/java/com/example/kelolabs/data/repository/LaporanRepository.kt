package com.example.kelolabs.data.repository

import com.example.kelolabs.data.entity.DetailSetoranDenganInfo
import com.example.kelolabs.data.entity.PembagianDenganNasabah
import com.example.kelolabs.data.entity.PenjualanDenganDetail
import com.example.kelolabs.data.entity.RekapBeratKategori
import com.example.kelolabs.data.local.dao.AlokasiPenjualanDao
import com.example.kelolabs.data.local.dao.DetailSetoranDao
import com.example.kelolabs.data.local.dao.PembagianTahunanDao
import com.example.kelolabs.data.local.dao.PenjualanBsbDao
import kotlinx.coroutines.flow.Flow

class LaporanRepository(
    private val detailSetoranDao: DetailSetoranDao,
    private val penjualanDao: PenjualanBsbDao,
    private val alokasiDao: AlokasiPenjualanDao,
    private val pembagianDao: PembagianTahunanDao
) {
    fun getSemuaSetoran(): Flow<List<DetailSetoranDenganInfo>> {
        return detailSetoranDao.getAllDenganInfo()
    }

    fun getRekapBeratKategori(): Flow<List<RekapBeratKategori>> {
        return detailSetoranDao.getRekapBeratPerKategori()
    }

    fun getLaporanPenjualan(): Flow<List<PenjualanDenganDetail>> {
        return penjualanDao.getAllDenganDetail()
    }

    fun getLaporanPembagian(periodeId: Long): Flow<List<PembagianDenganNasabah>> {
        return pembagianDao.getByPeriode(periodeId)
    }

    fun getLaporanNasabah(nasabahId: Long): Flow<List<DetailSetoranDenganInfo>> {
        return detailSetoranDao.getByNasabah(nasabahId)
    }

    suspend fun getTotalKontribusiNasabah(nasabahId: Long, tahun: String): Long {
        return alokasiDao.getTotalKontribusiNasabah(nasabahId, tahun) ?: 0L
    }
}