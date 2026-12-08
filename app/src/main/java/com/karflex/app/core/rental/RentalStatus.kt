package com.karflex.app.core.rental

import java.time.LocalDate
import java.time.format.DateTimeParseException

/** Pure rental date rules (docs/PRD.md "Keputusan Fase 1"). */
object RentalStatus {
    /**
     * A rental is Completed once today is strictly after start date + duration.
     * Example from the PRD: start 7 Dec, 1 day → still Active on 8 Dec, Completed from 9 Dec.
     */
    fun isCompleted(
        startDate: LocalDate,
        durationDays: Int,
        today: LocalDate,
    ): Boolean = today.isAfter(lastDay(startDate, durationDays))

    /** Last day the vehicle is still rented (start + duration). The rental completes the day after. */
    fun lastDay(
        startDate: LocalDate,
        durationDays: Int,
    ): LocalDate = startDate.plusDays(durationDays.toLong())

    /** StartDate is stored as ISO "yyyy-MM-dd". Returns null for a malformed value instead of throwing. */
    fun parseStartDate(value: String): LocalDate? =
        try {
            LocalDate.parse(value)
        } catch (_: DateTimeParseException) {
            null
        }
}
