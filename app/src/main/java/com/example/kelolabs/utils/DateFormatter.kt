package com.example.kelolabs.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DateFormatter {

    private val locale = Locale("id", "ID")

    // 1733500000000 → "7 Des 2026"
    fun formatTanggal(timestamp: Long): String {
        val sdf = SimpleDateFormat("d MMM yyyy", locale)
        return sdf.format(Date(timestamp))
    }

    // 1733500000000 → "7 Desember 2026"
    fun formatTanggalPanjang(timestamp: Long): String {
        val sdf = SimpleDateFormat("d MMMM yyyy", locale)
        return sdf.format(Date(timestamp))
    }

    // 1733500000000 → "Desember 2026"
    fun formatBulanTahun(timestamp: Long): String {
        val sdf = SimpleDateFormat("MMMM yyyy", locale)
        return sdf.format(Date(timestamp))
    }

    // 1733500000000 → "Des 2026"
    fun formatBulanTahunSingkat(timestamp: Long): String {
        val sdf = SimpleDateFormat("MMM yyyy", locale)
        return sdf.format(Date(timestamp))
    }

    // 1733500000000 → "7 Des 2026, 14.30"
    fun formatTanggalWaktu(timestamp: Long): String {
        val sdf = SimpleDateFormat("d MMM yyyy, HH.mm", locale)
        return sdf.format(Date(timestamp))
    }

    // 1733500000000 → awal hari (00.00) di zona waktu perangkat
    fun awalHari(timestamp: Long): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = timestamp
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    // Awal hari yang sama dalam UTC — dipakai DatePicker Material3.
    fun awalHariUtc(timestamp: Long): Long {
        val lokal = Calendar.getInstance()
        lokal.timeInMillis = timestamp
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        utc.clear()
        utc.set(
            lokal.get(Calendar.YEAR),
            lokal.get(Calendar.MONTH),
            lokal.get(Calendar.DAY_OF_MONTH)
        )
        return utc.timeInMillis
    }

    // Kebalikan awalHariUtc: tanggal UTC dari DatePicker → awal hari lokal.
    fun dariHariUtc(millis: Long): Long {
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        utc.timeInMillis = millis
        val lokal = Calendar.getInstance()
        lokal.clear()
        lokal.set(
            utc.get(Calendar.YEAR),
            utc.get(Calendar.MONTH),
            utc.get(Calendar.DAY_OF_MONTH)
        )
        return lokal.timeInMillis
    }

    // 1733500000000 → awal bulan berjalan (tanggal 1, 00.00) lokal
    fun awalBulan(timestamp: Long): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = timestamp
        cal.set(Calendar.DAY_OF_MONTH, 1)
        return awalHari(cal.timeInMillis)
    }

    // "Desember 2026" kalau sebulan, selain itu "1 Nov 2026 – 8 Des 2026"
    fun labelPeriode(dari: Long, sampai: Long): String {
        return if (formatBulanTahunSingkat(dari) == formatBulanTahunSingkat(sampai)) {
            formatBulanTahun(dari)
        } else {
            "${formatTanggal(dari)} – ${formatTanggal(sampai)}"
        }
    }

    // Ambil tahun dari timestamp → 2026
    fun getTahun(timestamp: Long): Int {
        val sdf = SimpleDateFormat("yyyy", locale)
        return sdf.format(Date(timestamp)).toInt()
    }
}