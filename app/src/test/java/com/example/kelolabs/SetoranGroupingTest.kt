package com.example.kelolabs

import com.example.kelolabs.data.entity.DetailSetoranDenganInfo
import com.example.kelolabs.data.entity.DetailSetoranEntity
import com.example.kelolabs.data.entity.KategoriSampahEntity
import com.example.kelolabs.data.entity.NasabahEntity
import com.example.kelolabs.presentation.screens.setoran.StatusSetoran
import com.example.kelolabs.presentation.screens.setoran.kelompokkanPerTanggal
import com.example.kelolabs.utils.DateFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SetoranGroupingTest {

    private fun row(
        sesiId: Long,
        nasabahId: Long,
        beratGram: Long,
        status: String,
        createdAt: Long
    ) = DetailSetoranDenganInfo(
        detail = DetailSetoranEntity(
            id = 0,
            sesiId = sesiId,
            nasabahId = nasabahId,
            kategoriId = 1,
            beratGram = beratGram,
            sisaBeratGram = if (status == "SOLD") 0L else beratGram,
            status = status,
            createdAt = createdAt
        ),
        nasabah = NasabahEntity(id = nasabahId, nama = "Nasabah $nasabahId", rt = 1, rw = 2),
        kategori = KategoriSampahEntity(id = 1, namaKategori = "Plastik")
    )

    @Test
    fun sisaTanggalLama_dipinDiAtas_dan_hariIniDiBawah() {
        val sekarang = System.currentTimeMillis()
        val kemarin = DateFormatter.awalHari(sekarang) - 24L * 60 * 60 * 1000

        val rows = listOf(
            row(sesiId = 1, nasabahId = 1, beratGram = 1000, status = "AVAILABLE", createdAt = sekarang),
            row(sesiId = 2, nasabahId = 2, beratGram = 2000, status = "AVAILABLE", createdAt = kemarin)
        )

        val grup = kelompokkanPerTanggal(rows, sisaDiAtas = true)

        assertEquals(2, grup.size)
        assertTrue(grup[0].sisa)
        assertEquals(DateFormatter.awalHari(kemarin), grup[0].hari)
        assertFalse(grup[1].sisa)
        assertEquals(DateFormatter.awalHari(sekarang), grup[1].hari)
    }

    @Test
    fun riwayat_urutTanggalTerbaruDulu() {
        val sekarang = System.currentTimeMillis()
        val kemarin = DateFormatter.awalHari(sekarang) - 24L * 60 * 60 * 1000

        val rows = listOf(
            row(sesiId = 1, nasabahId = 1, beratGram = 1000, status = "SOLD", createdAt = kemarin),
            row(sesiId = 2, nasabahId = 2, beratGram = 2000, status = "AVAILABLE", createdAt = sekarang)
        )

        val grup = kelompokkanPerTanggal(rows, sisaDiAtas = false)

        assertEquals(DateFormatter.awalHari(sekarang), grup[0].hari)
        assertEquals(DateFormatter.awalHari(kemarin), grup[1].hari)
    }

    @Test
    fun statusKartu_dihitungDariBarisKategori() {
        val sekarang = System.currentTimeMillis()
        val rows = listOf(
            row(sesiId = 1, nasabahId = 1, beratGram = 1000, status = "SOLD", createdAt = sekarang),
            row(sesiId = 1, nasabahId = 1, beratGram = 500, status = "AVAILABLE", createdAt = sekarang),
            row(sesiId = 2, nasabahId = 2, beratGram = 700, status = "AVAILABLE", createdAt = sekarang)
        )

        val kartu = kelompokkanPerTanggal(rows, sisaDiAtas = true).single().kartu
        val sebagian = kartu.first { it.namaNasabah == "Nasabah 1" }
        val belum = kartu.first { it.namaNasabah == "Nasabah 2" }

        assertEquals(StatusSetoran.SEBAGIAN, sebagian.status)
        assertEquals(1500L, sebagian.totalGram)
        assertEquals(500L, sebagian.sisaGram)
        assertEquals(listOf(0L, 500L), sebagian.rincian.map { it.second })
        assertEquals(StatusSetoran.BELUM, belum.status)
        assertEquals(700L, belum.sisaGram)
    }
}
