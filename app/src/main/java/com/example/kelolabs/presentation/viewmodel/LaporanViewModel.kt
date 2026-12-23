package com.example.kelolabs.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kelolabs.data.entity.DetailSetoranDenganInfo
import com.example.kelolabs.data.entity.PenjualanDenganDetail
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

    init {
        viewModelScope.launch {
            manager.getLaporanPenjualan().collect { _laporanPenjualan.value = it }
        }
        viewModelScope.launch {
            manager.getSemuaSetoran().collect { _laporanSetoran.value = it }
        }
    }
}
