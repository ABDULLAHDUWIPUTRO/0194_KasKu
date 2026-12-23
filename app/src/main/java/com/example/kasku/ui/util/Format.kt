package com.example.kasku.ui.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val localeId = Locale.forLanguageTag("id-ID")

fun formatRupiah(nominal: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(localeId)
    formatter.maximumFractionDigits = 0
    return formatter.format(nominal)
}

fun todayIsoDate(): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return sdf.format(Date())
}

fun formatTanggalIndo(isoDate: String): String {
    return try {
        val input = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        val output = SimpleDateFormat("dd MMM yyyy", localeId)
        val parsed = input.parse(isoDate)
        if (parsed != null) output.format(parsed) else isoDate
    } catch (e: Exception) {
        isoDate
    }
}