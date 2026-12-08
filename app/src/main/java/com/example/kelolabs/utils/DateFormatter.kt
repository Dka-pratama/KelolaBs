package com.example.kelolabs.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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

    // 1733500000000 → "7 Des 2026, 14.30"
    fun formatTanggalWaktu(timestamp: Long): String {
        val sdf = SimpleDateFormat("d MMM yyyy, HH.mm", locale)
        return sdf.format(Date(timestamp))
    }

    // Ambil tahun dari timestamp → 2026
    fun getTahun(timestamp: Long): Int {
        val sdf = SimpleDateFormat("yyyy", locale)
        return sdf.format(Date(timestamp)).toInt()
    }
}