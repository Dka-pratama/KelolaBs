package com.example.kelolabs.data.repository

import com.example.kelolabs.data.entity.KategoriSampahEntity
import com.example.kelolabs.data.local.dao.KategoriSampahDao
import kotlinx.coroutines.flow.Flow

class KategoriRepository(private val dao: KategoriSampahDao) {

    fun getAllKategori(): Flow<List<KategoriSampahEntity>> {
        return dao.getAllAktif()
    }

    suspend fun getById(id: Long): KategoriSampahEntity {
        return dao.getById(id) ?: throw Exception("Kategori tidak ditemukan")
    }

    suspend fun tambahKategori(nama: String): Long {
        val bersih = rapikanNama(nama)
        if (bersih.isEmpty()) throw Exception("Nama kategori tidak boleh kosong")
        return dao.insert(KategoriSampahEntity(namaKategori = bersih))
    }

    suspend fun ubahKategori(id: Long, nama: String) {
        val bersih = rapikanNama(nama)
        if (bersih.isEmpty()) throw Exception("Nama kategori tidak boleh kosong")
        val existing = dao.getById(id) ?: throw Exception("Kategori tidak ditemukan")
        dao.update(existing.copy(namaKategori = bersih))
    }

    // Enter / spasi berlebih dari paste atau keyboard dirapatkan jadi satu spasi.
    private fun rapikanNama(nama: String) = nama.replace(Regex("\\s+"), " ").trim()

    suspend fun nonaktifkanKategori(id: Long) {
        dao.getById(id) ?: throw Exception("Kategori tidak ditemukan")
        dao.nonaktifkan(id)
    }
}