package com.karflex.app.core.session

/** What is stored for a logged-in user. No password, no OTP. Times are epoch millis. */
data class SessionData(
    val userId: Long,
    val createdAtMillis: Long,
    val lastActiveAtMillis: Long,
)

/**
 * Session limits agreed in docs/BRIEF.md (ADR-006). Pure logic so the edges can be unit tested.
 */
object SessionPolicy {
    private const val DAY_MILLIS = 24 * 60 * 60 * 1000L
    const val IDLE_LIMIT_MILLIS = 3 * DAY_MILLIS
    const val ABSOLUTE_LIMIT_MILLIS = 7 * DAY_MILLIS

    fun isValid(
        session: SessionData,
        nowMillis: Long,
    ): Boolean =
        session.userId > 0 &&
            session.lastActiveAtMillis >= session.createdAtMillis &&
            // Clock moved backwards (T-09): treat as invalid instead of extending the session.
            nowMillis >= session.lastActiveAtMillis &&
            nowMillis - session.createdAtMillis <= ABSOLUTE_LIMIT_MILLIS &&
            nowMillis - session.lastActiveAtMillis <= IDLE_LIMIT_MILLIS
}
