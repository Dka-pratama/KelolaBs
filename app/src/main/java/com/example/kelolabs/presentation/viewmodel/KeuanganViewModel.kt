package com.example.kelolabs.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kelolabs.data.local.dao.AlokasiPenjualanDao
import com.example.kelolabs.data.local.dao.MutasiKasbonDao
import com.example.kelolabs.data.local.dao.PembagianTahunanDao
import com.example.kelolabs.data.local.dao.PenjualanBsbDao
import com.example.kelolabs.data.repository.NasabahRepository
import com.example.kelolabs.data.repository.PengaturanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RingkasanSaldoNasabah(
    val id: Long,
    val nama: String,
    val saldo: Long
)

data class RingkasanKasbonNasabah(
    val id: Long,
    val nama: String,
    val hutang: Long
)

data class KeuanganState(
    val totalPenjualan: Long = 0L,
    val totalSaldoNasabah: Long = 0L,
    val totalKasbonDiLuar: Long = 0L,
    val daftarSaldo: List<RingkasanSaldoNasabah> = emptyList(),
    val daftarKasbon: List<RingkasanKasbonNasabah> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class KeuanganViewModel(
    private val nasabahRepo: NasabahRepository,
    private val mutasiKasbonDao: MutasiKasbonDao,
    private val pengaturanRepo: PengaturanRepository,
    private val alokasiDao: AlokasiPenjualanDao,
    private val pembagianDao: PembagianTahunanDao,
    private val penjualanDao: PenjualanBsbDao
) : ViewModel() {
    private val _state = MutableStateFlow(KeuanganState())
    val state = _state.asStateFlow()

    init { muat() }

    fun muat() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            runCatching {
                val nasabah = nasabahRepo.getSemuaNasabahSekali()
                val persen = pengaturanRepo.get().persentasePengelola
                var totalSaldo = 0L
                var totalKasbon = 0L
                val saldoList = mutableListOf<RingkasanSaldoNasabah>()
                val kasbonList = mutableListOf<RingkasanKasbonNasabah>()
                for (n in nasabah) {
                    val tabungan = alokasiDao.getTabunganBelumDibagiOnce(n.id)
                    val sisaBawa = pembagianDao.getSisaBawaTotalOnce(n.id)
                    val hutang = mutasiKasbonDao.getSisaHutangOnce(n.id)
                    // Saldo bisa negatif bila kasbon melebihi tabungan.
                    val saldo = tabungan - (tabungan * persen / 100) + sisaBawa - hutang
                    totalSaldo += saldo
                    saldoList += RingkasanSaldoNasabah(n.id, n.nama, saldo)

                    totalKasbon += hutang
                    if (hutang != 0L) kasbonList += RingkasanKasbonNasabah(n.id, n.nama, hutang)
                }
                KeuanganState(
                    totalPenjualan = penjualanDao.getTotalPenjualan(),
                    totalSaldoNasabah = totalSaldo,
                    totalKasbonDiLuar = totalKasbon,
                    daftarSaldo = saldoList.sortedByDescending { it.saldo },
                    daftarKasbon = kasbonList.sortedByDescending { it.hutang },
                    isLoading = false
                )
            }.onSuccess { _state.value = it }
                .onFailure { e -> _state.update { it.copy(isLoading = false, error = e.message) } }
        }
    }
}
