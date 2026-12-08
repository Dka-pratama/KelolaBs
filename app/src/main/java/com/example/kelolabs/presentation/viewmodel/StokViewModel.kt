package com.example.kelolabs.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kelolabs.data.entity.DetailSetoranDenganInfo
import com.example.kelolabs.data.entity.RekapBeratKategori
import com.example.kelolabs.domain.usecase.LaporanManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StokViewModel(
    private val manager: LaporanManager
) : ViewModel() {

    private val _stokList = MutableStateFlow<List<DetailSetoranDenganInfo>>(emptyList())
    val stokList: StateFlow<List<DetailSetoranDenganInfo>> = _stokList.asStateFlow()

    private val _rekapBerat = MutableStateFlow<List<RekapBeratKategori>>(emptyList())
    val rekapBerat: StateFlow<List<RekapBeratKategori>> = _rekapBerat.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadStok()
        loadRekap()
    }

    private fun loadStok() {
        viewModelScope.launch {
            manager.getLaporanStok().collect {
                _stokList.value = it
            }
        }
    }

    private fun loadRekap() {
        viewModelScope.launch {
            manager.getRekapBeratKategori().collect {
                _rekapBerat.value = it
            }
        }
    }
}