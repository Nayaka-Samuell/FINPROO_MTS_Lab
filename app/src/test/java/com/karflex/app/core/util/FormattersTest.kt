package com.karflex.app.core.util

import org.junit.Assert.assertEquals
import org.junit.Test

class FormattersTest {
    @Test
    fun `rupiah uses dots between thousands`() {
        assertEquals("Rp 0", Formatters.rupiah(0))
        assertEquals("Rp 900", Formatters.rupiah(900))
        assertEquals("Rp 90.000", Formatters.rupiah(90_000))
        assertEquals("Rp 350.000", Formatters.rupiah(350_000))
        assertEquals("Rp 1.000.000", Formatters.rupiah(1_000_000))
    }

    @Test
    fun `rupiah handles negative and extreme values`() {
        assertEquals("-Rp 1.500", Formatters.rupiah(-1_500))
        assertEquals("Rp 9.223.372.036.854.775.807", Formatters.rupiah(Long.MAX_VALUE))
        assertEquals("-Rp 9.223.372.036.854.775.808", Formatters.rupiah(Long.MIN_VALUE))
    }
}
