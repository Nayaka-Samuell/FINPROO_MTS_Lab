package com.karflex.app.data.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.karflex.app.data.db.DbContract.Rentals
import com.karflex.app.data.db.DbContract.Users
import com.karflex.app.data.db.DbContract.Vehicle

/**
 * Owns the SQLite schema. Use [getInstance] so the whole app shares one connection.
 * All queries elsewhere must use `?` bindings or ContentValues, never string concatenation.
 */
class KarFlexDbHelper private constructor(
    context: Context,
) : SQLiteOpenHelper(context, DbContract.DATABASE_NAME, null, DbContract.DATABASE_VERSION) {
    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        SCHEMA.forEach(db::execSQL)
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int,
    ) {
        // Version 1 is the first schema. Add stepwise migrations here when the version is bumped.
    }

    companion object {
        @Volatile
        private var instance: KarFlexDbHelper? = null

        fun getInstance(context: Context): KarFlexDbHelper =
            instance ?: synchronized(this) {
                instance ?: KarFlexDbHelper(context.applicationContext).also { instance = it }
            }

        internal val SCHEMA: List<String> =
            listOf(
                """
                CREATE TABLE ${Users.TABLE} (
                    ${Users.USER_ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                    ${Users.USERNAME} VARCHAR(255) NOT NULL UNIQUE COLLATE NOCASE,
                    ${Users.PASSWORD} VARCHAR(255) NOT NULL,
                    ${Users.PHONE_NUMBER} VARCHAR(255) NOT NULL
                )
                """.trimIndent(),
                """
                CREATE TABLE ${Vehicle.TABLE} (
                    ${Vehicle.VEHICLE_ID} INTEGER PRIMARY KEY,
                    ${Vehicle.MODEL_NAME} VARCHAR(255) NOT NULL,
                    ${Vehicle.TYPE} VARCHAR(255) NOT NULL,
                    ${Vehicle.BRAND} VARCHAR(255) NOT NULL,
                    ${Vehicle.PRICE_PER_DAY} INTEGER NOT NULL CHECK (${Vehicle.PRICE_PER_DAY} >= 0),
                    ${Vehicle.TRANSMISSION} VARCHAR(255) NOT NULL,
                    ${Vehicle.IMAGE} VARCHAR(255) NOT NULL,
                    ${Vehicle.DESCRIPTION} VARCHAR(255) NOT NULL
                )
                """.trimIndent(),
                """
                CREATE TABLE ${Rentals.TABLE} (
                    ${Rentals.RENTAL_ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                    ${Rentals.VEHICLE_ID} INTEGER NOT NULL REFERENCES ${Vehicle.TABLE}(${Vehicle.VEHICLE_ID}),
                    ${Rentals.USER_ID} INTEGER NOT NULL REFERENCES ${Users.TABLE}(${Users.USER_ID}),
                    ${Rentals.DURATION} INTEGER NOT NULL
                        CHECK (${Rentals.DURATION} BETWEEN ${Rentals.MIN_DURATION} AND ${Rentals.MAX_DURATION}),
                    ${Rentals.START_DATE} VARCHAR(255) NOT NULL,
                    ${Rentals.STATUS} VARCHAR(255) NOT NULL
                        CHECK (${Rentals.STATUS} IN ('${Rentals.STATUS_ACTIVE}', '${Rentals.STATUS_COMPLETED}'))
                )
                """.trimIndent(),
                "CREATE INDEX idx_rentals_user ON ${Rentals.TABLE}(${Rentals.USER_ID})",
                "CREATE INDEX idx_rentals_vehicle_status ON ${Rentals.TABLE}(${Rentals.VEHICLE_ID}, ${Rentals.STATUS})",
            )
    }
}
