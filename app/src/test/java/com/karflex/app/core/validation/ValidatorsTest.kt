package com.karflex.app.core.validation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValidatorsTest {
    // Username

    @Test
    fun `username is trimmed before validation`() {
        assertEquals("budi", Validators.normalizeUsername("  budi \n"))
    }

    @Test
    fun `empty or whitespace-only username is rejected as empty`() {
        assertEquals(ValidationError.USERNAME_EMPTY, Validators.validateUsername(Validators.normalizeUsername("")))
        assertEquals(ValidationError.USERNAME_EMPTY, Validators.validateUsername(Validators.normalizeUsername("   ")))
    }

    @Test
    fun `username length boundaries`() {
        assertEquals(ValidationError.USERNAME_LENGTH, Validators.validateUsername("ab"))
        assertNull(Validators.validateUsername("abc"))
        assertNull(Validators.validateUsername("a".repeat(30)))
        assertEquals(ValidationError.USERNAME_LENGTH, Validators.validateUsername("a".repeat(31)))
    }

    @Test
    fun `username allows letters digits underscore and dot only`() {
        assertNull(Validators.validateUsername("Budi_99.x"))
        listOf("budi santoso", "budi!", "büdi", "budi😀", "budi-x").forEach {
            assertEquals(it, ValidationError.USERNAME_CHARACTERS, Validators.validateUsername(it))
        }
    }

    // Password

    @Test
    fun `empty or blank password is rejected as empty`() {
        assertEquals(ValidationError.PASSWORD_EMPTY, Validators.validatePassword(""))
        assertEquals(ValidationError.PASSWORD_EMPTY, Validators.validatePassword("      "))
    }

    @Test
    fun `password length boundaries`() {
        assertEquals(ValidationError.PASSWORD_TOO_SHORT, Validators.validatePassword("12345"))
        assertNull(Validators.validatePassword("123456"))
        assertNull(Validators.validatePassword("a".repeat(64)))
        assertEquals(ValidationError.PASSWORD_TOO_LONG, Validators.validatePassword("a".repeat(65)))
    }

    @Test
    fun `password length counts emoji as one character each`() {
        // 6 emoji = 12 UTF-16 units but 6 characters.
        assertNull(Validators.validatePassword("😀".repeat(6)))
        assertEquals(ValidationError.PASSWORD_TOO_SHORT, Validators.validatePassword("😀".repeat(5)))
    }

    @Test
    fun `password is not trimmed`() {
        assertNull(Validators.validatePassword(" abc12 "))
    }

    // Phone

    @Test
    fun `phone normalization drops spaces and dashes`() {
        assertEquals("081234567890", Validators.normalizePhone(" 0812-3456 7890 "))
        assertEquals("+6281234567890", Validators.normalizePhone("+62 812-3456-7890"))
    }

    @Test
    fun `empty phone is rejected as empty`() {
        assertEquals(ValidationError.PHONE_EMPTY, Validators.validatePhone(Validators.normalizePhone("  - ")))
    }

    @Test
    fun `phone digit count boundaries`() {
        assertEquals(ValidationError.PHONE_TOO_SHORT, Validators.validatePhone("123456789"))
        assertNull(Validators.validatePhone("1234567890"))
        assertNull(Validators.validatePhone("123456789012345"))
        assertEquals(ValidationError.PHONE_TOO_LONG, Validators.validatePhone("1234567890123456"))
    }

    @Test
    fun `leading plus is allowed and not counted as a digit`() {
        assertNull(Validators.validatePhone("+6281234567"))
        assertEquals(ValidationError.PHONE_TOO_SHORT, Validators.validatePhone("+123456789"))
    }

    @Test
    fun `phone rejects letters and misplaced plus`() {
        listOf("0812abc4567", "0812+34567890", "++6281234567", "(0812)3456789").forEach {
            assertEquals(it, ValidationError.PHONE_FORMAT, Validators.validatePhone(it))
        }
    }

    // Whole form

    @Test
    fun `registration reports the first invalid field in screen order`() {
        assertEquals(ValidationError.USERNAME_EMPTY, Validators.validateRegistration("", "", ""))
        assertEquals(ValidationError.PASSWORD_EMPTY, Validators.validateRegistration("budi", "", ""))
        assertEquals(ValidationError.PHONE_EMPTY, Validators.validateRegistration("budi", "secret1", ""))
        assertNull(Validators.validateRegistration("budi", "secret1", "081234567890"))
    }

    // Login

    @Test
    fun `login only checks for empty fields`() {
        assertEquals(ValidationError.USERNAME_EMPTY, Validators.validateLogin("", "x"))
        assertEquals(ValidationError.PASSWORD_EMPTY, Validators.validateLogin("budi", ""))
        // Format rules from Register do not apply: these reach the generic credentials check instead.
        assertNull(Validators.validateLogin("b!", "1"))
        assertNull(Validators.validateLogin("budi", "   "))
    }
}
