package com.example.kelolabs.domain.usecase

import com.example.kelolabs.data.entity.DetailSetoranDenganInfo
import com.example.kelolabs.data.entity.PenjualanDenganDetail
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
                    totalBeratGram = setoranList.sumOf { it.detail.beratGram },
                    jumlahNasabah = setoranList.map { it.nasabah.id }.distinct().size,
                    setoranList = setoranList
                )
            }
    }

    // Hitung preview penjualan sebelum disimpan
    fun hitungPreviewPenjualan(
        stokTerpilih: List<StokKategori>,
        hargaPerKategori: Map<Long, Long> // kategoriId → hargaPerKg
    ): PreviewPenjualan {
        // Validasi semua kategori terpilih sudah ada harganya
        for (stok in stokTerpilih) {
            val harga = hargaPerKategori[stok.kategoriId]
                ?: throw Exception("Harga ${stok.namaKategori} belum diisi")
            if (harga <= 0)
                throw Exception("Harga ${stok.namaKategori} harus lebih dari 0")
        }

        val items = stokTerpilih.map { stok ->
            val hargaPerKg = hargaPerKategori[stok.kategoriId]!!
            // Konversi gram ke kg untuk hitung subtotal
            // beratGram / 1000 * hargaPerKg
            // Pakai perkalian dulu baru bagi, hindari kehilangan presisi
            val subtotal = stok.totalBeratGram * hargaPerKg / 1000L

            PreviewItem(
                kategoriId = stok.kategoriId,
                namaKategori = stok.namaKategori,
                totalBeratGram = stok.totalBeratGram,
                hargaPerKg = hargaPerKg,
                subtotal = subtotal
            )
        }

        return PreviewPenjualan(
            items = items,
            totalPenjualan = items.sumOf { it.subtotal }
        )
    }

    // Simpan penjualan final
    suspend fun simpanPenjualan(
        stokTerpilih: List<StokKategori>,
        hargaPerKategori: Map<Long, Long>,
        catatan: String? = null
    ): Long {
        if (stokTerpilih.isEmpty())
            throw Exception("Pilih minimal satu kategori")

        val preview = hitungPreviewPenjualan(stokTerpilih, hargaPerKategori)
        val nomorTransaksi = generateNomorTransaksi()

        val kategoriPenjualan = stokTerpilih.map { stok ->
            val item = preview.items.first { it.kategoriId == stok.kategoriId }
            com.example.kelolabs.data.repository.KategoriPenjualan(
                kategoriId = stok.kategoriId,
                namaKategori = stok.namaKategori,
                totalBeratGram = stok.totalBeratGram,
                hargaPerKg = item.hargaPerKg,
                subtotal = item.subtotal,
                setoranTerlibat = stok.setoranList.map { info ->
                    com.example.kelolabs.data.repository.SetoranTerlibat(
                        detailSetoranId = info.detail.id,
                        nasabahId = info.nasabah.id,
                        beratGram = info.detail.beratGram
                    )
                }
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

    suspend fun getPenjualanById(id: Long): PenjualanDenganDetail {
        return penjualanRepo.getPenjualanById(id)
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