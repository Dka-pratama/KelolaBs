package com.example.kelolabs.domain.usecase

import com.example.kelolabs.data.entity.DetailSetoranDenganInfo
import com.example.kelolabs.data.entity.PenjualanDenganDetail
import com.example.kelolabs.data.repository.KategoriPenjualan
import com.example.kelolabs.data.repository.PenjualanRepository
import com.example.kelolabs.data.repository.SetoranRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class PenjualanManager(
    private val penjualanRepo: PenjualanRepository,
    private val setoranRepo: SetoranRepository
) {

    // Ambil semua stok available, dikelompokkan per kategori
    suspend fun getStokPerKategori(): List<StokKategori> {
        val stokList = setoranRepo.getStokAvailable().first()

        // Kelompokkan berdasarkan kategoriId
        return stokList
            .groupBy { it.kategori.id }
            .map { (_, setoranList) ->
                val kategori = setoranList.first().kategori
                StokKategori(
                    kategoriId = kategori.id,
                    namaKategori = kategori.namaKategori,
                    hargaPerKg = kategori.hargaPerKg,
                    totalBeratGram = setoranList.sumOf { it.detail.sisaBeratGram },
                    jumlahNasabah = setoranList.map { it.nasabah.id }.distinct().size,
                    setoranList = setoranList
                )
            }
    }

    // Ringkasan sebelum simpan, memakai berat yang benar-benar dijual per kategori.
    suspend fun hitungPreviewPenjualan(
        beratDijualPerKategori: Map<Long, Long>,
        hargaPerKategori: Map<Long, Long>
    ): PreviewPenjualan {
        val stok = getStokPerKategori().associateBy { it.kategoriId }
        val items = beratDijualPerKategori.mapNotNull { (kategoriId, berat) ->
            if (berat <= 0) return@mapNotNull null
            val baris = stok[kategoriId] ?: throw Exception("Kategori tidak memiliki stok")
            if (berat > baris.totalBeratGram)
                throw Exception("Berat jual ${baris.namaKategori} melebihi stok")
            val harga = hargaPerKategori[kategoriId]
                ?: throw Exception("Harga ${baris.namaKategori} belum diisi")
            if (harga <= 0) throw Exception("Harga ${baris.namaKategori} harus lebih dari 0")
            PreviewItem(
                kategoriId = kategoriId,
                namaKategori = baris.namaKategori,
                totalBeratGram = berat,
                hargaPerKg = harga,
                subtotal = berat * harga / 1000L
            )
        }
        return PreviewPenjualan(
            items = items,
            totalPenjualan = items.sumOf { it.subtotal }
        )
    }

    // Simpan penjualan final; alokasi dihitung repository dari sisa stok saat transaksi.
    suspend fun simpanPenjualan(
        beratDijualPerKategori: Map<Long, Long>,
        hargaPerKategori: Map<Long, Long>,
        catatan: String? = null
    ): Long {
        if (beratDijualPerKategori.isEmpty() || beratDijualPerKategori.values.all { it <= 0 })
            throw Exception("Pilih minimal satu kategori")

        // Validasi ulang agar stok berubah antar-preview dan simpan tidak lolos.
        hitungPreviewPenjualan(beratDijualPerKategori, hargaPerKategori)
        val nomorTransaksi = generateNomorTransaksi()

        val stok = getStokPerKategori().associateBy { it.kategoriId }
        val kategoriPenjualan = beratDijualPerKategori.mapNotNull { (kategoriId, berat) ->
            if (berat <= 0) return@mapNotNull null
            val harga = hargaPerKategori[kategoriId] ?: return@mapNotNull null
            KategoriPenjualan(
                kategoriId = kategoriId,
                namaKategori = stok.getValue(kategoriId).namaKategori,
                beratDijualGram = berat,
                hargaPerKg = harga
            )
        }

        return penjualanRepo.simpanPenjualan(
            tanggal = System.currentTimeMillis(),
            nomorTransaksi = nomorTransaksi,
            kategoriTerpilih = kategoriPenjualan,
            catatan = catatan
        )
    }

    fun getRiwayatPenjualan(): Flow<List<PenjualanDenganDetail>> {
        return penjualanRepo.getAllPenjualan()
    }

    suspend fun batalkanPenjualan(id: Long) {
        penjualanRepo.batalkanPenjualan(id)
    }

    // Generate nomor transaksi otomatis — format: TRX-YYYYMMDD-XXXX
    private fun generateNomorTransaksi(): String {
        val now = System.currentTimeMillis()
        val sdf = java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.getDefault())
        val tanggal = sdf.format(java.util.Date(now))
        val random = (1000..9999).random()
        return "TRX-$tanggal-$random"
    }
}

// Data class pembantu
data class StokKategori(
    val kategoriId: Long,
    val namaKategori: String,
    val totalBeratGram: Long,
    val hargaPerKg: Long,
    val jumlahNasabah: Int,
    val setoranList: List<DetailSetoranDenganInfo>
)

data class PreviewPenjualan(
    val items: List<PreviewItem>,
    val totalPenjualan: Long
)

data class PreviewItem(
    val kategoriId: Long,
    val namaKategori: String,
    val totalBeratGram: Long,
    val hargaPerKg: Long,
    val subtotal: Long
)