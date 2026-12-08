package com.karflex.app.data.user

import android.content.ContentValues
import android.database.sqlite.SQLiteConstraintException
import com.karflex.app.data.db.DbContract.Users
import com.karflex.app.data.db.KarFlexDbHelper

sealed interface RegisterResult {
    data class Success(
        val userId: Long,
    ) : RegisterResult

    data object UsernameTaken : RegisterResult
}

/** Access to the Users table. Blocking calls: run them off the main thread. */
class UserRepository(
    private val dbHelper: KarFlexDbHelper,
) {
    /**
     * Inserts a new user. Uniqueness (case-insensitive) is enforced by the
     * `UNIQUE COLLATE NOCASE` constraint, so two fast taps cannot create duplicates.
     */
    fun register(
        username: String,
        passwordHash: String,
        phoneNumber: String,
    ): RegisterResult {
        val values =
            ContentValues().apply {
                put(Users.USERNAME, username)
                put(Users.PASSWORD, passwordHash)
                put(Users.PHONE_NUMBER, phoneNumber)
            }
        return try {
            RegisterResult.Success(dbHelper.writableDatabase.insertOrThrow(Users.TABLE, null, values))
        } catch (_: SQLiteConstraintException) {
            // All NOT NULL columns are always set, so the only constraint that can fail is UNIQUE(Username).
            RegisterResult.UsernameTaken
        }
    }
}
