package com.karflex.app.core.session

import android.content.Context
import androidx.core.content.edit

/**
 * Persists the session in private SharedPreferences (ADR-006). Created only after the OTP passes.
 * Reads are cheap and safe on the main thread.
 */
class SessionManager(
    context: Context,
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun create(
        userId: Long,
        nowMillis: Long,
    ) {
        prefs.edit(commit = true) {
            putLong(KEY_USER_ID, userId)
            putLong(KEY_CREATED_AT, nowMillis)
            putLong(KEY_LAST_ACTIVE_AT, nowMillis)
        }
    }

    /** Returns the session if it is within the limits, otherwise clears it and returns null. */
    fun currentValid(nowMillis: Long): SessionData? {
        val session = read()
        if (session == null || !SessionPolicy.isValid(session, nowMillis)) {
            clear()
            return null
        }
        return session
    }

    /** Marks the user as active now, which pushes the idle limit forward (not the absolute one). */
    fun touch(nowMillis: Long) {
        prefs.edit { putLong(KEY_LAST_ACTIVE_AT, nowMillis) }
    }

    fun clear() {
        prefs.edit(commit = true) { clear() }
    }

    private fun read(): SessionData? {
        if (!prefs.contains(KEY_USER_ID) || !prefs.contains(KEY_CREATED_AT) || !prefs.contains(KEY_LAST_ACTIVE_AT)) {
            return null
        }
        return SessionData(
            userId = prefs.getLong(KEY_USER_ID, 0),
            createdAtMillis = prefs.getLong(KEY_CREATED_AT, 0),
            lastActiveAtMillis = prefs.getLong(KEY_LAST_ACTIVE_AT, 0),
        )
    }

    private companion object {
        const val PREFS_NAME = "karflex_session"
        const val KEY_USER_ID = "userId"
        const val KEY_CREATED_AT = "createdAt"
        const val KEY_LAST_ACTIVE_AT = "lastActiveAt"
    }
}
