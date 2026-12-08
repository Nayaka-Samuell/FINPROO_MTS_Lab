package com.karflex.app.data.rental

import android.content.ContentValues
import android.database.DatabaseUtils
import androidx.core.database.sqlite.transaction
import com.karflex.app.core.rental.RentalStatus
import com.karflex.app.data.db.DbContract.Rentals
import com.karflex.app.data.db.KarFlexDbHelper
import java.time.LocalDate

sealed interface RentResult {
    data class Success(
        val rentalId: Long,
    ) : RentResult

    /** Someone already has an Active rental on this vehicle. */
    data object AlreadyRented : RentResult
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
}
