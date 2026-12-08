package com.example.kelolabs.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kelolabs.data.entity.NasabahEntity
import com.example.kelolabs.data.repository.NasabahRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class NasabahViewModel(
    private val repository: NasabahRepository
) : ViewModel() {

    // ── State ─────────────────────────────────────────────

    private val _nasabahList = MutableStateFlow<List<NasabahEntity>>(emptyList())
    val nasabahList: StateFlow<List<NasabahEntity>> = _nasabahList.asStateFlow()

    private val _selectedNasabah = MutableStateFlow<NasabahEntity?>(null)
    val selectedNasabah: StateFlow<NasabahEntity?> = _selectedNasabah.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // ── Init ──────────────────────────────────────────────

    init {
        loadNasabah()
    }

    // ── Fungsi ────────────────────────────────────────────

    private fun loadNasabah() {
        viewModelScope.launch {
            repository.getAllNasabah().collect { list ->
                _nasabahList.value = list
            }
        }
    }

    fun cariNasabah(keyword: String) {
        _searchQuery.value = keyword
        viewModelScope.launch {
            if (keyword.isBlank()) {
                repository.getAllNasabah().collect { _nasabahList.value = it }
            } else {
                repository.cariNasabah(keyword).collect { _nasabahList.value = it }
            }
        }
    }

    fun pilihNasabah(id: Long) {
        viewModelScope.launch {
            _selectedNasabah.value = repository.getNasabahById(id)
        }
    }

    fun tambahNasabah(
        nama: String,
        nik: Long?,
        dtks: Boolean,
        rt: Int,
        rw: Int,
        alamat: String?,
        noHp: String?
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.tambahNasabah(nama, nik, dtks, rt, rw, alamat, noHp)
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun ubahNasabah(
        id: Long,
        nama: String,
        nik: Long?,
        dtks: Boolean,
        rt: Int,
        rw: Int,
        alamat: String?,
        noHp: String?
    )
    {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.ubahNasabah(id, nama, nik, dtks, rt, rw, alamat, noHp)
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun nonaktifkanNasabah(id: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.nonaktifkanNasabah(id)
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}