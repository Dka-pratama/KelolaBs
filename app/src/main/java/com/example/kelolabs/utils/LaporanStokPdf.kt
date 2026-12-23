package com.example.kelolabs.utils

import android.content.ActivityNotFoundException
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

object LaporanStokPdf {

    fun buatFile(context: Context, kategori: List<Pair<String, Long>>): File {
        val doc = PdfDocument()
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val pageWidth = 595
        val pageHeight = 842
        val margin = 40f
        val lebarHalaman = pageWidth - margin * 2
        val barisPerHalaman = 28
        val tanggal = DateFormatter.formatTanggalPanjang(System.currentTimeMillis())

        val baris = kategori.ifEmpty { listOf("Belum ada stok sampah" to 0L) }
        var halaman = 1
        var index = 0
        while (index < baris.size) {
            val page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, halaman).create())
            val canvas = page.canvas
            var y = margin + 24f

            if (halaman == 1) {
                paint.reset()
                paint.isAntiAlias = true
                paint.color = Color.BLACK
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                paint.textSize = 18f
                canvas.drawText("Laporan Stok Sampah", margin, y, paint)
                y += 20f
                paint.typeface = Typeface.DEFAULT
                paint.textSize = 10f
                paint.color = Color.DKGRAY
                canvas.drawText("Per $tanggal", margin, y, paint)
                y += 28f
            }

            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 11f
            paint.color = Color.BLACK
            paint.textAlign = Paint.Align.LEFT
            canvas.drawText("Kategori Sampah", margin, y, paint)
            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText("Berat", margin + lebarHalaman, y, paint)
            y += 8f
            paint.strokeWidth = 1f
            canvas.drawLine(margin, y, margin + lebarHalaman, y, paint)
            y += 18f

            paint.typeface = Typeface.DEFAULT
            paint.textAlign = Paint.Align.LEFT
            val akhir = minOf(index + barisPerHalaman, baris.size)
            while (index < akhir) {
                val (nama, gram) = baris[index]
                canvas.drawText(nama, margin, y, paint)
                paint.textAlign = Paint.Align.RIGHT
                canvas.drawText(WeightFormatter.format(gram), margin + lebarHalaman, y, paint)
                paint.textAlign = Paint.Align.LEFT
                y += 20f
                index++
            }

            if (index >= baris.size) {
                y += 4f
                paint.strokeWidth = 1f
                canvas.drawLine(margin, y, margin + lebarHalaman, y, paint)
                y += 20f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                val total = kategori.sumOf { it.second }
                canvas.drawText("Total", margin, y, paint)
                paint.textAlign = Paint.Align.RIGHT
                canvas.drawText(WeightFormatter.format(total), margin + lebarHalaman, y, paint)
            }
            doc.finishPage(page)
            halaman++
        }

        val file = File(context.cacheDir, "laporan-stok-sampah.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        return file
    }

    fun kirimKeWhatsApp(context: Context, kategori: List<Pair<String, Long>>) {
        val file = buatFile(context, kategori)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Laporan Stok Sampah")
            clipData = ClipData.newRawUri("Laporan Stok Sampah", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            context.startActivity(Intent(intent).setPackage("com.whatsapp"))
        } catch (e: ActivityNotFoundException) {
            context.startActivity(Intent.createChooser(intent, "Kirim PDF ke WhatsApp"))
        }
    }
}
