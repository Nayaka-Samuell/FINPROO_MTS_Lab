package com.karflex.app.core.otp

import java.security.SecureRandom
import java.util.Random

/** Generates the 4-digit login code. Uses a CSPRNG; the code is never logged or stored on disk. */
class OtpGenerator(
    private val random: Random = SecureRandom(),
) {
    /** Uniform over 0000–9999, keeping leading zeros. */
    fun generate(): String = random.nextInt(CODE_SPACE).toString().padStart(CODE_LENGTH, '0')

    companion object {
        const val CODE_LENGTH = 4
        private const val CODE_SPACE = 10_000
    }
}
