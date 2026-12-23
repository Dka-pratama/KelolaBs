package com.example.kelolabs.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kelolabs.data.entity.MutasiKasbonDenganNasabah
import com.example.kelolabs.data.local.dao.MutasiKasbonDao
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LaporanKeuanganViewModel(
    private val mutasiKasbonDao: MutasiKasbonDao
) : ViewModel() {

    private val _mutasi = MutableStateFlow<List<MutasiKasbonDenganNasabah>>(emptyList())
    val mutasi: StateFlow<List<MutasiKasbonDenganNasabah>> = _mutasi.asStateFlow()

    init {
        viewModelScope.launch {
            mutasiKasbonDao.getAllDenganNasabah().collect {
                _mutasi.value = it
            }
        }
    }
}
