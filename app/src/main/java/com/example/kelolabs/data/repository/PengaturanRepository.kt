package com.example.kelolabs.data.repository

import com.example.kelolabs.data.entity.PengaturanEntity
import com.example.kelolabs.data.local.dao.PengaturanDao
import kotlinx.coroutines.flow.Flow

class PengaturanRepository(private val dao: PengaturanDao) {

    fun observe(): Flow<PengaturanEntity?> = dao.observe()

    suspend fun get(): PengaturanEntity {
        dao.get()?.let { return it }
        val default = PengaturanEntity()
        dao.insert(default)
        return default
    }

    suspend fun ubahProfil(namaUnit: String, alamat: String?) {
        if (namaUnit.isBlank()) throw Exception("Nama unit tidak boleh kosong")
        val current = get()
        dao.update(
            current.copy(
                namaBankSampah = namaUnit.trim(),
                alamat = alamat?.trim()?.ifBlank { null }
            )
        )
    }

    suspend fun ubahPengelola(nama: String?, noHp: String?) {
        val current = get()
        dao.update(
            current.copy(
                namaPengelola = nama?.trim()?.ifBlank { null },
                noHp = noHp?.trim()?.ifBlank { null }
            )
        )
    }

    suspend fun ubahTema(mode: String) {
        get() // pastikan baris pengaturan sudah ada sebelum update
        dao.updateTheme(mode)
    }

    suspend fun ubahSkalaUkuran(skala: Float) {
        if (skala !in 0.7f..1.5f) throw Exception("Skala ukuran tidak valid")
        val current = get()
        dao.update(current.copy(skalaUkuran = skala))
    }

    suspend fun ubahPersentase(persen: Int) {
        if (persen !in 0..100) throw Exception("Persentase harus 0 sampai 100")
        get()
        dao.updatePersentase(persen)
    }

    suspend fun catatBackup(waktu: Long) {
        val current = get()
        dao.update(current.copy(lastBackupAt = waktu))
    }
}
