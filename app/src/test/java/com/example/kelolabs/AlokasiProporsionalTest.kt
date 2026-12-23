package com.example.kelolabs

import com.example.kelolabs.domain.usecase.AlokasiProporsional
import com.example.kelolabs.domain.usecase.KontribusiStok
import org.junit.Assert.assertEquals
import org.junit.Test

class AlokasiProporsionalTest {

    @Test
    fun alokasiProporsionalMenjumlahkanBeratDanUangSecaraPersis() {
        val hasil = AlokasiProporsional.hitung(
            kontribusi = listOf(
                KontribusiStok(1, 10, 3000),
                KontribusiStok(2, 11, 3000),
                KontribusiStok(3, 12, 4000)
            ),
            beratDijualGram = 5000,
            hargaPerKg = 4000
        )

        assertEquals(5000L, hasil.sumOf { it.beratGram })
        assertEquals(5000L * 4000L / 1000L, hasil.sumOf { it.nilaiRupiah })
        assertEquals(1500L, hasil.first { it.nasabahId == 10L }.beratGram)
        assertEquals(2000L, hasil.first { it.nasabahId == 12L }.beratGram)
    }

    @Test
    fun beberapaSetoranDariNasabahSamaDigabungTanpaDoubleCounting() {
        val hasil = AlokasiProporsional.hitung(
            kontribusi = listOf(
                KontribusiStok(1, 10, 1000),
                KontribusiStok(2, 10, 1000),
                KontribusiStok(3, 11, 2000)
            ),
            beratDijualGram = 2000,
            hargaPerKg = 3333
        )

        assertEquals(2000L, hasil.sumOf { it.beratGram })
        assertEquals(2000L * 3333L / 1000L, hasil.sumOf { it.nilaiRupiah })
        assertEquals(1000L, hasil.filter { it.nasabahId == 10L }.sumOf { it.beratGram })
        assertEquals(1000L, hasil.filter { it.nasabahId == 11L }.sumOf { it.beratGram })
    }

    @Test
    fun pembulatanTieBreakDeterministikBerdasarkanIdDetail() {
        val hasil = AlokasiProporsional.hitung(
            kontribusi = listOf(
                KontribusiStok(9, 10, 1),
                KontribusiStok(2, 10, 1),
                KontribusiStok(5, 11, 2)
            ),
            beratDijualGram = 2,
            hargaPerKg = 1000
        )

        assertEquals(2L, hasil.sumOf { it.beratGram })
        assertEquals(1L, hasil.first { it.detailSetoranId == 2L }.beratGram)
        assertEquals(0L, hasil.first { it.detailSetoranId == 9L }.beratGram)
        assertEquals(1L, hasil.first { it.detailSetoranId == 5L }.beratGram)
    }

    @Test(expected = IllegalArgumentException::class)
    fun beratMelebihiStokDitolak() {
        AlokasiProporsional.hitung(
            kontribusi = listOf(KontribusiStok(1, 10, 500)),
            beratDijualGram = 501,
            hargaPerKg = 1000
        )
    }
}
