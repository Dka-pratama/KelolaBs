package com.example.kelolabs.utils

import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

// Penulis .xlsx minimal tanpa dependensi: satu sheet, sel berupa teks.
object XlsxWriter {

    fun tulis(laporan: LaporanEkspor, out: OutputStream) {
        val sheet = StringBuilder()
        sheet.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        sheet.append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">""")
        sheet.append("""<cols><col min="1" max="12" width="28" customWidth="1"/></cols><sheetData>""")

        var nomor = 0
        fun baris(sel: List<String>, gaya: Int = 0) {
            nomor++
            sheet.append("""<row r="$nomor">""")
            sel.forEachIndexed { i, teks ->
                val ref = "${kolom(i)}$nomor"
                val s = if (gaya > 0) """ s="$gaya"""" else ""
                sheet.append("""<c r="$ref"$s t="inlineStr"><is><t xml:space="preserve">${esc(teks)}</t></is></c>""")
            }
            sheet.append("</row>")
        }

        baris(listOf(laporan.judul), gaya = 2)
        baris(listOf(laporan.subjudul))
        if (laporan.ringkasan.isNotEmpty()) {
            baris(emptyList())
            laporan.ringkasan.forEach { (label, nilai) -> baris(listOf(label, nilai), gaya = 1) }
        }
        laporan.bagian.forEach { bagian ->
            baris(emptyList())
            bagian.judul?.let { baris(listOf(it), gaya = 1) }
            baris(bagian.header, gaya = 1)
            bagian.baris.forEach { baris(it) }
        }
        sheet.append("</sheetData></worksheet>")

        ZipOutputStream(out).use { zip ->
            fun entri(nama: String, isi: String) {
                zip.putNextEntry(ZipEntry(nama))
                zip.write(isi.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
            entri("[Content_Types].xml", CONTENT_TYPES)
            entri("_rels/.rels", RELS)
            entri("xl/workbook.xml", WORKBOOK)
            entri("xl/_rels/workbook.xml.rels", WORKBOOK_RELS)
            entri("xl/styles.xml", STYLES)
            entri("xl/worksheets/sheet1.xml", sheet.toString())
        }
    }

    private fun kolom(index: Int): String {
        var n = index
        val sb = StringBuilder()
        while (true) {
            sb.insert(0, ('A' + (n % 26)))
            n = n / 26 - 1
            if (n < 0) break
        }
        return sb.toString()
    }

    private fun esc(teks: String): String = buildString {
        for (c in teks) {
            when (c) {
                '&' -> append("&amp;")
                '<' -> append("&lt;")
                '>' -> append("&gt;")
                '"' -> append("&quot;")
                '\'' -> append("&apos;")
                else -> if (c >= ' ' || c == '\n' || c == '\t' || c == '\r') append(c)
            }
        }
    }

    private const val CONTENT_TYPES =
        """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""" +
            """<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">""" +
            """<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>""" +
            """<Default Extension="xml" ContentType="application/xml"/>""" +
            """<Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>""" +
            """<Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>""" +
            """<Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>""" +
            """</Types>"""

    private const val RELS =
        """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""" +
            """<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">""" +
            """<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>""" +
            """</Relationships>"""

    private const val WORKBOOK =
        """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""" +
            """<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" """ +
            """xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">""" +
            """<sheets><sheet name="Laporan" sheetId="1" r:id="rId1"/></sheets></workbook>"""

    private const val WORKBOOK_RELS =
        """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""" +
            """<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">""" +
            """<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>""" +
            """<Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>""" +
            """</Relationships>"""

    private const val STYLES =
        """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""" +
            """<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">""" +
            """<fonts count="3">""" +
            """<font><sz val="11"/><name val="Calibri"/></font>""" +
            """<font><b/><sz val="11"/><name val="Calibri"/></font>""" +
            """<font><b/><sz val="14"/><name val="Calibri"/></font>""" +
            """</fonts>""" +
            """<fills count="2"><fill><patternFill patternType="none"/></fill>""" +
            """<fill><patternFill patternType="gray125"/></fill></fills>""" +
            """<borders count="1"><border><left/><right/><top/><bottom/><diagonal/></border></borders>""" +
            """<cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>""" +
            """<cellXfs count="3">""" +
            """<xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>""" +
            """<xf numFmtId="0" fontId="1" fillId="0" borderId="0" xfId="0" applyFont="1"/>""" +
            """<xf numFmtId="0" fontId="2" fillId="0" borderId="0" xfId="0" applyFont="1"/>""" +
            """</cellXfs>""" +
            """<cellStyles count="1"><cellStyle name="Normal" xfId="0" builtinId="0"/></cellStyles>""" +
            """</styleSheet>"""
}
