package com.example.kelolabs

import com.example.kelolabs.utils.BagianLaporan
import com.example.kelolabs.utils.LaporanEkspor
import com.example.kelolabs.utils.XlsxWriter
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipInputStream

class LaporanXlsxTest {

    @Test
    fun tulisMenghasilkanArsipXlsxDenganEscapeXml() {
        val laporan = LaporanEkspor(
            judul = "Laporan <Setoran>",
            subjudul = "Periode Desember 2026",
            namaFile = "laporan-setoran",
            ringkasan = listOf("Total Berat Masuk" to "1,5 kg"),
            bagian = listOf(
                BagianLaporan(
                    judul = "Rekap & Kategori",
                    header = listOf("Kategori", "Berat"),
                    baris = listOf(listOf("Botol & Gelas", "1,5 kg"))
                )
            )
        )
        val out = ByteArrayOutputStream()
        XlsxWriter.tulis(laporan, out)

        val isi = mutableMapOf<String, String>()
        ZipInputStream(ByteArrayInputStream(out.toByteArray())).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                isi[entry.name] = zip.readBytes().toString(Charsets.UTF_8)
            }
        }

        assertTrue(isi.containsKey("[Content_Types].xml"))
        assertTrue(isi.containsKey("_rels/.rels"))
        assertTrue(isi.containsKey("xl/workbook.xml"))
        assertTrue(isi.containsKey("xl/_rels/workbook.xml.rels"))
        assertTrue(isi.containsKey("xl/styles.xml"))
        val sheet = isi.getValue("xl/worksheets/sheet1.xml")
        assertTrue(sheet.contains("Laporan &lt;Setoran&gt;"))
        assertTrue(sheet.contains("Rekap &amp; Kategori"))
        assertTrue(sheet.contains("Botol &amp; Gelas"))
        assertTrue(sheet.contains("1,5 kg"))
    }
}
