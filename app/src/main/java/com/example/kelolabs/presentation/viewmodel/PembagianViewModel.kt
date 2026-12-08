package com.example.kelolabs.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kelolabs.data.entity.PembagianDenganNasabah
import com.example.kelolabs.data.entity.PeriodeTahunanEntity
import com.example.kelolabs.domain.usecase.PembagianManager
import com.example.kelolabs.domain.usecase.PreviewPembagian
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

class PembagianViewModel(
    private val manager: PembagianManager
) : ViewModel() {

    private val _periodeList = MutableStateFlow<List<PeriodeTahunanEntity>>(emptyList())
    val periodeList: StateFlow<List<PeriodeTahunanEntity>> = _periodeList.asStateFlow()

    private val _pembagianList = MutableStateFlow<List<PembagianDenganNasabah>>(emptyList())
    val pembagianList: StateFlow<List<PembagianDenganNasabah>> = _pembagianList.asStateFlow()

    private val _preview = MutableStateFlow<PreviewPembagian?>(null)
    val preview: StateFlow<PreviewPembagian?> = _preview.asStateFlow()

    private val _tahunDipilih = MutableStateFlow(Calendar.getInstance().get(Calendar.YEAR))
    val tahunDipilih: StateFlow<Int> = _tahunDipilih.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _isBerhasil = MutableStateFlow(false)
    val isBerhasil: StateFlow<Boolean> = _isBerhasil.asStateFlow()

    init {
        loadPeriode()
    }

    private fun loadPeriode() {
        viewModelScope.launch {
            manager.getAllPeriode().collect {
                _periodeList.value = it
            }
        }
    }

    fun pilihTahun(tahun: Int) {
        _tahunDipilih.value = tahun
    }

    fun loadPembagian(periodeId: Long) {
        viewModelScope.launch {
            manager.getPembagianByPeriode(periodeId).collect {
                _pembagianList.value = it
            }
        }
    }

    fun previewPembagian() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _preview.value = manager.previewPembagian(_tahunDipilih.value)
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun hitungDanSimpan() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                manager.hitungDanSimpan(_tahunDipilih.value)
                _isBerhasil.value = true
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun tutupPeriode(periodeId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                manager.tutupPeriode(periodeId)
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun catatPembayaran(pembagianId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                manager.catatPembayaran(pembagianId)
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() { _error.value = null }
    fun resetBerhasil() { _isBerhasil.value = false }
}