package com.karflex.app.core.util

/** Display formats from docs/DESIGN.md. Pure Kotlin so output is identical on every Android version. */
object Formatters {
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
