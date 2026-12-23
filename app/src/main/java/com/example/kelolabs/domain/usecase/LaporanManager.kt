package com.example.kelolabs.domain.usecase

import com.example.kelolabs.data.entity.DetailSetoranDenganInfo
import com.example.kelolabs.data.entity.PenjualanDenganDetail
import com.example.kelolabs.data.entity.RekapBeratKategori
import com.example.kelolabs.data.repository.LaporanRepository
import kotlinx.coroutines.flow.Flow

class LaporanManager(
    private val laporanRepo: LaporanRepository
) {
    fun getSemuaSetoran(): Flow<List<DetailSetoranDenganInfo>> = laporanRepo.getSemuaSetoran()

    fun getRekapBeratKategori(): Flow<List<RekapBeratKategori>> = laporanRepo.getRekapBeratKategori()

    fun getLaporanPenjualan(): Flow<List<PenjualanDenganDetail>> = laporanRepo.getLaporanPenjualan()
}
