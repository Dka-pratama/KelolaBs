package com.example.kelolabs.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kelolabs.data.entity.RekapBeratKategori
import com.example.kelolabs.domain.usecase.LaporanManager
import com.example.kelolabs.domain.usecase.PembagianManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

class DashboardViewModel(
    private val laporanManager: LaporanManager,
    private val pembagianManager: PembagianManager
) : ViewModel() {

    private val _rekapStok = MutableStateFlow<List<RekapBeratKategori>>(emptyList())
    val rekapStok: StateFlow<List<RekapBeratKategori>> = _rekapStok.asStateFlow()

    private val _totalPenjualanTahunIni = MutableStateFlow(0L)
    val totalPenjualanTahunIni: StateFlow<Long> = _totalPenjualanTahunIni.asStateFlow()

    private val _statusPeriode = MutableStateFlow<String?>(null)
    val statusPeriode: StateFlow<String?> = _statusPeriode.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadDashboard()
    }

    private fun loadDashboard() {
        val tahunIni = Calendar.getInstance().get(Calendar.YEAR)

        viewModelScope.launch {
            _isLoading.value = true

            // Load rekap stok
            launch {
                laporanManager.getRekapBeratKategori().collect {
                    _rekapStok.value = it
                }
            }

            // Load status periode tahun ini
            launch {
                val periode = pembagianManager.getPeriodeByTahun(tahunIni)
                _statusPeriode.value = periode?.status
            }

            _isLoading.value = false
        }
    }

    fun refresh() {
        loadDashboard()
    }
}