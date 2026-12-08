package com.karflex.app.data.vehicle

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import androidx.core.database.sqlite.transaction
import com.karflex.app.data.db.DbContract.Rentals
import com.karflex.app.data.db.KarFlexDbHelper
import com.karflex.app.data.model.BrowseVehicle
import com.karflex.app.data.model.Vehicle
import com.karflex.app.data.db.DbContract.Vehicle as VehicleTable

/** Access to the Vehicle table. Blocking calls: run them off the main thread. */
class VehicleRepository(
    private val dbHelper: KarFlexDbHelper,
) {
    /** Inserts all vehicles in one transaction. Existing ids are kept, so a double fetch cannot duplicate rows. */
    fun insertAll(vehicles: List<Vehicle>) {
        dbHelper.writableDatabase.transaction {
            vehicles.forEach { vehicle ->
                insertWithOnConflict(VehicleTable.TABLE, null, vehicle.toValues(), SQLiteDatabase.CONFLICT_IGNORE)
            }
        }
    }

    /** All vehicles, each flagged if it currently has an Active rental (any user). */
    fun getAllForBrowse(): List<BrowseVehicle> =
        dbHelper.readableDatabase
            .rawQuery("$BROWSE_SELECT ORDER BY v.${VehicleTable.VEHICLE_ID}", arrayOf(Rentals.STATUS_ACTIVE))
            .use { cursor -> buildList { while (cursor.moveToNext()) add(cursor.toBrowseVehicle()) } }

    /** One vehicle for the Detail screen, or null if the id does not exist. */
    fun findForDetail(vehicleId: Long): BrowseVehicle? =
        dbHelper.readableDatabase
            .rawQuery(
                "$BROWSE_SELECT WHERE v.${VehicleTable.VEHICLE_ID} = ?",
                arrayOf(Rentals.STATUS_ACTIVE, vehicleId.toString()),
            ).use { cursor -> if (cursor.moveToFirst()) cursor.toBrowseVehicle() else null }

    private fun Cursor.toBrowseVehicle() = BrowseVehicle(toVehicle(), getInt(getColumnIndexOrThrow(IS_RENTED)) == 1)

    private fun Vehicle.toValues() =
        ContentValues().apply {
            put(VehicleTable.VEHICLE_ID, id)
            put(VehicleTable.MODEL_NAME, modelName)
            put(VehicleTable.TYPE, type)
            put(VehicleTable.BRAND, brand)
            put(VehicleTable.PRICE_PER_DAY, pricePerDay)
            put(VehicleTable.TRANSMISSION, transmission)
            put(VehicleTable.IMAGE, image)
            put(VehicleTable.DESCRIPTION, description)
        }

    private companion object {
        const val IS_RENTED = "IsRentedOut"

        /** First `?` is the Active status; callers append WHERE/ORDER BY with their own bound args. */
        val BROWSE_SELECT =
            """
            SELECT v.*, EXISTS (
                SELECT 1 FROM ${Rentals.TABLE} r
                WHERE r.${Rentals.VEHICLE_ID} = v.${VehicleTable.VEHICLE_ID} AND r.${Rentals.STATUS} = ?
            ) AS $IS_RENTED
            FROM ${VehicleTable.TABLE} v
            """.trimIndent()
    }
}

internal fun Cursor.toVehicle(): Vehicle =
    Vehicle(
        id = getLong(getColumnIndexOrThrow(VehicleTable.VEHICLE_ID)),
        modelName = getString(getColumnIndexOrThrow(VehicleTable.MODEL_NAME)),
        type = getString(getColumnIndexOrThrow(VehicleTable.TYPE)),
        brand = getString(getColumnIndexOrThrow(VehicleTable.BRAND)),
        pricePerDay = getLong(getColumnIndexOrThrow(VehicleTable.PRICE_PER_DAY)),
        transmission = getString(getColumnIndexOrThrow(VehicleTable.TRANSMISSION)),
        image = getString(getColumnIndexOrThrow(VehicleTable.IMAGE)),
        description = getString(getColumnIndexOrThrow(VehicleTable.DESCRIPTION)),
    )
