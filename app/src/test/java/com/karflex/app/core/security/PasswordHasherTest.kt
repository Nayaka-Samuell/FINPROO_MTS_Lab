package com.karflex.app.core.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Base64

class PasswordHasherTest {
    private val password = "secret123".toCharArray()
    private val stored = PasswordHasher.hash(password.copyOf())

    @Test
    fun `hash uses the documented format`() {
        val parts = stored.split("$")
        assertEquals(4, parts.size)
        assertEquals("pbkdf2", parts[0])
        assertEquals("120000", parts[1])
        assertEquals(16, Base64.getDecoder().decode(parts[2]).size)
        assertEquals(32, Base64.getDecoder().decode(parts[3]).size)
    }

    @Test
    fun `hash never contains the plaintext password`() {
        assertFalse(stored.contains("secret123"))
    }

    @Test
    fun `correct password verifies`() {
        assertTrue(PasswordHasher.verify("secret123".toCharArray(), stored))
    }

    @Test
    fun `wrong password does not verify`() {
        assertFalse(PasswordHasher.verify("secret124".toCharArray(), stored))
        assertFalse(PasswordHasher.verify("Secret123".toCharArray(), stored))
        assertFalse(PasswordHasher.verify(CharArray(0), stored))
    }

    @Test
    fun `same password gets a different salt each time`() {
        val other = PasswordHasher.hash("secret123".toCharArray())
        assertNotEquals(stored, other)
        assertNotEquals(stored.split("$")[2], other.split("$")[2])
    }

    @Test
    fun `unicode passwords round trip`() {
        val unicode = PasswordHasher.hash("pässwörd😀".toCharArray())
        assertTrue(PasswordHasher.verify("pässwörd😀".toCharArray(), unicode))
    }

    @Test
    fun `malformed stored values are rejected without throwing`() {
        val parts = stored.split("$")
        listOf(
            "",
            "plaintext",
            "secret123",
            "pbkdf2\$120000\$${parts[2]}",
            "bcrypt\$120000\$${parts[2]}\$${parts[3]}",
            "pbkdf2\$abc\$${parts[2]}\$${parts[3]}",
            "pbkdf2\$0\$${parts[2]}\$${parts[3]}",
            "pbkdf2\$999999999\$${parts[2]}\$${parts[3]}",
            "pbkdf2\$120000\$not-base64!\$${parts[3]}",
            "pbkdf2\$120000\$\$${parts[3]}",
            "pbkdf2\$120000\$${parts[2]}\$",
        ).forEach { assertFalse(it, PasswordHasher.verify("secret123".toCharArray(), it)) }
    }
}
