package com.example.kelolabs.utils

import java.util.Locale

object WeightFormatter {

    // 341 gram → "0.341 kg"
    fun format(gram: Long): String {
        val kg = gram / 1000.0
        return "%.3f kg".format(kg)
    }

    // Hanya angkanya saja tanpa satuan
    // 341 → "0.341"
    fun formatAngka(gram: Long): String {
        val kg = gram / 1000.0
        return "%.3f".format(kg)
    }

    fun formatRingkas(gram: Long): String = format(gram)

    // Input dari user dalam kg → konversi ke gram untuk disimpan
    fun kgToGram(kg: Double): Long {
        return (kg * 1000).toLong()
    }

    // Validasi input berat dari user
    fun parseKg(input: String): Double? {
        return input.replace(",", ".").toDoubleOrNull()
    }
}