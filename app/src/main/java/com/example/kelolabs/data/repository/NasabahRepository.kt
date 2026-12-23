package com.example.kelolabs.data.repository

import android.database.sqlite.SQLiteConstraintException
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
    private val pengaturanDao: PengaturanDao,
    private val pembagianDao: com.example.kelolabs.data.local.dao.PembagianTahunanDao
) {

    fun getAllNasabah(): Flow<List<NasabahEntity>> {
        return dao.getAllAktif()
    }

    // Untuk layar daftar: aktif di atas, nonaktif di bawah.
    fun getSemuaNasabah(): Flow<List<NasabahEntity>> {
        return dao.getAll()
    }

    suspend fun getSemuaNasabahSekali(): List<NasabahEntity> = dao.getAllOnce()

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
        nik: String? = null,
        dtks: Boolean = false,
        rt: Int,
        rw: Int,
        alamat: String? = null,
        noHp: String? = null
    ): Long {
        if (nama.isBlank()) throw Exception("Nama tidak boleh kosong")
        val nikFix = nik?.trim()
        if (nikFix.isNullOrBlank() || nikFix.length != 16 || !nikFix.all { it.isDigit() }) {
            throw Exception("NIK harus 16 digit")
        }
        if (rt !in 1..999) throw Exception("RT harus 1-3 digit")
        if (rw !in 1..999) throw Exception("RW harus 1-3 digit")

        val entity = NasabahEntity(
            nama = nama.trim(),
            nik = nikFix,
            dtks = dtks,
            rt = rt,
            rw = rw,
            alamat = alamat?.trim(),
            noHp = noHp?.trim()
        )
        return try {
            dao.insert(entity)
        } catch (e: SQLiteConstraintException) {
            throw Exception("NIK sudah terdaftar. Gunakan NIK lain.")
        }
    }

    suspend fun ubahNasabah(
        id: Long,
        nama: String,
        nik: String?,
        dtks: Boolean = false,
        rt: Int,
        rw: Int,
        alamat: String? = null,
        noHp: String? = null
    ) {
        if (nama.isBlank()) throw Exception("Nama tidak boleh kosong")
        val nikFix = nik?.trim()
        if (nikFix.isNullOrBlank() || nikFix.length != 16 || !nikFix.all { it.isDigit() }) {
            throw Exception("NIK harus 16 digit")
        }
        if (rt !in 1..999) throw Exception("RT harus 1-3 digit")
        if (rw !in 1..999) throw Exception("RW harus 1-3 digit")

        val existing = dao.getById(id) ?: throw Exception("Nasabah tidak ditemukan")
        val updated = existing.copy(
            nama = nama.trim(),
            nik = nikFix,
            dtks = dtks,
            rt = rt,
            rw = rw,
            alamat = alamat?.trim(),
            noHp = noHp?.trim()
        )
        try {
            dao.update(updated)
        } catch (e: SQLiteConstraintException) {
            throw Exception("NIK sudah terdaftar. Gunakan NIK lain.")
        }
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
        return alokasiDao.getTabunganBelumDibagi(id)
    }

    fun observeSisaBawaTotal(id: Long): Flow<Long> {
        return pembagianDao.observeSisaBawaTotal(id)
    }

    fun observePersenPengelola(): Flow<Int> {
        return pengaturanDao.observe().map { it?.persentasePengelola ?: 10 }
    }

    fun getNilaiSetoran(id: Long): Flow<List<NilaiSetoran>> {
        return alokasiDao.getNilaiSetoran(id)
    }
}