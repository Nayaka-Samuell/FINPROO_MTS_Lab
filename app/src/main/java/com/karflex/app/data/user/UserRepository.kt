package com.karflex.app.data.user

import android.content.ContentValues
import android.database.sqlite.SQLiteConstraintException
import com.karflex.app.data.db.DbContract.Users
import com.karflex.app.data.db.KarFlexDbHelper
import com.karflex.app.data.model.User
import com.karflex.app.data.model.UserCredentials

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

    /** Account details for the Profile header, or null if the user no longer exists. */
    fun findById(userId: Long): User? =
        dbHelper.readableDatabase
            .query(
                Users.TABLE,
                arrayOf(Users.USER_ID, Users.USERNAME, Users.PHONE_NUMBER),
                "${Users.USER_ID} = ?",
                arrayOf(userId.toString()),
                null,
                null,
                null,
                "1",
            ).use { cursor ->
                if (!cursor.moveToFirst()) return@use null
                User(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow(Users.USER_ID)),
                    username = cursor.getString(cursor.getColumnIndexOrThrow(Users.USERNAME)),
                    phoneNumber = cursor.getString(cursor.getColumnIndexOrThrow(Users.PHONE_NUMBER)),
                )
            }

    /** True if the user behind a stored session still exists. */
    fun exists(userId: Long): Boolean =
        dbHelper.readableDatabase
            .query(
                Users.TABLE,
                arrayOf(Users.USER_ID),
                "${Users.USER_ID} = ?",
                arrayOf(userId.toString()),
                null,
                null,
                null,
                "1",
            ).use { it.moveToFirst() }

    /** Looks up a user for the login check. Matching is case-insensitive via the column's NOCASE collation. */
    fun findCredentials(username: String): UserCredentials? =
        dbHelper.readableDatabase
            .query(
                Users.TABLE,
                arrayOf(Users.USER_ID, Users.USERNAME, Users.PHONE_NUMBER, Users.PASSWORD),
                "${Users.USERNAME} = ?",
                arrayOf(username),
                null,
                null,
                null,
                "1",
            ).use { cursor ->
                if (!cursor.moveToFirst()) return@use null
                UserCredentials(
                    user =
                        User(
                            id = cursor.getLong(cursor.getColumnIndexOrThrow(Users.USER_ID)),
                            username = cursor.getString(cursor.getColumnIndexOrThrow(Users.USERNAME)),
                            phoneNumber = cursor.getString(cursor.getColumnIndexOrThrow(Users.PHONE_NUMBER)),
                        ),
                    passwordHash = cursor.getString(cursor.getColumnIndexOrThrow(Users.PASSWORD)),
                )
            }
}
