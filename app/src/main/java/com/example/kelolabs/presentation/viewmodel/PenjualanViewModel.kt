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

    private val _kategoriTerpilih = MutableStateFlow<Set<Long>>(emptySet())
    val kategoriTerpilih: StateFlow<Set<Long>> = _kategoriTerpilih.asStateFlow()

    private val _hargaInput = MutableStateFlow<Map<Long, Long>>(emptyMap())
    val hargaInput: StateFlow<Map<Long, Long>> = _hargaInput.asStateFlow()

    // Berat yang benar-benar dijual (gram), bukan seluruh stok.
    private val _beratInput = MutableStateFlow<Map<Long, Long>>(emptyMap())
    val beratInput: StateFlow<Map<Long, Long>> = _beratInput.asStateFlow()

    private val _resetTeksBerat = MutableStateFlow(0)
    val resetTeksBerat: StateFlow<Int> = _resetTeksBerat.asStateFlow()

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
                _hargaInput.value = stok.associate { it.kategoriId to it.hargaPerKg }
                _beratInput.value = emptyMap()
                _kategoriTerpilih.value = emptySet()
                _resetTeksBerat.value += 1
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
        _hargaInput.value = _hargaInput.value + (kategoriId to harga)
        hitungPreview()
    }

    fun jualSemua() {
        val stok = _stokPerKategori.value
        _kategoriTerpilih.value = stok.map { it.kategoriId }.toSet()
        _beratInput.value = stok.associate { it.kategoriId to it.totalBeratGram }
        _resetTeksBerat.value += 1
        hitungPreview()
    }

    fun setBerat(kategoriId: Long, beratGram: Long) {
        val maksimal = _stokPerKategori.value
            .firstOrNull { it.kategoriId == kategoriId }?.totalBeratGram ?: 0L
        _beratInput.value = _beratInput.value + (kategoriId to beratGram.coerceIn(0, maksimal))
        hitungPreview()
    }

    private fun hitungPreview() {
        viewModelScope.launch {
            val berat = beratDijual()
            if (berat.isEmpty()) {
                _preview.value = null
                return@launch
            }
            try {
                _preview.value = manager.hitungPreviewPenjualan(berat, _hargaInput.value)
            } catch (e: Exception) {
                _preview.value = null
            }
        }
    }

    private fun beratDijual(): Map<Long, Long> =
        _kategoriTerpilih.value.associateWith { _beratInput.value[it] ?: 0L }
            .filterValues { it > 0 }

    fun simpanPenjualan(catatan: String? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                manager.simpanPenjualan(beratDijual(), _hargaInput.value, catatan)
                _isSimpanBerhasil.value = true
                _error.value = null
                resetForm()
                loadStok()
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
                loadStok()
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
        _beratInput.value = emptyMap()
        _preview.value = null
    }

    fun clearError() { _error.value = null }
    fun resetBerhasil() { _isSimpanBerhasil.value = false }
}
