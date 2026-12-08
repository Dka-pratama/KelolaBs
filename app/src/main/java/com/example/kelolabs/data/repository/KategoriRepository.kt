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
        if (nama.isBlank()) throw Exception("Nama kategori tidak boleh kosong")
        val entity = KategoriSampahEntity(namaKategori = nama.trim())
        return dao.insert(entity)
    }

    suspend fun ubahKategori(id: Long, nama: String) {
        if (nama.isBlank()) throw Exception("Nama kategori tidak boleh kosong")
        val existing = dao.getById(id) ?: throw Exception("Kategori tidak ditemukan")
        dao.update(existing.copy(namaKategori = nama.trim()))
    }

    suspend fun nonaktifkanKategori(id: Long) {
        dao.getById(id) ?: throw Exception("Kategori tidak ditemukan")
        dao.nonaktifkan(id)
    }
}