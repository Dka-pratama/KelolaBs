package com.example.kelolabs.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kelolabs.data.entity.PembagianDenganNasabah
import com.example.kelolabs.data.entity.PeriodeTahunanEntity
import com.example.kelolabs.domain.usecase.PembagianManager
import com.example.kelolabs.domain.usecase.PreviewPembagian
import kotlinx.coroutines.Job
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

    private val _jumlahNasabah = MutableStateFlow(0)
    val jumlahNasabah: StateFlow<Int> = _jumlahNasabah.asStateFlow()

    private val _tahunDipilih = MutableStateFlow(Calendar.getInstance().get(Calendar.YEAR))
    val tahunDipilih: StateFlow<Int> = _tahunDipilih.asStateFlow()

    private val _tahunPenjualan = MutableStateFlow<List<Int>>(emptyList())
    val tahunPenjualan: StateFlow<List<Int>> = _tahunPenjualan.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _isBerhasil = MutableStateFlow(false)
    val isBerhasil: StateFlow<Boolean> = _isBerhasil.asStateFlow()

    private val _sisaBawaSebelum = MutableStateFlow(0L)
    val sisaBawaSebelum: StateFlow<Long> = _sisaBawaSebelum.asStateFlow()

    init {
        loadPeriode()
        muatTahunPenjualan()
    }

    private fun muatTahunPenjualan() {
        viewModelScope.launch {
            _tahunPenjualan.value = runCatching { manager.getTahunPenjualan() }
                .getOrDefault(emptyList())
        }
    }

    private fun loadPeriode() {
        viewModelScope.launch {
            manager.getAllPeriode().collect {
                _periodeList.value = it
            }
        }
    }

    private var pembagianJob: Job? = null

    fun pilihTahun(tahun: Int) {
        _tahunDipilih.value = tahun
    }

    // Muat ringkasan tahun + daftar pembagian yang sudah tersimpan.
    fun muatTahun() {
        val tahun = _tahunDipilih.value
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _preview.value = manager.previewPembagian(tahun)
                _jumlahNasabah.value = manager.jumlahNasabahAktif()
                _error.value = null
            } catch (e: Exception) {
                _preview.value = null
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }

            val periode = manager.getPeriodeByTahun(tahun)
            if (periode == null) {
                pembagianJob?.cancel()
                _pembagianList.value = emptyList()
            } else {
                pembagianJob?.cancel()
                pembagianJob = viewModelScope.launch {
                    manager.getPembagianByPeriode(periode.id).collect {
                        _pembagianList.value = it
                    }
                }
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
            muatTahun()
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

    fun muatSisaBawaSebelum(nasabahId: Long, tahun: Int) {
        _sisaBawaSebelum.value = 0L
        viewModelScope.launch {
            _sisaBawaSebelum.value = runCatching { manager.getSisaBawaSebelumTahun(nasabahId, tahun) }
                .getOrDefault(0L)
        }
    }

    fun catatPembayaran(pembagianId: Long, jumlahDiambil: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                manager.catatPembayaran(pembagianId, jumlahDiambil)
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun batalkanPembayaran(pembagianId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                manager.batalkanPembayaran(pembagianId)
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