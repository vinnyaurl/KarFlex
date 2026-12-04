package com.example.karflex.util

import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private const val PATTERN = "yyyy-MM-dd"

    private fun formatter() = SimpleDateFormat(PATTERN, Locale.US)

    fun today(): String = formatter().format(Date())

    fun isExpired(startDate: String, durationDays: Int): Boolean {
        val sdf = formatter()
        return try {
            val start = sdf.parse(startDate) ?: return false
            val end = Calendar.getInstance().apply {
                time = start
                add(Calendar.DAY_OF_YEAR, durationDays)
            }.time
            val todayStart = sdf.parse(sdf.format(Date())) ?: return false
            todayStart.after(end)
        } catch (e: ParseException) {
            false
        }
    }
}