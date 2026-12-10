package com.example.kelolabs.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kelolabs.data.entity.KategoriSampahEntity
import com.example.kelolabs.data.repository.KategoriRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class KategoriViewModel(
    private val repository: KategoriRepository
) : ViewModel() {
    private val _kategoriList = MutableStateFlow<List<KategoriSampahEntity>>(emptyList())
    val kategoriList: StateFlow<List<KategoriSampahEntity>> = _kategoriList.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init { loadKategori() }

    private fun loadKategori() {
        viewModelScope.launch {
            repository.getAllKategori().collect { _kategoriList.value = it }
        }
    }

    fun tambahKategori(nama: String, hargaPerKg: Long) {
        viewModelScope.launch {
            try {
                repository.tambahKategori(nama, hargaPerKg)
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun ubahKategori(id: Long, nama: String, hargaPerKg: Long) {
        viewModelScope.launch {
            try {
                repository.ubahKategori(id, nama, hargaPerKg)
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun nonaktifkanKategori(id: Long) {
        viewModelScope.launch {
            try {
                repository.nonaktifkanKategori(id)
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }
}