package com.example.kelolabs.data.repository

import com.example.kelolabs.data.entity.DetailSetoranEntity
import com.example.kelolabs.data.entity.DetailSetoranDenganInfo
import com.example.kelolabs.data.entity.RekapBeratKategori
import com.example.kelolabs.data.entity.SesiDenganDetail
import com.example.kelolabs.data.entity.SesiSetoranEntity
import com.example.kelolabs.data.local.dao.DetailSetoranDao
import com.example.kelolabs.data.local.dao.SesiSetoranDao
import kotlinx.coroutines.flow.Flow

class SetoranRepository(
    private val sesiDao: SesiSetoranDao,
    private val detailDao: DetailSetoranDao
) {

    // ── Sesi ──────────────────────────────────────────────

    suspend fun buatSesiSetoran(catatan: String? = null): Long {
        val sesi = SesiSetoranEntity(
            tanggal = System.currentTimeMillis(),
            catatan = catatan,
            status = "DRAFT"
        )
        return sesiDao.insert(sesi)
    }

    suspend fun selesaikanSesi(sesiId: Long) {
        val sesi = sesiDao.getById(sesiId)
            ?: throw Exception("Sesi tidak ditemukan")
        if (sesi.status != "DRAFT")
            throw Exception("Sesi sudah selesai")

        // Pastikan sesi tidak kosong
        val details = detailDao.getBySesiOnce(sesiId)
        if (details.isEmpty())
            throw Exception("Sesi tidak boleh kosong")

        sesiDao.updateStatus(sesiId, "COMPLETED")
    }

    fun getAllSesi(): Flow<List<SesiSetoranEntity>> {
        return sesiDao.getAll()
    }

    suspend fun getSesiDenganDetail(sesiId: Long): SesiDenganDetail {
        return sesiDao.getSesiDenganDetail(sesiId)
            ?: throw Exception("Sesi tidak ditemukan")
    }

    // ── Detail Setoran ────────────────────────────────────

    suspend fun tambahDetailSetoran(
        sesiId: Long,
        nasabahId: Long,
        kategoriId: Long,
        beratGram: Long,
        hanyaSesiDraft: Boolean = true,
        createdAt: Long = System.currentTimeMillis()
    ): Long {
        if (beratGram <= 0)
            throw Exception("Berat harus lebih dari 0")

        // Pastikan sesi masih DRAFT (kecuali dipanggil dari alur edit kartu).
        val sesi = sesiDao.getById(sesiId)
            ?: throw Exception("Sesi tidak ditemukan")
        if (hanyaSesiDraft && sesi.status != "DRAFT")
            throw Exception("Sesi sudah selesai, tidak bisa tambah setoran")

        val detail = DetailSetoranEntity(
            sesiId = sesiId,
            nasabahId = nasabahId,
            kategoriId = kategoriId,
            beratGram = beratGram,
            status = "AVAILABLE",
            createdAt = createdAt
        )
        return detailDao.insert(detail)
    }

    suspend fun ubahDetailSetoran(
        detailId: Long,
        beratGram: Long
    ) {
        if (beratGram <= 0)
            throw Exception("Berat harus lebih dari 0")

        val existing = detailDao.getById(detailId)
            ?: throw Exception("Detail setoran tidak ditemukan")
        if (existing.status != "AVAILABLE")
            throw Exception("Setoran sudah terjual, tidak bisa diubah")

        detailDao.update(existing.copy(beratGram = beratGram))
    }

    suspend fun hapusDetailSetoran(detailId: Long) {
        val existing = detailDao.getById(detailId)
            ?: throw Exception("Detail setoran tidak ditemukan")
        if (existing.status != "AVAILABLE")
            throw Exception("Setoran sudah terjual, tidak bisa dihapus")

        detailDao.delete(detailId)
    }

    fun getAllDetailSetoran(): Flow<List<DetailSetoranDenganInfo>> {
        return detailDao.getAllDenganInfo()
    }

    fun getDetailBySesi(sesiId: Long): Flow<List<DetailSetoranDenganInfo>> {
        return detailDao.getBySesi(sesiId)
    }

    fun getDetailByNasabah(nasabahId: Long): Flow<List<DetailSetoranDenganInfo>> {
        return detailDao.getByNasabah(nasabahId)
    }

    fun getStokAvailable(): Flow<List<DetailSetoranDenganInfo>> {
        return detailDao.getStokAvailable()
    }

    fun getRekapBeratPerKategori(): Flow<List<RekapBeratKategori>> {
        return detailDao.getRekapBeratPerKategori()
    }

    suspend fun hapusSetoranNasabah(sesiId: Long, nasabahId: Long) {
        val terhapus = detailDao.hapusByNasabahDiSesi(sesiId, nasabahId)
        if (terhapus == 0) throw Exception("Setoran tidak ditemukan atau sudah terjual")
    }
}