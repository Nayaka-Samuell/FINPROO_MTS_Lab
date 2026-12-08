package com.karflex.app.core.rental

import com.karflex.app.data.model.RentalWithVehicle

/** Rental History search (US-09): case-insensitive match on the vehicle name. Pure, so it is unit tested. */
object RentalSearch {
    fun filter(
        rentals: List<RentalWithVehicle>,
        query: String,
    ): List<RentalWithVehicle> {
        val needle = query.trim()
        if (needle.isEmpty()) return rentals
        return rentals.filter { it.vehicle.modelName.contains(needle, ignoreCase = true) }
    }
}
