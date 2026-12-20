package com.example.kelolabs.presentation.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kelolabs.data.entity.PengaturanEntity
import com.example.kelolabs.data.repository.PengaturanRepository
import com.example.kelolabs.domain.usecase.BackupManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PengaturanViewModel(
    private val repository: PengaturanRepository,
    private val backupManager: BackupManager
) : ViewModel() {

    val pengaturan: StateFlow<PengaturanEntity?> = repository.observe()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    private val _sedangProses = MutableStateFlow(false)
    val sedangProses: StateFlow<Boolean> = _sedangProses.asStateFlow()

    private val _restoreSelesai = MutableStateFlow(false)
    val restoreSelesai: StateFlow<Boolean> = _restoreSelesai.asStateFlow()

    init {
        viewModelScope.launch { runCatching { repository.get() } }
    }

    fun ubahProfil(namaUnit: String, alamat: String) {
        viewModelScope.launch {
            try {
                repository.ubahProfil(namaUnit, alamat)
                _pesan.value = "Profil bank sampah disimpan"
            } catch (e: Exception) {
                _pesan.value = e.message ?: "Gagal menyimpan profil"
            }
        }
    }

    fun ubahPengelola(nama: String, noHp: String) {
        viewModelScope.launch {
            try {
                repository.ubahPengelola(nama, noHp)
                _pesan.value = "Informasi pengelola disimpan"
            } catch (e: Exception) {
                _pesan.value = e.message ?: "Gagal menyimpan pengelola"
            }
        }
    }

    fun ubahTema(mode: String) {
        viewModelScope.launch {
            try {
                repository.ubahTema(mode)
            } catch (e: Exception) {
                _pesan.value = e.message ?: "Gagal mengubah tema"
            }
        }
    }

    fun ubahPersentase(persen: Int) {
        viewModelScope.launch {
            try {
                repository.ubahPersentase(persen)
                _pesan.value = "Bagi hasil disimpan"
            } catch (e: Exception) {
                _pesan.value = e.message ?: "Gagal menyimpan bagi hasil"
            }
        }
    }

    fun backup() {
        viewModelScope.launch {
            _sedangProses.value = true
            try {
                val waktu = backupManager.backup()
                repository.catatBackup(waktu)
                _pesan.value = "Backup berhasil disimpan"
            } catch (e: Exception) {
                _pesan.value = "Backup gagal: ${e.message}"
            } finally {
                _sedangProses.value = false
            }
        }
    }

    fun adaBackup(): Boolean = backupManager.adaBackup()

    fun ekspor(uri: Uri) {
        viewModelScope.launch {
            _sedangProses.value = true
            try {
                backupManager.ekspor(uri)
                _pesan.value = "Backup diekspor"
            } catch (e: Exception) {
                _pesan.value = "Ekspor gagal: ${e.message}"
            } finally {
                _sedangProses.value = false
            }
        }
    }

    fun restoreLokal() {
        viewModelScope.launch {
            _sedangProses.value = true
            try {
                backupManager.restore()
                _restoreSelesai.value = true
            } catch (e: Exception) {
                _pesan.value = "Restore gagal: ${e.message}"
                _sedangProses.value = false
            }
        }
    }

    fun restoreDari(uri: Uri) {
        viewModelScope.launch {
            _sedangProses.value = true
            try {
                backupManager.restoreDari(uri)
                _restoreSelesai.value = true
            } catch (e: Exception) {
                _pesan.value = "Restore gagal: ${e.message}"
                _sedangProses.value = false
            }
        }
    }

    fun clearPesan() {
        _pesan.value = null
    }
}
