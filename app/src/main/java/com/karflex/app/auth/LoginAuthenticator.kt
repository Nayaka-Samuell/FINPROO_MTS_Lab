package com.karflex.app.auth

import com.karflex.app.core.security.PasswordHasher
import com.karflex.app.data.model.User
import com.karflex.app.data.model.UserCredentials

/**
 * Checks a username + password pair. Pure logic (the lookup is injected) so it runs in JVM tests.
 * Blocking and slow by design: call off the main thread.
 */
class LoginAuthenticator(
    private val findCredentials: (String) -> UserCredentials?,
) {
    /** Returns the user on success, or null for an unknown username or a wrong password alike. */
    fun authenticate(
        username: String,
        password: CharArray,
    ): User? {
        val credentials = findCredentials(username)
        // Always run one PBKDF2 verify, even for unknown usernames, so response time
        // does not reveal which usernames exist (THREAT_MODEL T-03).
        val matches = PasswordHasher.verify(password, credentials?.passwordHash ?: dummyHash)
        return if (credentials != null && matches) credentials.user else null
    }

    private companion object {
        val dummyHash: String by lazy { PasswordHasher.hash("karflex-timing-dummy".toCharArray()) }
    }
}
