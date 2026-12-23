package com.example.kelolabs.data.repository

import com.example.kelolabs.data.entity.DetailSetoranDenganInfo
import com.example.kelolabs.data.entity.PenjualanDenganDetail
import com.example.kelolabs.data.entity.RekapBeratKategori
import com.example.kelolabs.data.local.dao.DetailSetoranDao
import com.example.kelolabs.data.local.dao.PenjualanBsbDao
import kotlinx.coroutines.flow.Flow

class LaporanRepository(
    private val detailSetoranDao: DetailSetoranDao,
    private val penjualanDao: PenjualanBsbDao
) {
    fun getSemuaSetoran(): Flow<List<DetailSetoranDenganInfo>> = detailSetoranDao.getAllDenganInfo()

    fun getRekapBeratKategori(): Flow<List<RekapBeratKategori>> = detailSetoranDao.getRekapBeratPerKategori()

    fun getLaporanPenjualan(): Flow<List<PenjualanDenganDetail>> = penjualanDao.getAllDenganDetail()
}
