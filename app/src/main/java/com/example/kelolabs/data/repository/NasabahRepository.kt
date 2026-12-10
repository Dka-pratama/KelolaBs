package com.example.kelolabs.data.repository

import com.example.kelolabs.data.entity.DetailSetoranDenganInfo
import com.example.kelolabs.data.entity.NasabahEntity
import com.example.kelolabs.data.entity.NilaiSetoran
import com.example.kelolabs.data.local.dao.DetailSetoranDao
import com.example.kelolabs.data.local.dao.NasabahDao
import kotlinx.coroutines.flow.Flow
import com.example.kelolabs.data.local.dao.AlokasiPenjualanDao
import com.example.kelolabs.data.local.dao.PengaturanDao
import kotlinx.coroutines.flow.map

class NasabahRepository(
    private val dao: NasabahDao,
    private val detailSetoranDao: DetailSetoranDao,
    private val alokasiDao: AlokasiPenjualanDao,
    private val pengaturanDao: PengaturanDao
) {

    fun getAllNasabah(): Flow<List<NasabahEntity>> {
        return dao.getAllAktif()
    }

    // Untuk layar daftar: aktif di atas, nonaktif di bawah.
    fun getSemuaNasabah(): Flow<List<NasabahEntity>> {
        return dao.getAll()
    }

    fun getSetoranNasabah(id: Long): Flow<List<DetailSetoranDenganInfo>> {
        return detailSetoranDao.getByNasabah(id)
    }

    fun cariNasabah(keyword: String): Flow<List<NasabahEntity>> {
        return dao.cari(keyword)
    }

    suspend fun getNasabahById(id: Long): NasabahEntity {
        return dao.getById(id) ?: throw Exception("Nasabah tidak ditemukan")
    }

    fun observeNasabah(id: Long): Flow<NasabahEntity?> {
        return dao.observeById(id)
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

    suspend fun aktifkanNasabah(id: Long) {
        dao.getById(id) ?: throw Exception("Nasabah tidak ditemukan")
        dao.aktifkan(id)
    }

    // Hapus permanen hanya untuk nasabah nonaktif yang belum punya transaksi.
    suspend fun hapusNasabah(id: Long) {
        val n = dao.getById(id) ?: throw Exception("Nasabah tidak ditemukan")
        if (n.isActive) throw Exception("Nonaktifkan dulu nasabah sebelum dihapus")
        if (dao.countTransaksi(id) > 0) throw Exception("Nasabah ini punya riwayat transaksi, tidak bisa dihapus")
        dao.deleteById(id)
    }

    fun getTotalTabungan(id: Long): Flow<Long> {
        return alokasiDao.getTotalTabungan(id)
    }

    fun observePersenPengelola(): Flow<Int> {
        return pengaturanDao.observe().map { it?.persentasePengelola ?: 2 }
    }

    fun getNilaiSetoran(id: Long): Flow<List<NilaiSetoran>> {
        return alokasiDao.getNilaiSetoran(id)
    }
}