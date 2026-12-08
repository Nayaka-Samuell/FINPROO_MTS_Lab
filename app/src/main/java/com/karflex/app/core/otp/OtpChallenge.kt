package com.karflex.app.core.otp

import java.security.MessageDigest

sealed interface OtpResult {
    data class Success(
        val userId: Long,
    ) : OtpResult

    data class Wrong(
        val attemptsLeft: Int,
    ) : OtpResult

    /** Third wrong code: the challenge is closed and the user must log in again. */
    data object TooManyAttempts : OtpResult

    /** Older than [OtpChallenge.TTL_MILLIS], clock went backwards, or already used. */
    data object Expired : OtpResult
}

/**
 * One pending OTP for one login. Pure logic with an injected clock (`nowMillis`) so it is unit testable.
 * Once it returns anything other than [OtpResult.Wrong] it is closed for good.
 */
class OtpChallenge private constructor(
    val userId: Long,
    private val code: String,
    private val createdAtMillis: Long,
) {
    private var attemptsLeft = MAX_ATTEMPTS
    private var closed = false

    fun verify(
        input: String,
        nowMillis: Long,
    ): OtpResult {
        if (closed) return OtpResult.Expired
        if (nowMillis < createdAtMillis || nowMillis - createdAtMillis > TTL_MILLIS) {
            closed = true
            return OtpResult.Expired
        }
        if (MessageDigest.isEqual(input.toByteArray(), code.toByteArray())) {
            closed = true
            return OtpResult.Success(userId)
        }
        attemptsLeft--
        if (attemptsLeft <= 0) {
            closed = true
            return OtpResult.TooManyAttempts
        }
        return OtpResult.Wrong(attemptsLeft)
    }

    companion object {
        const val MAX_ATTEMPTS = 3
        const val TTL_MILLIS = 5 * 60 * 1000L

        fun create(
            userId: Long,
            code: String,
            nowMillis: Long,
        ): OtpChallenge = OtpChallenge(userId, code, nowMillis)
    }
}

/**
 * Holds the single in-flight challenge in process memory only (ARCHITECTURE "Auth"):
 * if the app process dies, the code is gone and the user logs in again. Main thread only.
 */
object PendingOtp {
    var current: OtpChallenge? = null
        private set

    fun start(challenge: OtpChallenge) {
        current = challenge
    }

    fun clear() {
        current = null
    }
}
