package com.example.kelolabs.data.repository

import com.example.kelolabs.data.entity.PembagianTahunanEntity
import com.example.kelolabs.data.entity.PembagianDenganNasabah
import com.example.kelolabs.data.entity.PeriodeTahunanEntity
import com.example.kelolabs.data.local.dao.AlokasiPenjualanDao
import com.example.kelolabs.data.local.dao.NasabahDao
import com.example.kelolabs.data.local.dao.PembagianTahunanDao
import com.example.kelolabs.data.local.dao.PenjualanBsbDao
import com.example.kelolabs.data.local.dao.PeriodeTahunanDao
import kotlinx.coroutines.flow.Flow

class PembagianRepository(
    private val periodeDao: PeriodeTahunanDao,
    private val pembagianDao: PembagianTahunanDao,
    private val penjualanDao: PenjualanBsbDao,
    private val alokasiDao: AlokasiPenjualanDao,
    private val nasabahDao: NasabahDao
) {

    fun getAllPeriode(): Flow<List<PeriodeTahunanEntity>> {
        return periodeDao.getAll()
    }

    suspend fun getPeriodeByTahun(tahun: Int): PeriodeTahunanEntity? {
        return periodeDao.getByTahun(tahun)
    }

    fun getPembagianByPeriode(periodeId: Long): Flow<List<PembagianDenganNasabah>> {
        return pembagianDao.getByPeriode(periodeId)
    }

    fun getPembagianByNasabah(nasabahId: Long): Flow<List<PembagianDenganNasabah>> {
        return pembagianDao.getByNasabah(nasabahId)
    }

    suspend fun hitungDanSimpanPembagian(tahun: Int, persenPengelola: Int) {
        // Pastikan periode belum ditutup
        val existing = periodeDao.getByTahun(tahun)
        if (existing != null && existing.status == "CLOSED")
            throw Exception("Periode $tahun sudah ditutup")

        val tahunStr = tahun.toString()

        // 1. Ambil total penjualan tahun ini
        val totalGross = penjualanDao.getTotalPenjualanTahunan(tahunStr) ?: 0L
        if (totalGross == 0L)
            throw Exception("Tidak ada penjualan di tahun $tahun")

        // 2. Hitung bagian pengelola dan nasabah sesuai pengaturan
        val bagianPengelola = totalGross * persenPengelola / 100
        val bagianNasabah = totalGross - bagianPengelola

        // 3. Semua nasabah (termasuk nonaktif) yang punya kontribusi tahun ini,
        //    supaya nasabah yang berhenti di tengah tahun tetap menerima bagiannya.
        val semuaNasabah = nasabahDao.getAllTermasukNonaktif()
        if (semuaNasabah.isEmpty())
            throw Exception("Tidak ada nasabah")

        // 4. Hitung kontribusi tiap nasabah
        val kontribusiMap = mutableMapOf<Long, Long>()
        var totalKontribusi = 0L

        for (nasabah in semuaNasabah) {
            val kontribusi = alokasiDao
                .getTotalKontribusiNasabah(nasabah.id, tahunStr) ?: 0L
            if (kontribusi > 0) {
                kontribusiMap[nasabah.id] = kontribusi
                totalKontribusi += kontribusi
            }
        }

        if (totalKontribusi == 0L)
            throw Exception("Tidak ada kontribusi nasabah")

        // 5. Hitung pembagian tiap nasabah dengan largest remainder
        val pembagianList = hitungLargestRemainder(
            kontribusiMap, bagianNasabah, totalKontribusi
        )

        // 6. Simpan atau update periode
        val periodeId = if (existing == null) {
            val periode = PeriodeTahunanEntity(
                tahun = tahun,
                totalGross = totalGross,
                bagianPengelola = bagianPengelola,
                bagianNasabah = bagianNasabah,
                status = "READY"
            )
            periodeDao.insert(periode)
        } else {
            periodeDao.update(
                existing.copy(
                    totalGross = totalGross,
                    bagianPengelola = bagianPengelola,
                    bagianNasabah = bagianNasabah,
                    status = "READY"
                )
            )
            existing.id
        }

        // 7. Simpan pembagian tiap nasabah
        val entities = pembagianList.map { (nasabahId, jumlah) ->
            PembagianTahunanEntity(
                periodeId = periodeId,
                nasabahId = nasabahId,
                totalKontribusi = kontribusiMap[nasabahId] ?: 0L,
                jumlahDiterima = jumlah,
                statusPembayaran = "UNPAID"
            )
        }
        pembagianDao.gantiPeriode(periodeId, entities)
    }

    suspend fun tutupPeriode(periodeId: Long) {
        val periode = periodeDao.getById(periodeId)
            ?: throw Exception("Periode tidak ditemukan")
        if (periode.status == "CLOSED")
            throw Exception("Periode sudah ditutup")

        periodeDao.update(
            periode.copy(
                status = "CLOSED",
                tanggalPenutupan = System.currentTimeMillis()
            )
        )
    }

    suspend fun catatPembayaran(pembagianId: Long, jumlahDiambil: Long) {
        pastikanPeriodeTerbuka(pembagianId)
        pembagianDao.bayarDenganSisaBawa(pembagianId, System.currentTimeMillis(), jumlahDiambil)
    }

    suspend fun batalkanPembayaran(pembagianId: Long) {
        pastikanPeriodeTerbuka(pembagianId)
        pembagianDao.updateStatusBelumBayar(pembagianId)
    }

    fun observeSisaBawaTotal(nasabahId: Long): kotlinx.coroutines.flow.Flow<Long> {
        return pembagianDao.observeSisaBawaTotal(nasabahId)
    }

    suspend fun getSisaBawaSebelumTahun(nasabahId: Long, tahun: Int): Long {
        return pembagianDao.getSisaBawaSebelumTahun(nasabahId, tahun)
    }

    // Periode tertutup = angka final, status bayar tidak boleh diubah lagi.
    private suspend fun pastikanPeriodeTerbuka(pembagianId: Long) {
        if (pembagianDao.getPeriodeStatus(pembagianId) == "CLOSED")
            throw Exception("Periode sudah ditutup, status pembayaran tidak bisa diubah")
    }

    // Algoritma largest remainder — mencegah selisih pembulatan
    private fun hitungLargestRemainder(
        kontribusiMap: Map<Long, Long>,
        totalBagian: Long,
        totalKontribusi: Long
    ): Map<Long, Long> {
        // Hitung bagian dasar (bulatkan ke bawah)
        val bagianDasar = kontribusiMap.mapValues { (_, kontribusi) ->
            totalBagian * kontribusi / totalKontribusi
        }

        // Hitung sisa yang belum terbagi
        val totalDasar = bagianDasar.values.sum()
        var sisa = totalBagian - totalDasar

        // Hitung remainder tiap nasabah
        val remainder = kontribusiMap.mapValues { (nasabahId, kontribusi) ->
            val exact = totalBagian.toDouble() * kontribusi / totalKontribusi
            exact - bagianDasar[nasabahId]!!
        }

        // Bagi sisa ke nasabah dengan remainder terbesar
        val sorted = remainder.entries.sortedByDescending { it.value }
        val hasil = bagianDasar.toMutableMap()
        for (entry in sorted) {
            if (sisa <= 0) break
            hasil[entry.key] = hasil[entry.key]!! + 1
            sisa--
        }

        return hasil
    }

    suspend fun getTotalPenjualanTahunan(tahun: String): Long {
        return penjualanDao.getTotalPenjualanTahunan(tahun) ?: 0L
    }

    suspend fun getTahunPenjualan(): List<Int> {
        return penjualanDao.getTahunPenjualan().mapNotNull { it.toIntOrNull() }
    }

    suspend fun jumlahNasabahAktif(): Int {
        return nasabahDao.getAllOnce().size
    }
}