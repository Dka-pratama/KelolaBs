package com.example.kelolabs.data.repository

import com.example.kelolabs.data.entity.DetailSetoranDenganInfo
import com.example.kelolabs.data.entity.DetailSetoranEntity
import com.example.kelolabs.data.entity.SesiSetoranEntity
import com.example.kelolabs.data.local.dao.DetailSetoranDao
import com.example.kelolabs.data.local.dao.SesiSetoranDao
import kotlinx.coroutines.flow.Flow

class SetoranRepository(
    private val sesiDao: SesiSetoranDao,
    private val detailDao: DetailSetoranDao
) {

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
        if (detailDao.getBySesiOnce(sesiId).isEmpty())
            throw Exception("Sesi tidak boleh kosong")
        sesiDao.updateStatus(sesiId, "COMPLETED")
    }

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

        val sesi = sesiDao.getById(sesiId)
            ?: throw Exception("Sesi tidak ditemukan")
        if (hanyaSesiDraft && sesi.status != "DRAFT")
            throw Exception("Sesi sudah selesai, tidak bisa tambah setoran")

        val detail = DetailSetoranEntity(
            sesiId = sesiId,
            nasabahId = nasabahId,
            kategoriId = kategoriId,
            beratGram = beratGram,
            sisaBeratGram = beratGram,
            status = "AVAILABLE",
            createdAt = createdAt
        )
        return detailDao.insert(detail)
    }

    suspend fun ubahDetailSetoran(detailId: Long, beratGram: Long) {
        if (beratGram <= 0)
            throw Exception("Berat harus lebih dari 0")

        val existing = detailDao.getById(detailId)
            ?: throw Exception("Detail setoran tidak ditemukan")
        if (existing.status != "AVAILABLE" || existing.sisaBeratGram != existing.beratGram)
            throw Exception("Setoran sudah sebagian terjual, tidak bisa diubah")

        detailDao.update(existing.copy(beratGram = beratGram, sisaBeratGram = beratGram))
    }

    suspend fun hapusDetailSetoran(detailId: Long) {
        val existing = detailDao.getById(detailId)
            ?: throw Exception("Detail setoran tidak ditemukan")
        if (existing.status != "AVAILABLE" || existing.sisaBeratGram != existing.beratGram)
            throw Exception("Setoran sudah sebagian terjual, tidak bisa dihapus")

        detailDao.delete(detailId)
    }

    fun getAllDetailSetoran(): Flow<List<DetailSetoranDenganInfo>> = detailDao.getAllDenganInfo()

    fun getDetailBySesi(sesiId: Long): Flow<List<DetailSetoranDenganInfo>> = detailDao.getBySesi(sesiId)

    fun getStokAvailable(): Flow<List<DetailSetoranDenganInfo>> = detailDao.getStokAvailable()

    suspend fun hapusSetoranNasabah(sesiId: Long, nasabahId: Long) {
        if (detailDao.hapusByNasabahDiSesi(sesiId, nasabahId) == 0)
            throw Exception("Setoran tidak ditemukan atau sudah terjual")
    }
}
