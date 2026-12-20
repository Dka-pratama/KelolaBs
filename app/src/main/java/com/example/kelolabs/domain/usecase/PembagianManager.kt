package com.example.kelolabs.domain.usecase

import com.example.kelolabs.data.entity.PembagianDenganNasabah
import com.example.kelolabs.data.entity.PeriodeTahunanEntity
import com.example.kelolabs.data.repository.PembagianRepository
import com.example.kelolabs.data.repository.PengaturanRepository
import kotlinx.coroutines.flow.Flow

class PembagianManager(
    private val pembagianRepo: PembagianRepository,
    private val pengaturanRepo: PengaturanRepository
) {

    fun getAllPeriode(): Flow<List<PeriodeTahunanEntity>> {
        return pembagianRepo.getAllPeriode()
    }

    suspend fun getPeriodeByTahun(tahun: Int): PeriodeTahunanEntity? {
        return pembagianRepo.getPeriodeByTahun(tahun)
    }

    fun getPembagianByPeriode(periodeId: Long): Flow<List<PembagianDenganNasabah>> {
        return pembagianRepo.getPembagianByPeriode(periodeId)
    }

    fun getPembagianByNasabah(nasabahId: Long): Flow<List<PembagianDenganNasabah>> {
        return pembagianRepo.getPembagianByNasabah(nasabahId)
    }

    // Hitung dan preview pembagian — belum disimpan
    suspend fun previewPembagian(tahun: Int): PreviewPembagian {
        val tahunStr = tahun.toString()
        val totalGross = pembagianRepo.getTotalPenjualanTahunan(tahunStr)
        val persenPengelola = pengaturanRepo.get().persentasePengelola

        val bagianPengelola = totalGross * persenPengelola / 100
        val bagianNasabah = totalGross - bagianPengelola

        return PreviewPembagian(
            tahun = tahun,
            totalGross = totalGross,
            bagianPengelola = bagianPengelola,
            bagianNasabah = bagianNasabah,
            persenPengelola = persenPengelola
        )
    }

    // Hitung dan simpan pembagian ke database
    suspend fun hitungDanSimpan(tahun: Int) {
        // Pastikan periode belum CLOSED
        val existing = pembagianRepo.getPeriodeByTahun(tahun)
        if (existing?.status == "CLOSED")
            throw Exception("Periode $tahun sudah ditutup, tidak bisa dihitung ulang")

        val persen = pengaturanRepo.get().persentasePengelola
        pembagianRepo.hitungDanSimpanPembagian(tahun, persen)
    }

    // Tutup periode — setelah ini tidak bisa dihitung ulang
    suspend fun tutupPeriode(periodeId: Long) {
        pembagianRepo.tutupPeriode(periodeId)
    }

    // Catat pembayaran ke satu nasabah
    suspend fun catatPembayaran(pembagianId: Long, jumlahDiambil: Long) {
        pembagianRepo.catatPembayaran(pembagianId, jumlahDiambil)
    }

    suspend fun batalkanPembayaran(pembagianId: Long) {
        pembagianRepo.batalkanPembayaran(pembagianId)
    }

    suspend fun getSisaBawaSebelumTahun(nasabahId: Long, tahun: Int): Long =
        pembagianRepo.getSisaBawaSebelumTahun(nasabahId, tahun)

    suspend fun jumlahNasabahAktif(): Int = pembagianRepo.jumlahNasabahAktif()

    suspend fun getTahunPenjualan(): List<Int> = pembagianRepo.getTahunPenjualan()
}

data class PreviewPembagian(
    val tahun: Int,
    val totalGross: Long,
    val bagianPengelola: Long,
    val bagianNasabah: Long,
    val persenPengelola: Int
)