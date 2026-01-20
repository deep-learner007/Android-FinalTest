package com.example.invictus_shubham.util

import java.util.Locale

object PriceUtils {
    @JvmStatic
    fun parsePriceCents(raw: String?): Long {
        if (raw.isNullOrBlank()) return 0
        val cleaned = raw.replace("¥", "").trim()
        val value = cleaned.toDoubleOrNull() ?: return 0
        return (value * 100).toLong()
    }

    @JvmStatic
    fun formatAmount(cents: Long): String {
        return "¥" + String.format(Locale.getDefault(), "%.2f", cents / 100.0)
    }
}
