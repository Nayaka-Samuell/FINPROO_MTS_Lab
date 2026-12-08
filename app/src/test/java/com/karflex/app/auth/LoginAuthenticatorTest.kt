package com.karflex.app.auth

import com.karflex.app.core.security.PasswordHasher
import com.karflex.app.data.model.User
import com.karflex.app.data.model.UserCredentials
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LoginAuthenticatorTest {
    private val budi = User(id = 7, username = "budi", phoneNumber = "15555215554")
    private val stored = UserCredentials(budi, PasswordHasher.hash("secret1".toCharArray()))
    private val lookups = mutableListOf<String>()
    private val authenticator =
        LoginAuthenticator { username ->
            lookups += username
            stored.takeIf { username.equals("budi", ignoreCase = true) }
        }

    @Test
    fun `correct password returns the user`() {
        assertEquals(budi, authenticator.authenticate("budi", "secret1".toCharArray()))
    }

    @Test
    fun `wrong password returns null`() {
        assertNull(authenticator.authenticate("budi", "secret2".toCharArray()))
        assertNull(authenticator.authenticate("budi", CharArray(0)))
    }

    @Test
    fun `unknown username returns null, same as a wrong password`() {
        assertNull(authenticator.authenticate("andi", "secret1".toCharArray()))
    }

    @Test
    fun `username is passed to the lookup unchanged`() {
        authenticator.authenticate("BuDi", "secret1".toCharArray())
        assertEquals(listOf("BuDi"), lookups)
    }

    @Test
    fun `a corrupted stored hash fails closed`() {
        val corrupted = LoginAuthenticator { UserCredentials(budi, "secret1") }
        assertNull(corrupted.authenticate("budi", "secret1".toCharArray()))
    }
}
