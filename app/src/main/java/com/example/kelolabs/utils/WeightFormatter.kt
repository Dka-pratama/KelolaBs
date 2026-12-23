package com.example.kelolabs.utils

object WeightFormatter {

    fun format(gram: Long): String {
        val kg = gram / 1000.0
        return "%.1f kg".format(kg).replace(".", ",")
    }

    fun formatAngka(gram: Long): String {
        val kg = gram / 1000.0
        return "%.1f".format(kg).replace(".", ",")
    }

    fun kgToGram(kg: Double): Long {
        return (kg * 1000).toLong()
    }

    fun parseKg(input: String): Double? {
        return input.replace(",", ".").toDoubleOrNull()
    }
}
