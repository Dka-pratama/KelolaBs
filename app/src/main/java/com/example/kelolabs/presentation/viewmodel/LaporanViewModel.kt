package com.example.kelolabs.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kelolabs.data.entity.DetailSetoranDenganInfo
import com.example.kelolabs.data.entity.PembagianDenganNasabah
import com.example.kelolabs.data.entity.PenjualanDenganDetail
import com.example.kelolabs.data.entity.RekapBeratKategori
import com.example.kelolabs.domain.usecase.LaporanManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LaporanViewModel(
    private val manager: LaporanManager
) : ViewModel() {

    private val _laporanPenjualan = MutableStateFlow<List<PenjualanDenganDetail>>(emptyList())
    val laporanPenjualan: StateFlow<List<PenjualanDenganDetail>> = _laporanPenjualan.asStateFlow()

    private val _laporanSetoran = MutableStateFlow<List<DetailSetoranDenganInfo>>(emptyList())
    val laporanSetoran: StateFlow<List<DetailSetoranDenganInfo>> = _laporanSetoran.asStateFlow()

    private val _laporanNasabah = MutableStateFlow<List<DetailSetoranDenganInfo>>(emptyList())
    val laporanNasabah: StateFlow<List<DetailSetoranDenganInfo>> = _laporanNasabah.asStateFlow()

    private val _laporanPembagian = MutableStateFlow<List<PembagianDenganNasabah>>(emptyList())
    val laporanPembagian: StateFlow<List<PembagianDenganNasabah>> = _laporanPembagian.asStateFlow()

    private val _rekapBerat = MutableStateFlow<List<RekapBeratKategori>>(emptyList())
    val rekapBerat: StateFlow<List<RekapBeratKategori>> = _rekapBerat.asStateFlow()

    private val _kontribusiNasabah = MutableStateFlow(0L)
    val kontribusiNasabah: StateFlow<Long> = _kontribusiNasabah.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadPenjualan()
        loadSetoran()
    }

    private fun loadPenjualan() {
        viewModelScope.launch {
            manager.getLaporanPenjualan().collect {
                _laporanPenjualan.value = it
            }
        }
    }

    private fun loadSetoran() {
        viewModelScope.launch {
            manager.getSemuaSetoran().collect {
                _laporanSetoran.value = it
            }
        }
    }

    fun loadLaporanNasabah(nasabahId: Long) {        viewModelScope.launch {
            manager.getLaporanNasabah(nasabahId).collect {
                _laporanNasabah.value = it
            }
        }
    }

    fun loadLaporanPembagian(periodeId: Long) {
        viewModelScope.launch {
            manager.getLaporanPembagian(periodeId).collect {
                _laporanPembagian.value = it
            }
        }
    }

    fun loadKontribusiNasabah(nasabahId: Long, tahun: Int) {
        viewModelScope.launch {
            _kontribusiNasabah.value = manager.getKontribusiNasabah(nasabahId, tahun)
        }
    }

    fun loadRekapBerat() {
        viewModelScope.launch {
            manager.getRekapBeratKategori().collect {
                _rekapBerat.value = it
            }
        }
    }
}