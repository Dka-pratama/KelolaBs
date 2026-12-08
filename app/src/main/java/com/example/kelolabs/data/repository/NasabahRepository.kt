package com.example.kelolabs.data.repository

import com.example.kelolabs.data.entity.NasabahEntity
import com.example.kelolabs.data.local.dao.NasabahDao
import kotlinx.coroutines.flow.Flow

class NasabahRepository(private val dao: NasabahDao) {

    fun getAllNasabah(): Flow<List<NasabahEntity>> {
        return dao.getAllAktif()
    }

    fun cariNasabah(keyword: String): Flow<List<NasabahEntity>> {
        return dao.cari(keyword)
    }

    suspend fun getNasabahById(id: Long): NasabahEntity {
        return dao.getById(id) ?: throw Exception("Nasabah tidak ditemukan")
    }

    suspend fun tambahNasabah(
        nama: String,
        nik: Long? = null,
        dtks: Boolean = false,
        rt: Int,
        rw: Int,
        alamat: String? = null,
        noHp: String? = null
    ): Long {
        if (nama.isBlank()) throw Exception("Nama tidak boleh kosong")
        if (rt <= 0) throw Exception("RT tidak valid")
        if (rw <= 0) throw Exception("RW tidak valid")

        val entity = NasabahEntity(
            nama = nama.trim(),
            nik = nik,
            dtks = dtks,
            rt = rt,
            rw = rw,
            alamat = alamat?.trim(),
            noHp = noHp?.trim()
        )
        return dao.insert(entity)
    }

    suspend fun ubahNasabah(
        id: Long,
        nama: String,
        nik: Long?,
        dtks: Boolean = false,
        rt: Int,
        rw: Int,
        alamat: String? = null,
        noHp: String? = null
    ) {
        if (nama.isBlank()) throw Exception("Nama tidak boleh kosong")

        val existing = dao.getById(id) ?: throw Exception("Nasabah tidak ditemukan")
        val updated = existing.copy(
            nama = nama.trim(),
            nik = nik,
            dtks = dtks,
            rt = rt,
            rw = rw,
            alamat = alamat?.trim(),
            noHp = noHp?.trim()
        )
        dao.update(updated)
    }

    suspend fun nonaktifkanNasabah(id: Long) {
        dao.getById(id) ?: throw Exception("Nasabah tidak ditemukan")
        dao.nonaktifkan(id)
    }
}