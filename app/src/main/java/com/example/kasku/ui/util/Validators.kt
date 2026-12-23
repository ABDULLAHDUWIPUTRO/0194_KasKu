package com.example.kasku.ui.util

import android.util.Patterns

object Validators {
    fun isValidEmail(email: String): Boolean {
        val clean = email.trim()
        return clean.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(clean).matches()
    }

    fun isValidPassword(password: String): Boolean = password.length >= 6

    fun parsePositiveDouble(input: String): Double? {
        val normalized = input.trim().replace(",", ".")
        val value = normalized.toDoubleOrNull() ?: return null
        return if (value.isFinite() && value > 0.0) value else null
    }

    fun parseNonNegativeDouble(input: String): Double? {
        if (input.trim().isEmpty()) return 0.0
        val normalized = input.trim().replace(",", ".")
        val value = normalized.toDoubleOrNull() ?: return null
        return if (value.isFinite() && value >= 0.0) value else null
    }

    fun isValidBulan(input: String): Int? {
        val v = input.trim().toIntOrNull() ?: return null
        return if (v in 1..12) v else null
    }

    fun isValidTahun(input: String): Int? {
        val v = input.trim().toIntOrNull() ?: return null
        return if (v in 2000..2100) v else null
    }

    fun isValidIsoDate(input: String): Boolean {
        return Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(input.trim())
    }
}