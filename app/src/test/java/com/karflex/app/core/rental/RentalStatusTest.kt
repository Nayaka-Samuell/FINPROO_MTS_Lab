package com.karflex.app.core.rental

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class RentalStatusTest {
    private val dec7 = LocalDate.of(2026, 12, 7)

    @Test
    fun `PRD example - start 7 Dec for 1 day completes from 9 Dec`() {
        assertFalse(RentalStatus.isCompleted(dec7, 1, dec7))
        assertFalse(RentalStatus.isCompleted(dec7, 1, LocalDate.of(2026, 12, 8)))
        assertTrue(RentalStatus.isCompleted(dec7, 1, LocalDate.of(2026, 12, 9)))
    }

    @Test
    fun `longer rentals and month or year boundaries`() {
        assertFalse(RentalStatus.isCompleted(dec7, 30, LocalDate.of(2027, 1, 6)))
        assertTrue(RentalStatus.isCompleted(dec7, 30, LocalDate.of(2027, 1, 7)))
        assertFalse(RentalStatus.isCompleted(dec7, 365, LocalDate.of(2027, 12, 7)))
        assertTrue(RentalStatus.isCompleted(dec7, 365, LocalDate.of(2027, 12, 8)))
    }

    @Test
    fun `today before the start date is not completed`() {
        assertFalse(RentalStatus.isCompleted(dec7, 1, LocalDate.of(2026, 12, 1)))
    }

    @Test
    fun `start date parsing`() {
        assertEquals(dec7, RentalStatus.parseStartDate("2026-12-07"))
        assertNull(RentalStatus.parseStartDate("07/12/2026"))
        assertNull(RentalStatus.parseStartDate(""))
        assertNull(RentalStatus.parseStartDate("2026-02-30"))
    }

    @Test
    fun `last day is start plus duration, the day before it completes`() {
        val last = RentalStatus.lastDay(dec7, 2)
        assertEquals(LocalDate.of(2026, 12, 9), last)
        assertFalse(RentalStatus.isCompleted(dec7, 2, last))
        assertTrue(RentalStatus.isCompleted(dec7, 2, last.plusDays(1)))
    }
}
