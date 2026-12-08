package com.example.kelolabs.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kelolabs.data.entity.DetailSetoranDenganInfo
import com.example.kelolabs.data.entity.RekapBeratKategori
import com.example.kelolabs.data.entity.SesiDenganDetail
import com.example.kelolabs.domain.usecase.SetoranManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SetoranViewModel(
    private val manager: SetoranManager
) : ViewModel() {

    private val _aktiveSesiId = MutableStateFlow<Long?>(null)
    val aktiveSesiId: StateFlow<Long?> = _aktiveSesiId.asStateFlow()

    private val _sesiDetail = MutableStateFlow<SesiDenganDetail?>(null)
    val sesiDetail: StateFlow<SesiDenganDetail?> = _sesiDetail.asStateFlow()

    private val _detailList = MutableStateFlow<List<DetailSetoranDenganInfo>>(emptyList())
    val detailList: StateFlow<List<DetailSetoranDenganInfo>> = _detailList.asStateFlow()

    private val _rekapBerat = MutableStateFlow<List<RekapBeratKategori>>(emptyList())
    val rekapBerat: StateFlow<List<RekapBeratKategori>> = _rekapBerat.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _isSelesai = MutableStateFlow(false)
    val isSelesai: StateFlow<Boolean> = _isSelesai.asStateFlow()

    // Mulai sesi baru
    fun mulaiSesi(catatan: String? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val sesiId = manager.mulaiSesiSetoran(catatan)
                _aktiveSesiId.value = sesiId
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Tambah setoran ke sesi aktif
    fun tambahSetoran(
        nasabahId: Long,
        kategoriId: Long,
        beratGram: Long
    ) {
        val sesiId = _aktiveSesiId.value
            ?: run { _error.value = "Belum ada sesi aktif"; return }

        viewModelScope.launch {
            _isLoading.value = true
            try {
                manager.tambahSetoran(sesiId, nasabahId, kategoriId, beratGram)
                loadDetailSesi(sesiId)
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun ubahSetoran(detailId: Long, beratGram: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                manager.ubahSetoran(detailId, beratGram)
                _aktiveSesiId.value?.let { loadDetailSesi(it) }
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun hapusSetoran(detailId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                manager.hapusSetoran(detailId)
                _aktiveSesiId.value?.let { loadDetailSesi(it) }
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun selesaikanSesi() {
        val sesiId = _aktiveSesiId.value
            ?: run { _error.value = "Belum ada sesi aktif"; return }

        viewModelScope.launch {
            _isLoading.value = true
            try {
                manager.selesaikanSesi(sesiId)
                _isSelesai.value = true
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadDetailSesi(sesiId: Long) {
        viewModelScope.launch {
            manager.getDetailBySesi(sesiId).collect {
                _detailList.value = it
            }
        }
    }

    fun loadRekapBerat() {
        viewModelScope.launch {
            manager.getRekapBerat().collect {
                _rekapBerat.value = it
            }
        }
    }

    fun resetSesiId() { _aktiveSesiId.value = null }

    fun clearError() { _error.value = null }
    fun resetSelesai() { _isSelesai.value = false }
}