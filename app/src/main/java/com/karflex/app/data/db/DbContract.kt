package com.karflex.app.data.db

/**
 * Table and column names, matching the ERD in the project case exactly.
 * See docs/ARCHITECTURE.md "Data model".
 */
object DbContract {
    const val DATABASE_NAME = "karflex.db"
    const val DATABASE_VERSION = 1

    object Users {
        const val TABLE = "Users"
        const val USER_ID = "UserID"
        const val USERNAME = "Username"
        const val PASSWORD = "Password"
        const val PHONE_NUMBER = "PhoneNumber"
    }

    object Vehicle {
        const val TABLE = "Vehicle"
        const val VEHICLE_ID = "VehicleID"
        const val MODEL_NAME = "ModelName"
        const val TYPE = "Type"
        const val BRAND = "Brand"
        const val PRICE_PER_DAY = "PricePerDay"
        const val TRANSMISSION = "Transmission"
        const val IMAGE = "Image"
        const val DESCRIPTION = "Description"
    }

    object Rentals {
        const val TABLE = "Rentals"
        const val RENTAL_ID = "RentalID"
        const val VEHICLE_ID = "VehicleID"
        const val USER_ID = "UserID"
        const val DURATION = "Duration"
        const val START_DATE = "StartDate"
        const val STATUS = "Status"

        const val STATUS_ACTIVE = "Active"
        const val STATUS_COMPLETED = "Completed"
        const val MIN_DURATION = 1
        const val MAX_DURATION = 365
    }
}
