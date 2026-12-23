package com.example.kelolabs.data.repository

import androidx.room.withTransaction
import com.example.kelolabs.data.entity.AlokasiPenjualanEntity
import com.example.kelolabs.data.entity.DetailPenjualanBsbEntity
import com.example.kelolabs.data.entity.PenjualanBsbEntity
import com.example.kelolabs.data.entity.PenjualanDenganDetail
import com.example.kelolabs.data.local.BankSampahDatabase
import com.example.kelolabs.data.local.dao.AlokasiPenjualanDao
import com.example.kelolabs.data.local.dao.DetailPenjualanBsbDao
import com.example.kelolabs.data.local.dao.DetailSetoranDao
import com.example.kelolabs.data.local.dao.KategoriSampahDao
import com.example.kelolabs.data.local.dao.PenjualanBsbDao
import com.example.kelolabs.data.local.dao.PeriodeTahunanDao
import com.example.kelolabs.domain.usecase.AlokasiProporsional
import com.example.kelolabs.domain.usecase.KontribusiStok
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

    fun getAllPenjualan(): Flow<List<PenjualanDenganDetail>> = penjualanDao.getAllDenganDetail()

    suspend fun simpanPenjualan(
        tanggal: Long,
        nomorTransaksi: String,
        kategoriTerpilih: List<KategoriPenjualan>,
        catatan: String? = null
    ): Long = db.withTransaction {
        val tahun = Calendar.getInstance()
            .apply { timeInMillis = tanggal }
            .get(Calendar.YEAR)
        if (periodeDao.getByTahun(tahun)?.status == "CLOSED")
            throw Exception("Periode $tahun sudah ditutup, penjualan tidak bisa dicatat")

        val penjualan = PenjualanBsbEntity(
            nomorTransaksi = nomorTransaksi,
            tanggal = tanggal,
            totalPenjualan = kategoriTerpilih.sumOf { subtotal(it.beratDijualGram, it.hargaPerKg) },
            catatan = catatan,
            status = "COMPLETED"
        )
        val penjualanId = penjualanDao.insert(penjualan)

        for (kategori in kategoriTerpilih) {
            val stok = detailSetoranDao.getStokByKategori(kategori.kategoriId)
            val alokasi = AlokasiProporsional.hitung(
                kontribusi = stok.map {
                    KontribusiStok(it.id, it.nasabahId, it.sisaBeratGram)
                },
                beratDijualGram = kategori.beratDijualGram,
                hargaPerKg = kategori.hargaPerKg
            )
            val subtotal = subtotal(kategori.beratDijualGram, kategori.hargaPerKg)

            val detailPenjualanId = detailPenjualanDao.insert(
                DetailPenjualanBsbEntity(
                    penjualanId = penjualanId,
                    kategoriId = kategori.kategoriId,
                    namaKategoriSnapshot = kategori.namaKategori,
                    totalBerat = kategori.beratDijualGram,
                    hargaPerKg = kategori.hargaPerKg,
                    subtotal = subtotal
                )
            )

            kategoriDao.updateHarga(kategori.kategoriId, kategori.hargaPerKg)

            alokasiDao.insertAll(alokasi.map {
                AlokasiPenjualanEntity(
                    detailPenjualanId = detailPenjualanId,
                    detailSetoranId = it.detailSetoranId,
                    nasabahId = it.nasabahId,
                    berat = it.beratGram,
                    nilaiRupiah = it.nilaiRupiah
                )
            })

            val stokById = stok.associateBy { it.id }
            alokasi.groupBy { it.detailSetoranId }
                .mapValues { (_, items) -> items.sumOf { it.beratGram } }
                .forEach { (detailId, terpakai) ->
                    val baris = stokById.getValue(detailId)
                    val sisa = baris.sisaBeratGram - terpakai
                    detailSetoranDao.updateSisa(
                        id = detailId,
                        sisa = sisa,
                        status = if (sisa > 0) "AVAILABLE" else "SOLD"
                    )
                }
        }

        penjualanId
    }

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

        alokasiDao.getByPenjualanOnce(penjualanId)
            .groupBy { it.detailSetoranId }
            .mapValues { (_, items) -> items.sumOf { it.berat } }
            .forEach { (detailId, dikembalikan) ->
                val baris = detailSetoranDao.getById(detailId) ?: return@forEach
                val sisa = (baris.sisaBeratGram + dikembalikan).coerceAtMost(baris.beratGram)
                detailSetoranDao.updateSisa(
                    id = detailId,
                    sisa = sisa,
                    status = if (sisa > 0) "AVAILABLE" else "SOLD"
                )
            }
    }

    private fun subtotal(beratGram: Long, hargaPerKg: Long): Long =
        beratGram * hargaPerKg / 1000L
}

data class KategoriPenjualan(
    val kategoriId: Long,
    val namaKategori: String,
    val beratDijualGram: Long,
    val hargaPerKg: Long,
    val subtotal: Long = beratDijualGram * hargaPerKg / 1000L
)
