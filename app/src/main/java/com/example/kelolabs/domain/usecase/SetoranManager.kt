package com.example.kelolabs.domain.usecase

import androidx.room.withTransaction
import com.example.kelolabs.data.entity.DetailSetoranDenganInfo
import com.example.kelolabs.data.local.BankSampahDatabase
import com.example.kelolabs.data.repository.NasabahRepository
import com.example.kelolabs.data.repository.SetoranRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class SetoranManager(
    private val db: BankSampahDatabase,
    private val setoranRepo: SetoranRepository,
    private val nasabahRepo: NasabahRepository
) {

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

    fun getSemuaSetoran(): Flow<List<DetailSetoranDenganInfo>> = setoranRepo.getAllDetailSetoran()

    suspend fun ambilDetailSesi(sesiId: Long): List<DetailSetoranDenganInfo> {
        return setoranRepo.getDetailBySesi(sesiId).first()
    }

    suspend fun ubahKartuSetoran(
        sesiId: Long,
        nasabahId: Long,
        perubahan: List<Pair<Long, Long>>,
        tambahan: List<Pair<Long, Long>>,
        hapus: List<Long>,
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

    suspend fun hapusSetoranNasabah(sesiId: Long, nasabahId: Long) {
        setoranRepo.hapusSetoranNasabah(sesiId, nasabahId)
    }
}
