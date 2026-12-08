package com.karflex.app.core.otp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Random

class OtpGeneratorTest {
    /** Deterministic source so edge values can be checked. */
    private class FixedRandom(
        private val value: Int,
    ) : Random() {
        override fun nextInt(bound: Int): Int = value
    }

    @Test
    fun `codes are always 4 ascii digits`() {
        val generator = OtpGenerator()
        repeat(2_000) {
            val code = generator.generate()
            assertEquals(code, 4, code.length)
            assertTrue(code, code.all { it in '0'..'9' })
        }
    }

    @Test
    fun `leading zeros are kept`() {
        assertEquals("0000", OtpGenerator(FixedRandom(0)).generate())
        assertEquals("0042", OtpGenerator(FixedRandom(42)).generate())
        assertEquals("9999", OtpGenerator(FixedRandom(9_999)).generate())
    }

    @Test
    fun `codes are not repeated constantly`() {
        val generator = OtpGenerator()
        val distinct = (1..200).map { generator.generate() }.toSet()
        // 200 draws from 10,000 values: a working CSPRNG gives ~198 distinct codes.
        assertTrue("only ${distinct.size} distinct", distinct.size > 150)
    }
}
