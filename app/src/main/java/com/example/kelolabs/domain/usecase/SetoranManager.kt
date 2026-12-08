package com.example.kelolabs.domain.usecase

import com.example.kelolabs.data.entity.DetailSetoranDenganInfo
import com.example.kelolabs.data.entity.RekapBeratKategori
import com.example.kelolabs.data.entity.SesiDenganDetail
import com.example.kelolabs.data.repository.NasabahRepository
import com.example.kelolabs.data.repository.SetoranRepository
import kotlinx.coroutines.flow.Flow

class SetoranManager (
    private val setoranRepo: SetoranRepository,
    private val nasabahRepo: NasabahRepository
) {
//    Buat sesi baru
    suspend fun mulaiSesiSetoran(catatan: String? = null): Long {
        return setoranRepo.buatSesiSetoran(catatan)
    }

//    Tambah setoran ke sesi
    suspend fun tambahSetoran(
        sesiId: Long,
        nasabahId: Long,
        kategoriId: Long,
        beratGram: Long
    ) : Long {
        val nasabah = nasabahRepo.getNasabahById(nasabahId)
        if (!nasabah.isActive)
            throw Exception("Nasabah tidak aktif")

        if (beratGram <= 0)
            throw Exception("Berat ${nasabah.nama} harus lebih dari 0 gram")

        return setoranRepo.tambahDetailSetoran(
            sesiId = sesiId,
            nasabahId = nasabahId,
            kategoriId = kategoriId,
            beratGram = beratGram
        )
    }
//        Ubah setoran
    suspend fun ubahSetoran(detailId: Long, beratGram: Long) {
        if (beratGram <= 0)
            throw Exception("Berat harus lebih dari 0 gram")

        setoranRepo.ubahDetailSetoran(detailId, beratGram)
    }
//    Hapus setoran
    suspend fun hapusSetoran(detailId: Long) {
        setoranRepo.hapusDetailSetoran(detailId)
    }

//    Selesaikan sesi
    suspend fun selesaikanSesi(sesiId: Long) {
        // Ambil semua detail sesi ini
        val sesi = setoranRepo.getSesiDenganDetail(sesiId)

        // Pastikan ada minimal 1 nasabah
        if (sesi.details.isEmpty())
            throw Exception("Belum ada setoran dalam sesi ini")

        // Pastikan tidak ada berat 0
        val adaBeratNol = sesi.details.any { it.beratGram <= 0 }
        if (adaBeratNol)
            throw Exception("Ada setoran dengan berat 0, periksa kembali")

        setoranRepo.selesaikanSesi(sesiId)
    }

    // ── Ambil Data ────────────────────────────────────────

    fun getDetailBySesi(sesiId: Long): Flow<List<DetailSetoranDenganInfo>> {
        return setoranRepo.getDetailBySesi(sesiId)
    }

    fun getStokAvailable(): Flow<List<DetailSetoranDenganInfo>> {
        return setoranRepo.getStokAvailable()
    }

    fun getRekapBerat(): Flow<List<RekapBeratKategori>> {
        return setoranRepo.getRekapBeratPerKategori()
    }

    suspend fun getSesiDenganDetail(sesiId: Long): SesiDenganDetail {
        return setoranRepo.getSesiDenganDetail(sesiId)
    }
}