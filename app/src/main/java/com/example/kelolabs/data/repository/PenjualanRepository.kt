package com.example.kelolabs.data.repository

import com.example.kelolabs.data.entity.AlokasiPenjualanEntity
import com.example.kelolabs.data.entity.DetailPenjualanBsbEntity
import com.example.kelolabs.data.entity.PenjualanBsbEntity
import com.example.kelolabs.data.entity.PenjualanDenganDetail
import com.example.kelolabs.data.local.BankSampahDatabase
import com.example.kelolabs.data.local.dao.AlokasiPenjualanDao
import com.example.kelolabs.data.local.dao.DetailPenjualanBsbDao
import com.example.kelolabs.data.local.dao.DetailSetoranDao
import com.example.kelolabs.data.local.dao.PenjualanBsbDao
import com.example.kelolabs.data.local.dao.PeriodeTahunanDao
import com.example.kelolabs.data.local.dao.KategoriSampahDao
import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class PenjualanRepository(
    private val db: BankSampahDatabase,
    private val penjualanDao: PenjualanBsbDao,
    private val detailPenjualanDao: DetailPenjualanBsbDao,
    private val alokasiDao: AlokasiPenjualanDao,
    private val detailSetoranDao: DetailSetoranDao,
    private val periodeDao: PeriodeTahunanDao,
    private val kategoriDao: KategoriSampahDao
) {

    fun getAllPenjualan(): Flow<List<PenjualanDenganDetail>> {
        return penjualanDao.getAllDenganDetail()
    }

    suspend fun getPenjualanById(id: Long): PenjualanDenganDetail {
        return penjualanDao.getPenjualanDenganDetail(id)
            ?: throw Exception("Penjualan tidak ditemukan")
    }

    suspend fun getTotalPenjualanTahunan(tahun: String): Long {
        return penjualanDao.getTotalPenjualanTahunan(tahun) ?: 0L
    }

    // Simpan penjualan lengkap dengan detail dan alokasi
    // Ini operasi kompleks — semua atau tidak sama sekali (transaksi)
    suspend fun simpanPenjualan(
        tanggal: Long,
        nomorTransaksi: String,
        kategoriTerpilih: List<KategoriPenjualan>, // lihat data class di bawah
        catatan: String? = null
    ): Long = db.withTransaction {
        // Periode yang sudah ditutup = angka final, jangan tambah penjualan lagi.
        val tahun = Calendar.getInstance()
            .apply { timeInMillis = tanggal }
            .get(Calendar.YEAR)
        if (periodeDao.getByTahun(tahun)?.status == "CLOSED")
            throw Exception("Periode $tahun sudah ditutup, penjualan tidak bisa dicatat")

        // 1. Hitung total penjualan
        val totalPenjualan = kategoriTerpilih.sumOf { it.subtotal }

        // 2. Buat header penjualan
        val penjualan = PenjualanBsbEntity(
            nomorTransaksi = nomorTransaksi,
            tanggal = tanggal,
            totalPenjualan = totalPenjualan,
            catatan = catatan,
            status = "COMPLETED"
        )
        val penjualanId = penjualanDao.insert(penjualan)

        // 3. Proses tiap kategori
        for (kategori in kategoriTerpilih) {

            // 3a. Simpan detail penjualan per kategori
            val detailPenjualan = DetailPenjualanBsbEntity(
                penjualanId = penjualanId,
                kategoriId = kategori.kategoriId,
                namaKategoriSnapshot = kategori.namaKategori,
                totalBerat = kategori.totalBeratGram,
                hargaPerKg = kategori.hargaPerKg,
                subtotal = kategori.subtotal
            )
            val detailPenjualanId = detailPenjualanDao.insert(detailPenjualan)

            kategoriDao.updateHarga(kategori.kategoriId, kategori.hargaPerKg)

            // 3b. Buat alokasi untuk setiap setoran yang terlibat
            for (setoran in kategori.setoranTerlibat) {
                // Hitung nilai rupiah proporsional
                val nilaiRupiah = (setoran.beratGram * kategori.hargaPerKg) / 1000L

                val alokasi = AlokasiPenjualanEntity(
                    detailPenjualanId = detailPenjualanId,
                    detailSetoranId = setoran.detailSetoranId,
                    nasabahId = setoran.nasabahId,
                    berat = setoran.beratGram,
                    nilaiRupiah = nilaiRupiah
                )
                alokasiDao.insert(alokasi)

                // 3c. Update status setoran jadi SOLD
                detailSetoranDao.updateStatusSold(setoran.detailSetoranId)
            }
        }

        penjualanId
    }

    // Batalkan penjualan: simpan status VOID (bukan hapus) dan kembalikan stok.
    // Alokasi dibiarkan sebagai jejak; semua query pembagian hanya menghitung COMPLETED.
    suspend fun batalkanPenjualan(penjualanId: Long) = db.withTransaction {
        val penjualan = penjualanDao.getById(penjualanId)
            ?: throw Exception("Penjualan tidak ditemukan")
        if (penjualan.status != "COMPLETED")
            throw Exception("Penjualan ini tidak bisa dibatalkan")

        val tahun = Calendar.getInstance()
            .apply { timeInMillis = penjualan.tanggal }
            .get(Calendar.YEAR)
        if (periodeDao.getByTahun(tahun)?.status == "CLOSED")
            throw Exception("Periode $tahun sudah ditutup")

        penjualanDao.updateStatus(penjualanId, "VOID")
        detailSetoranDao.updateStatusAvailableByPenjualan(penjualanId)
    }
}

// Data class pembantu untuk input simpanPenjualan
data class KategoriPenjualan(
    val kategoriId: Long,
    val namaKategori: String,
    val totalBeratGram: Long,
    val hargaPerKg: Long,
    val subtotal: Long,
    val setoranTerlibat: List<SetoranTerlibat>
)

data class SetoranTerlibat(
    val detailSetoranId: Long,
    val nasabahId: Long,
    val beratGram: Long
)