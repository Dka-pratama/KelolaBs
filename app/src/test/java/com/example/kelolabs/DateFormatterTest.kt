package com.example.kelolabs

import com.example.kelolabs.utils.DateFormatter
import org.junit.Assert.assertEquals
import org.junit.Test

class DateFormatterTest {

    // DatePicker memakai millis UTC; bolak-balik harus kembali ke awal hari lokal yang sama.
    @Test
    fun awalHariUtc_bolakBalikTetapTanggalSama() {
        val contoh = listOf(1_733_500_000_000L, 1_765_000_000_000L, 1_700_000_000_000L)
        contoh.forEach { millis ->
            val lokal = DateFormatter.awalHari(millis)
            val kembali = DateFormatter.dariHariUtc(DateFormatter.awalHariUtc(lokal))
            assertEquals(lokal, kembali)
        }
    }
}
