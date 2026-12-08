package com.karflex.app.data.model

/** One row of the Vehicle table (ERD). [image] is an https URL from the vehicle JSON. */
data class Vehicle(
    val id: Long,
    val modelName: String,
    val type: String,
    val brand: String,
    val pricePerDay: Long,
    val transmission: String,
    val image: String,
    val description: String,
) {
    val isMotorcycle: Boolean get() = type.equals(TYPE_MOTORCYCLE, ignoreCase = true)

    companion object {
        const val TYPE_MOTORCYCLE = "Motorcycle"
    }
}

/** A vehicle as shown on Browse: rented out means it has an Active rental. */
data class BrowseVehicle(
    val vehicle: Vehicle,
    val isRentedOut: Boolean,
)
