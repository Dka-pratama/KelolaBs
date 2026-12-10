package com.example.kelolabs.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kelolabs.data.entity.DetailSetoranDenganInfo
import com.example.kelolabs.domain.usecase.SetoranManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SetoranViewModel(
    private val manager: SetoranManager
) : ViewModel() {

    private val _setoranList = MutableStateFlow<List<DetailSetoranDenganInfo>>(emptyList())
    val setoranList: StateFlow<List<DetailSetoranDenganInfo>> = _setoranList.asStateFlow()

    private val _riwayat = MutableStateFlow<List<DetailSetoranDenganInfo>>(emptyList())
    val riwayat: StateFlow<List<DetailSetoranDenganInfo>> = _riwayat.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _isSelesai = MutableStateFlow(false)
    val isSelesai: StateFlow<Boolean> = _isSelesai.asStateFlow()

    // Baris kartu setoran yang sedang diedit (sesi + nasabah yang dipilih).
    private val _kartuEdit = MutableStateFlow<List<DetailSetoranDenganInfo>>(emptyList())
    val kartuEdit: StateFlow<List<DetailSetoranDenganInfo>> = _kartuEdit.asStateFlow()

    init {
        viewModelScope.launch {
            manager.getSemuaSetoran().collect { semua ->
                _riwayat.value = semua
                _setoranList.value = semua.filter { it.detail.status == "AVAILABLE" }
            }
        }
    }

    // Satu simpan = satu sesi berisi satu nasabah dengan beberapa kategori.
    fun simpanSetoran(nasabahId: Long, items: List<Pair<Long, Long>>) {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                manager.simpanSetoran(nasabahId, items)
                _error.value = null
                _isSelesai.value = true
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun resetSelesai() { _isSelesai.value = false }

    fun muatKartuEdit(sesiId: Long, nasabahId: Long) {
        viewModelScope.launch {
            try {
                _kartuEdit.value = manager.ambilDetailSesi(sesiId)
                    .filter { it.detail.nasabahId == nasabahId && it.detail.status == "AVAILABLE" }
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun simpanEditSetoran(
        sesiId: Long,
        nasabahId: Long,
        perubahan: List<Pair<Long, Long>>,
        tambahan: List<Pair<Long, Long>>,
        hapus: List<Long>
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                manager.ubahKartuSetoran(
                    sesiId = sesiId,
                    nasabahId = nasabahId,
                    perubahan = perubahan,
                    tambahan = tambahan,
                    hapus = hapus,
                    // Kategori baru ikut tanggal kartu aslinya, bukan tanggal hari ini.
                    waktu = _kartuEdit.value.maxOfOrNull { it.detail.createdAt } ?: System.currentTimeMillis()
                )
                _error.value = null
                _isSelesai.value = true
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun clearError() { _error.value = null }

    fun hapusSetoranNasabah(sesiId: Long, nasabahId: Long) {
        viewModelScope.launch {
            try {
                manager.hapusSetoranNasabah(sesiId, nasabahId)
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }


}
