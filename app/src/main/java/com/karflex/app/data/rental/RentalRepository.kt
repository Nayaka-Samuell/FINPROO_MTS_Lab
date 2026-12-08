package com.karflex.app.data.rental

import android.content.ContentValues
import android.database.DatabaseUtils
import androidx.core.database.sqlite.transaction
import com.karflex.app.core.rental.RentalStatus
import com.karflex.app.data.db.DbContract.Rentals
import com.karflex.app.data.db.KarFlexDbHelper
import com.karflex.app.data.model.RentalWithVehicle
import com.karflex.app.data.vehicle.toVehicle
import java.time.LocalDate
import com.karflex.app.data.db.DbContract.Vehicle as VehicleTable

sealed interface RentResult {
    data class Success(
        val rentalId: Long,
    ) : RentResult

    /** Someone already has an Active rental on this vehicle. */
    data object AlreadyRented : RentResult
}

sealed interface UpdateDurationResult {
    /** [stillActive] is false when the new, shorter duration has already passed (now Completed). */
    data class Updated(
        val stillActive: Boolean,
    ) : UpdateDurationResult

    /** Not this user's rental, or no longer Active. */
    data object NotActive : UpdateDurationResult
}

/** Access to the Rentals table. Blocking calls: run them off the main thread. */
class RentalRepository(
    private val dbHelper: KarFlexDbHelper,
) {
    /**
     * Flips every Active rental whose period has passed to Completed (ARCHITECTURE "Logic inti").
     * Run before reading any list that shows rental state. Rows with a malformed StartDate are left alone.
     */
    fun completeExpired(today: LocalDate) {
        dbHelper.writableDatabase.transaction {
            val expiredIds =
                query(
                    Rentals.TABLE,
                    arrayOf(Rentals.RENTAL_ID, Rentals.START_DATE, Rentals.DURATION),
                    "${Rentals.STATUS} = ?",
                    arrayOf(Rentals.STATUS_ACTIVE),
                    null,
                    null,
                    null,
                ).use { cursor ->
                    buildList {
                        while (cursor.moveToNext()) {
                            val start = RentalStatus.parseStartDate(cursor.getString(1)) ?: continue
                            if (RentalStatus.isCompleted(start, cursor.getInt(2), today)) add(cursor.getLong(0))
                        }
                    }
                }
            val completed = ContentValues().apply { put(Rentals.STATUS, Rentals.STATUS_COMPLETED) }
            expiredIds.forEach { id ->
                update(Rentals.TABLE, completed, "${Rentals.RENTAL_ID} = ?", arrayOf(id.toString()))
            }
        }
    }

    /**
     * Rents a vehicle starting today (US-06). The "already rented?" check and the insert run in one
     * exclusive transaction, so double taps or two users at once cannot create two Active rentals (T-14).
     */
    fun rent(
        vehicleId: Long,
        userId: Long,
        durationDays: Int,
        today: LocalDate,
    ): RentResult =
        dbHelper.writableDatabase.transaction {
            completeExpired(today)
            val alreadyRented =
                DatabaseUtils.queryNumEntries(
                    this,
                    Rentals.TABLE,
                    "${Rentals.VEHICLE_ID} = ? AND ${Rentals.STATUS} = ?",
                    arrayOf(vehicleId.toString(), Rentals.STATUS_ACTIVE),
                ) > 0
            if (alreadyRented) {
                RentResult.AlreadyRented
            } else {
                val values =
                    ContentValues().apply {
                        put(Rentals.VEHICLE_ID, vehicleId)
                        put(Rentals.USER_ID, userId)
                        put(Rentals.DURATION, durationDays)
                        put(Rentals.START_DATE, today.toString())
                        put(Rentals.STATUS, Rentals.STATUS_ACTIVE)
                    }
                RentResult.Success(insertOrThrow(Rentals.TABLE, null, values))
            }
        }

    /** The user's Active rentals, newest first (US-07). Expired ones are completed first. */
    fun getActiveForUser(
        userId: Long,
        today: LocalDate,
    ): List<RentalWithVehicle> {
        completeExpired(today)
        return queryWithVehicle(
            "r.${Rentals.USER_ID} = ? AND r.${Rentals.STATUS} = ?",
            arrayOf(userId.toString(), Rentals.STATUS_ACTIVE),
        )
    }

    /** All of the user's rentals, Active and Completed, newest first (US-09). Expired ones are completed first. */
    fun getAllForUser(
        userId: Long,
        today: LocalDate,
    ): List<RentalWithVehicle> {
        completeExpired(today)
        return queryWithVehicle("r.${Rentals.USER_ID} = ?", arrayOf(userId.toString()))
    }

    /**
     * Changes the duration of one of the user's Active rentals, then re-checks completion (PRD US-07).
     * The `UserID` condition means another user's rental id simply matches nothing (T-06).
     */
    fun updateDuration(
        rentalId: Long,
        userId: Long,
        durationDays: Int,
        today: LocalDate,
    ): UpdateDurationResult =
        dbHelper.writableDatabase.transaction {
            val values = ContentValues().apply { put(Rentals.DURATION, durationDays) }
            val updated = update(Rentals.TABLE, values, OWN_ACTIVE_RENTAL, ownActiveArgs(rentalId, userId))
            if (updated == 0) {
                UpdateDurationResult.NotActive
            } else {
                completeExpired(today)
                val stillActive =
                    DatabaseUtils.queryNumEntries(this, Rentals.TABLE, OWN_ACTIVE_RENTAL, ownActiveArgs(rentalId, userId)) > 0
                UpdateDurationResult.Updated(stillActive)
            }
        }

    /** Cancels (physically deletes, as the case requires) one of the user's Active rentals. */
    fun cancel(
        rentalId: Long,
        userId: Long,
    ): Boolean = dbHelper.writableDatabase.delete(Rentals.TABLE, OWN_ACTIVE_RENTAL, ownActiveArgs(rentalId, userId)) > 0

    private fun queryWithVehicle(
        where: String,
        args: Array<String>,
    ): List<RentalWithVehicle> =
        dbHelper.readableDatabase.rawQuery("$RENTAL_WITH_VEHICLE_SELECT WHERE $where $NEWEST_FIRST", args).use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    val start = RentalStatus.parseStartDate(cursor.getString(cursor.getColumnIndexOrThrow(START_ALIAS))) ?: continue
                    add(
                        RentalWithVehicle(
                            rentalId = cursor.getLong(cursor.getColumnIndexOrThrow(RENTAL_ID_ALIAS)),
                            vehicle = cursor.toVehicle(),
                            durationDays = cursor.getInt(cursor.getColumnIndexOrThrow(DURATION_ALIAS)),
                            startDate = start,
                            status = cursor.getString(cursor.getColumnIndexOrThrow(STATUS_ALIAS)),
                        ),
                    )
                }
            }
        }

    private fun ownActiveArgs(
        rentalId: Long,
        userId: Long,
    ) = arrayOf(rentalId.toString(), userId.toString(), Rentals.STATUS_ACTIVE)

    private companion object {
        const val OWN_ACTIVE_RENTAL = "${Rentals.RENTAL_ID} = ? AND ${Rentals.USER_ID} = ? AND ${Rentals.STATUS} = ?"

        const val RENTAL_ID_ALIAS = "r_RentalID"
        const val DURATION_ALIAS = "r_Duration"
        const val START_ALIAS = "r_StartDate"
        const val STATUS_ALIAS = "r_Status"

        val RENTAL_WITH_VEHICLE_SELECT =
            """
            SELECT r.${Rentals.RENTAL_ID} AS $RENTAL_ID_ALIAS, r.${Rentals.DURATION} AS $DURATION_ALIAS,
                   r.${Rentals.START_DATE} AS $START_ALIAS, r.${Rentals.STATUS} AS $STATUS_ALIAS, v.*
            FROM ${Rentals.TABLE} r
            JOIN ${VehicleTable.TABLE} v ON v.${VehicleTable.VEHICLE_ID} = r.${Rentals.VEHICLE_ID}
            """.trimIndent()

        const val NEWEST_FIRST = "ORDER BY r.${Rentals.START_DATE} DESC, r.${Rentals.RENTAL_ID} DESC"
    }
}
