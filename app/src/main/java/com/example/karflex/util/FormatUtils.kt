package com.example.karflex.util

import java.text.NumberFormat
import java.util.Locale

object FormatUtils {
    private val idFormat: NumberFormat =
        NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))

    /** 90000 -> "IDR 90.000" */
    fun formatIdr(amount: Int): String = "IDR ${idFormat.format(amount)}"
}