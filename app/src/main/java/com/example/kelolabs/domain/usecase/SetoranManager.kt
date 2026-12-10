package com.example.kelolabs.domain.usecase

import androidx.room.withTransaction
import com.example.kelolabs.data.entity.DetailSetoranDenganInfo
import com.example.kelolabs.data.entity.RekapBeratKategori
import com.example.kelolabs.data.entity.SesiDenganDetail
import com.example.kelolabs.data.local.BankSampahDatabase
import com.example.kelolabs.data.repository.NasabahRepository
import com.example.kelolabs.data.repository.SetoranRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class SetoranManager (
    private val db: BankSampahDatabase,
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
//    Simpan setoran 1 nasabah (beberapa kategori) dalam satu sesi selesai
    suspend fun simpanSetoran(nasabahId: Long, items: List<Pair<Long, Long>>) {
        if (items.isEmpty())
            throw Exception("Belum ada kategori")

        val nasabah = nasabahRepo.getNasabahById(nasabahId)
        if (!nasabah.isActive)
            throw Exception("Nasabah tidak aktif")
        if (items.any { it.second <= 0 })
            throw Exception("Berat ${nasabah.nama} harus lebih dari 0 gram")

        db.withTransaction {
            val sesiId = setoranRepo.buatSesiSetoran()
            items.forEach { (kategoriId, beratGram) ->
                setoranRepo.tambahDetailSetoran(sesiId, nasabahId, kategoriId, beratGram)
            }
            setoranRepo.selesaikanSesi(sesiId)
        }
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

    fun getSemuaSetoran(): Flow<List<DetailSetoranDenganInfo>> {
        return setoranRepo.getAllDetailSetoran()
    }

    fun getDetailBySesi(sesiId: Long): Flow<List<DetailSetoranDenganInfo>> {
        return setoranRepo.getDetailBySesi(sesiId)
    }

    suspend fun ambilDetailSesi(sesiId: Long): List<DetailSetoranDenganInfo> {
        return setoranRepo.getDetailBySesi(sesiId).first()
    }

    // Edit kartu setoran yang belum terjual: ubah berat, tambah kategori, hapus baris.
    suspend fun ubahKartuSetoran(
        sesiId: Long,
        nasabahId: Long,
        perubahan: List<Pair<Long, Long>>, // detailId -> beratGram
        tambahan: List<Pair<Long, Long>>,  // kategoriId -> beratGram
        hapus: List<Long>,                 // detailId
        waktu: Long = System.currentTimeMillis()
    ) {
        if (perubahan.isEmpty() && tambahan.isEmpty())
            throw Exception("Minimal harus ada 1 kategori")

        db.withTransaction {
            perubahan.forEach { (detailId, beratGram) ->
                if (beratGram <= 0) throw Exception("Berat harus lebih dari 0 gram")
                setoranRepo.ubahDetailSetoran(detailId, beratGram)
            }
            tambahan.forEach { (kategoriId, beratGram) ->
                if (beratGram <= 0) throw Exception("Berat harus lebih dari 0 gram")
                setoranRepo.tambahDetailSetoran(
                    sesiId = sesiId,
                    nasabahId = nasabahId,
                    kategoriId = kategoriId,
                    beratGram = beratGram,
                    hanyaSesiDraft = false,
                    createdAt = waktu
                )
            }
            hapus.forEach { setoranRepo.hapusDetailSetoran(it) }
        }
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

    suspend fun hapusSetoranNasabah(sesiId: Long, nasabahId: Long) {
        setoranRepo.hapusSetoranNasabah(sesiId, nasabahId)
    }
}