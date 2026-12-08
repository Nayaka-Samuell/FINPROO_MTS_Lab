package com.karflex.app.core.otp

import org.junit.Assert.assertEquals
import org.junit.Test

class OtpChallengeTest {
    private val start = 1_000_000L

    private fun challenge() = OtpChallenge.create(userId = 7, code = "0042", nowMillis = start)

    @Test
    fun `correct code succeeds with the user id`() {
        assertEquals(OtpResult.Success(7), challenge().verify("0042", start + 1_000))
    }

    @Test
    fun `leading zeros matter`() {
        assertEquals(OtpResult.Wrong(2), challenge().verify("42", start))
    }

    @Test
    fun `three wrong codes lock the challenge`() {
        val otp = challenge()
        assertEquals(OtpResult.Wrong(2), otp.verify("1111", start))
        assertEquals(OtpResult.Wrong(1), otp.verify("2222", start))
        assertEquals(OtpResult.TooManyAttempts, otp.verify("3333", start))
        // Even the right code is refused afterwards.
        assertEquals(OtpResult.Expired, otp.verify("0042", start))
    }

    @Test
    fun `right code on the last attempt still succeeds`() {
        val otp = challenge()
        otp.verify("1111", start)
        otp.verify("2222", start)
        assertEquals(OtpResult.Success(7), otp.verify("0042", start))
    }

    @Test
    fun `a used code cannot be reused`() {
        val otp = challenge()
        otp.verify("0042", start)
        assertEquals(OtpResult.Expired, otp.verify("0042", start))
    }

    @Test
    fun `code expires after five minutes`() {
        assertEquals(OtpResult.Success(7), challenge().verify("0042", start + OtpChallenge.TTL_MILLIS))
        assertEquals(OtpResult.Expired, challenge().verify("0042", start + OtpChallenge.TTL_MILLIS + 1))
    }

    @Test
    fun `clock moved backwards counts as expired`() {
        assertEquals(OtpResult.Expired, challenge().verify("0042", start - 1))
    }

    @Test
    fun `pending holder starts and clears`() {
        val otp = challenge()
        PendingOtp.start(otp)
        assertEquals(otp, PendingOtp.current)
        PendingOtp.clear()
        assertEquals(null, PendingOtp.current)
    }
}
