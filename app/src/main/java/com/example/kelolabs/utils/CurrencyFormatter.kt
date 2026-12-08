package com.example.kelolabs.utils

import java.text.NumberFormat
import java.util.Locale

object CurrencyFormatter {
    private val locale = Locale("id", "ID")
    private val format = NumberFormat.getCurrencyInstance(locale)

    fun format (amount: Long): String {
        return format.format(amount)
            .replace(",00", "")
    }

    fun formatTanpaSimbol(amount: Long): String {
        return NumberFormat.getCurrencyInstance(locale).format(amount)
    }
}