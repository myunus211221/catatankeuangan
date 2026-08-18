package com.example.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object CurrencyFormatter {
    private val localeId = Locale("id", "ID")
    private val numberFormat = NumberFormat.getNumberInstance(localeId).apply {
        maximumFractionDigits = 0
    }

    fun formatRupiah(amount: Double, includePrefix: Boolean = true): String {
        val formatted = numberFormat.format(amount)
        return if (includePrefix) "Rp $formatted" else formatted
    }

    fun formatShortRupiah(amount: Double): String {
        return when {
            amount >= 1_000_000_000 -> String.format(localeId, "%.1f M", amount / 1_000_000_000)
            amount >= 1_000_000 -> String.format(localeId, "%.1f Jt", amount / 1_000_000)
            amount >= 1_000 -> String.format(localeId, "%.0f Rb", amount / 1_000)
            else -> amount.toInt().toString()
        }
    }

    fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("d MMMM yyyy", localeId)
        return sdf.format(Date(timestamp))
    }

    fun formatShortDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("d MMM yyyy", localeId)
        return sdf.format(Date(timestamp))
    }

    fun formatDayMonth(timestamp: Long): String {
        val sdf = SimpleDateFormat("d MMM", localeId)
        return sdf.format(Date(timestamp))
    }

    fun formatMonthYear(calendar: Calendar): String {
        val sdf = SimpleDateFormat("MMMM yyyy", localeId)
        return sdf.format(calendar.time)
    }

    fun formatShortMonth(calendar: Calendar): String {
        val sdf = SimpleDateFormat("MMM", localeId)
        return sdf.format(calendar.time)
    }

    fun formatTime(timestamp: Long): String {
        val sdf = SimpleDateFormat("HH:mm", localeId)
        return sdf.format(Date(timestamp))
    }
}
