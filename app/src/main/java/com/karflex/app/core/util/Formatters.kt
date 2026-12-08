package com.karflex.app.core.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Display formats from docs/DESIGN.md. Pure Kotlin so output is identical on every Android version. */
object Formatters {
    // UI copy is English (docs/DESIGN.md), so month names are too, whatever the device language.
    private val dateFormat = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)

    /** 2026-12-07 → "7 Dec 2026". */
    fun date(value: LocalDate): String = dateFormat.format(value)

    /** 350000 → "Rp 350.000" (dot as thousands separator, no decimals). */
    fun rupiah(amount: Long): String {
        val digits = if (amount == Long.MIN_VALUE) "9223372036854775808" else kotlin.math.abs(amount).toString()
        val grouped =
            digits
                .reversed()
                .chunked(3)
                .joinToString(".")
                .reversed()
        return if (amount < 0) "-Rp $grouped" else "Rp $grouped"
    }
}
