package com.example.kelolabs.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kelolabs.data.entity.PenjualanDenganDetail
import com.example.kelolabs.domain.usecase.PenjualanManager
import com.example.kelolabs.domain.usecase.PreviewPenjualan
import com.example.kelolabs.domain.usecase.StokKategori
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PenjualanViewModel(
    private val manager: PenjualanManager
) : ViewModel() {

    private val _stokPerKategori = MutableStateFlow<List<StokKategori>>(emptyList())
    val stokPerKategori: StateFlow<List<StokKategori>> = _stokPerKategori.asStateFlow()

    // Kategori yang dipilih untuk dijual
    private val _kategoriTerpilih = MutableStateFlow<Set<Long>>(emptySet())
    val kategoriTerpilih: StateFlow<Set<Long>> = _kategoriTerpilih.asStateFlow()

    // Harga yang diinput per kategori
    private val _hargaInput = MutableStateFlow<Map<Long, Long>>(emptyMap())
    val hargaInput: StateFlow<Map<Long, Long>> = _hargaInput.asStateFlow()

    private val _preview = MutableStateFlow<PreviewPenjualan?>(null)
    val preview: StateFlow<PreviewPenjualan?> = _preview.asStateFlow()

    private val _riwayat = MutableStateFlow<List<PenjualanDenganDetail>>(emptyList())
    val riwayat: StateFlow<List<PenjualanDenganDetail>> = _riwayat.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _isSimpanBerhasil = MutableStateFlow(false)
    val isSimpanBerhasil: StateFlow<Boolean> = _isSimpanBerhasil.asStateFlow()

    init {
        loadStok()
        loadRiwayat()
    }

    fun loadStok() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val stok = manager.getStokPerKategori()
                _stokPerKategori.value = stok
                val bawaan = stok
                    .filter { it.hargaPerKg > 0 }
                    .associate { it.kategoriId to it.hargaPerKg }
                _hargaInput.value = bawaan + _hargaInput.value
                _kategoriTerpilih.value = stok.map { it.kategoriId }.toSet()
                hitungPreview()
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun toggleKategori(kategoriId: Long) {
        val current = _kategoriTerpilih.value.toMutableSet()
        if (kategoriId in current) current.remove(kategoriId)
        else current.add(kategoriId)
        _kategoriTerpilih.value = current
        hitungPreview()
    }

    fun setHarga(kategoriId: Long, harga: Long) {
        val current = _hargaInput.value.toMutableMap()
        current[kategoriId] = harga
        _hargaInput.value = current
        hitungPreview()
    }

    private fun hitungPreview() {
        val terpilih = _stokPerKategori.value
            .filter { it.kategoriId in _kategoriTerpilih.value }
        if (terpilih.isEmpty()) { _preview.value = null; return }

        try {
            _preview.value = manager.hitungPreviewPenjualan(terpilih, _hargaInput.value)
        } catch (e: Exception) {
            _preview.value = null
        }
    }

    fun simpanPenjualan(catatan: String? = null) {
        val terpilih = _stokPerKategori.value
            .filter { it.kategoriId in _kategoriTerpilih.value }

        viewModelScope.launch {
            _isLoading.value = true
            try {
                manager.simpanPenjualan(terpilih, _hargaInput.value, catatan)
                _isSimpanBerhasil.value = true
                _error.value = null
                resetForm()
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun batalkanPenjualan(id: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                manager.batalkanPenjualan(id)
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun loadRiwayat() {
        viewModelScope.launch {
            manager.getRiwayatPenjualan().collect {
                _riwayat.value = it
            }
        }
    }

    private fun resetForm() {
        _kategoriTerpilih.value = emptySet()
        _hargaInput.value = emptyMap()
        _preview.value = null
    }

    fun clearError() { _error.value = null }
    fun resetBerhasil() { _isSimpanBerhasil.value = false }
}