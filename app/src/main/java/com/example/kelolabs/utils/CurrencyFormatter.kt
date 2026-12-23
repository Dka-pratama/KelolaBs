package com.example.kelolabs.utils

import java.text.NumberFormat
import java.util.Locale

object CurrencyFormatter {
    private val format = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

    fun format(amount: Long): String {
        return format.format(amount).replace(",00", "")
    }
}
