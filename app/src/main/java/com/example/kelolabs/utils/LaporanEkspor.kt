package com.example.kelolabs.utils

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

data class BagianLaporan(
    val judul: String?,
    val header: List<String>,
    val baris: List<List<String>>,
    val bobotKolom: List<Float> = emptyList()
)

data class LaporanEkspor(
    val judul: String,
    val subjudul: String,
    val namaFile: String,
    val ringkasan: List<Pair<String, String>> = emptyList(),
    val bagian: List<BagianLaporan> = emptyList()
)

object EksporLaporan {

    fun kirim(context: Context, laporan: LaporanEkspor, excel: Boolean) {
        val ekstensi = if (excel) "xlsx" else "pdf"
        val file = File(context.cacheDir, "${laporan.namaFile}.$ekstensi")
        FileOutputStream(file).use { out ->
            if (excel) XlsxWriter.tulis(laporan, out) else tulisPdf(laporan, out)
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = if (excel) {
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            } else {
                "application/pdf"
            }
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, laporan.judul)
            clipData = ClipData.newRawUri(laporan.judul, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Export ${laporan.judul}"))
    }

    private fun tulisPdf(laporan: LaporanEkspor, out: OutputStream) {
        val doc = PdfDocument()
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val pageWidth = 595
        val pageHeight = 842
        val margin = 40f
        val lebarIsi = pageWidth - margin * 2
        val batasBawah = pageHeight - margin - 14f

        var halaman = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, halaman).create())
        var canvas = page.canvas
        var y = margin + 18f

        fun halamanBaru() {
            doc.finishPage(page)
            halaman++
            page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, halaman).create())
            canvas = page.canvas
            y = margin + 18f
        }

        fun potong(teks: String, maxLebar: Float): String {
            if (paint.measureText(teks) <= maxLebar) return teks
            var hasil = teks
            while (hasil.isNotEmpty() && paint.measureText("$hasil...") > maxLebar) {
                hasil = hasil.dropLast(1)
            }
            return "$hasil..."
        }

        fun gambarBaris(sel: List<String>, bobot: List<Float>, tebal: Boolean, warna: Int) {
            if (sel.isEmpty()) return
            val lebar = List(sel.size) { i -> bobot.getOrNull(i) ?: bobot.lastOrNull() ?: 1f }
            val total = lebar.sum().takeIf { it > 0f } ?: 1f
            paint.reset()
            paint.isAntiAlias = true
            paint.textSize = if (tebal) 10f else 9.5f
            paint.color = warna
            paint.typeface = Typeface.create(
                Typeface.DEFAULT,
                if (tebal) Typeface.BOLD else Typeface.NORMAL
            )
            var xAwal = margin
            sel.forEachIndexed { i, teks ->
                val w = lebarIsi * lebar[i] / total
                val kiri = i == 0
                paint.textAlign = if (kiri) Paint.Align.LEFT else Paint.Align.RIGHT
                val x = if (kiri) xAwal else xAwal + w
                canvas.drawText(potong(teks, w - 6f), x, y, paint)
                xAwal += w
            }
        }

        fun gambarHeader(bagian: BagianLaporan) {
            gambarBaris(bagian.header, bagian.bobotKolom, tebal = true, warna = Color.BLACK)
            y += 6f
            paint.reset()
            paint.isAntiAlias = true
            paint.strokeWidth = 0.8f
            paint.color = Color.LTGRAY
            canvas.drawLine(margin, y, margin + lebarIsi, y, paint)
            y += 16f
        }

        paint.reset()
        paint.isAntiAlias = true
        paint.color = Color.BLACK
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 18f
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText(laporan.judul, margin, y, paint)
        y += 20f
        paint.typeface = Typeface.DEFAULT
        paint.textSize = 10f
        paint.color = Color.DKGRAY
        canvas.drawText(laporan.subjudul, margin, y, paint)
        y += 26f

        if (laporan.ringkasan.isNotEmpty()) {
            laporan.ringkasan.forEach { (label, nilai) ->
                if (y > batasBawah) halamanBaru()
                paint.reset()
                paint.isAntiAlias = true
                paint.textSize = 10f
                paint.color = Color.DKGRAY
                paint.typeface = Typeface.DEFAULT
                paint.textAlign = Paint.Align.LEFT
                canvas.drawText(label, margin, y, paint)
                paint.textSize = 11f
                paint.color = Color.BLACK
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                paint.textAlign = Paint.Align.RIGHT
                canvas.drawText(nilai, margin + lebarIsi, y, paint)
                y += 19f
            }
            y += 10f
        }

        laporan.bagian.forEach { bagian ->
            if (y + 46f > batasBawah) halamanBaru()
            bagian.judul?.let { judul ->
                paint.reset()
                paint.isAntiAlias = true
                paint.textSize = 12f
                paint.color = Color.BLACK
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                paint.textAlign = Paint.Align.LEFT
                canvas.drawText(judul, margin, y, paint)
                y += 18f
            }
            gambarHeader(bagian)
            bagian.baris.forEach { row ->
                if (y > batasBawah) {
                    halamanBaru()
                    gambarHeader(bagian)
                }
                gambarBaris(row, bagian.bobotKolom, tebal = false, warna = Color.BLACK)
                y += 17f
            }
            y += 12f
        }

        doc.finishPage(page)
        doc.writeTo(out)
        doc.close()
    }
}
