package com.karflex.app.data.model

import com.karflex.app.core.rental.RentalStatus
import java.time.LocalDate

/** A rental joined with its vehicle, for My Rental and Rental History. */
data class RentalWithVehicle(
    val rentalId: Long,
    val vehicle: Vehicle,
    val durationDays: Int,
    val startDate: LocalDate,
    val status: String,
) {
    val lastDay: LocalDate get() = RentalStatus.lastDay(startDate, durationDays)
}
