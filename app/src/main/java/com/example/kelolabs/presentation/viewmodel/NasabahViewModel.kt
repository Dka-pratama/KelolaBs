package com.example.kelolabs.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kelolabs.data.entity.DetailSetoranDenganInfo
import com.example.kelolabs.data.entity.MutasiKasbonEntity
import com.example.kelolabs.data.entity.NasabahEntity
import com.example.kelolabs.data.local.dao.MutasiKasbonDao
import com.example.kelolabs.data.repository.NasabahRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.update

data class NasabahDetailState(
    val setoran: List<DetailSetoranDenganInfo> = emptyList(),
    val totalBeratGram: Long = 0,
    val totalTabungan: Long = 0L,      // kotor, sebelum potongan
    val sisaBawa: Long = 0L,
    val nilaiPerSetoran: Map<Long, Long> = emptyMap(),
    val persenPengelola: Int = 10,
    val kasbon: Long = 0L
) {
    val potongan: Long get() = totalTabungan * persenPengelola / 100
    val tabunganBersih: Long get() = totalTabungan - potongan + sisaBawa - kasbon
}

class NasabahViewModel(
    private val repository: NasabahRepository,
    private val kasbonDao: MutasiKasbonDao
) : ViewModel() {

    // ── State ─────────────────────────────────────────────

    private val _nasabahList = MutableStateFlow<List<NasabahEntity>>(emptyList())
    val nasabahList: StateFlow<List<NasabahEntity>> = _nasabahList.asStateFlow()

    private val _selectedNasabah = MutableStateFlow<NasabahEntity?>(null)
    val selectedNasabah: StateFlow<NasabahEntity?> = _selectedNasabah.asStateFlow()

    private val _detail = MutableStateFlow(NasabahDetailState())
    val detail: StateFlow<NasabahDetailState> = _detail.asStateFlow()

    private var detailJob: Job? = null
    private var nilaiJob: Job? = null
    private var tabunganJob: Job? = null
    private var sisaBawaJob: Job? = null
    private var persenJob: Job? = null
    private var kasbonJob: Job? = null
    private var nasabahJob: Job? = null

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _saveSuccess = MutableStateFlow(false)
    val saveSuccess: StateFlow<Boolean> = _saveSuccess.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // ── Init ──────────────────────────────────────────────

    init {
        loadNasabah()
    }

    // ── Fungsi ────────────────────────────────────────────

    private fun loadNasabah() {
        viewModelScope.launch {
            repository.getSemuaNasabah().collect { list ->
                _nasabahList.value = list
            }
        }
    }

    fun cariNasabah(keyword: String) {
        _searchQuery.value = keyword
        viewModelScope.launch {
            if (keyword.isBlank()) {
                repository.getSemuaNasabah().collect { _nasabahList.value = it }
            } else {
                repository.cariNasabah(keyword).collect { _nasabahList.value = it }
            }
        }
    }

    fun pilihNasabah(id: Long) {
        nasabahJob?.cancel()
        nasabahJob = viewModelScope.launch {
            repository.observeNasabah(id).collect { _selectedNasabah.value = it }
        }
        detailJob?.cancel()
        detailJob = viewModelScope.launch {
            repository.getSetoranNasabah(id).collect { setoran ->
                _detail.update {
                    it.copy(
                        setoran = setoran,
                        totalBeratGram = setoran.sumOf { s -> s.detail.beratGram }
                    )
                }
            }
        }
        tabunganJob?.cancel()
        tabunganJob = viewModelScope.launch {
            repository.getTotalTabungan(id).collect { total ->
                _detail.update { it.copy(totalTabungan = total) }
            }
        }
        sisaBawaJob?.cancel()
        sisaBawaJob = viewModelScope.launch {
            repository.observeSisaBawaTotal(id).collect { sisa ->
                _detail.update { it.copy(sisaBawa = sisa) }
            }
        }
        persenJob?.cancel()
        persenJob = viewModelScope.launch {
            repository.observePersenPengelola().collect { persen ->
                _detail.update { it.copy(persenPengelola = persen) }
            }
        }
        nilaiJob?.cancel()
        nilaiJob = viewModelScope.launch {
            repository.getNilaiSetoran(id).collect { list ->
                _detail.update { it.copy(nilaiPerSetoran = list.associate { n -> n.detailSetoranId to n.nilaiRupiah }) }
            }
        }
        kasbonJob?.cancel()
        kasbonJob = viewModelScope.launch {
            kasbonDao.observeSisaHutang(id).collect { sisa ->
                _detail.update { it.copy(kasbon = sisa) }
            }
        }
    }

    fun tambahKasbon(nasabahId: Long, nominal: Long) {
        if (nominal <= 0L || _isLoading.value) return
        _isLoading.value = true
        viewModelScope.launch {
            try {
                kasbonDao.insert(
                    MutasiKasbonEntity(
                        nasabahId = nasabahId,
                        tanggal = System.currentTimeMillis(),
                        jenis = "PINJAM",
                        nominal = nominal
                    )
                )
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun bayarHutang(nasabahId: Long, nominal: Long) {
        if (nominal <= 0L || _isLoading.value) return
        if (nominal > _detail.value.kasbon) {
            _error.value = "Nominal melebihi sisa hutang"
            return
        }
        _isLoading.value = true
        viewModelScope.launch {
            try {
                kasbonDao.insert(
                    MutasiKasbonEntity(
                        nasabahId = nasabahId,
                        tanggal = System.currentTimeMillis(),
                        jenis = "BAYAR_TUNAI",
                        nominal = nominal
                    )
                )
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun tambahNasabah(
        nama: String,
        nik: String?,
        dtks: Boolean,
        rt: Int,
        rw: Int,
        alamat: String?,
        noHp: String?
    ) {
        if (_isLoading.value) return
        _isLoading.value = true
        viewModelScope.launch {
            try {
                repository.tambahNasabah(nama, nik, dtks, rt, rw, alamat, noHp)
                _error.value = null
                _saveSuccess.value = true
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
        nik: String?,
        dtks: Boolean,
        rt: Int,
        rw: Int,
        alamat: String?,
        noHp: String?
    )
    {
        if (_isLoading.value) return
        _isLoading.value = true
        viewModelScope.launch {
            try {
                repository.ubahNasabah(id, nama, nik, dtks, rt, rw, alamat, noHp)
                _error.value = null
                _saveSuccess.value = true
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun nonaktifkanNasabah(id: Long) {
        if (_isLoading.value) return
        _isLoading.value = true
        viewModelScope.launch {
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

    fun aktifkanNasabah(id: Long) {
        if (_isLoading.value) return
        _isLoading.value = true
        viewModelScope.launch {
            try {
                repository.aktifkanNasabah(id)
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun hapusNasabah(id: Long, onSuccess: () -> Unit) {
        if (_isLoading.value) return
        _isLoading.value = true
        viewModelScope.launch {
            try {
                repository.hapusNasabah(id)
                _error.value = null
                onSuccess()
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

    fun consumeSaveSuccess() {
        _saveSuccess.value = false
    }
}