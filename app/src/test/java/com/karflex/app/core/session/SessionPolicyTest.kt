package com.karflex.app.core.session

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionPolicyTest {
    private val day = 24 * 60 * 60 * 1000L
    private val created = 1_000_000_000L

    private fun session(lastActive: Long = created) = SessionData(userId = 7, createdAtMillis = created, lastActiveAtMillis = lastActive)

    @Test
    fun `fresh session is valid`() {
        assertTrue(SessionPolicy.isValid(session(), created))
        assertTrue(SessionPolicy.isValid(session(), created + 1))
    }

    @Test
    fun `idle limit is exactly three days`() {
        assertTrue(SessionPolicy.isValid(session(), created + 3 * day))
        assertFalse(SessionPolicy.isValid(session(), created + 3 * day + 1))
    }

    @Test
    fun `activity pushes the idle limit forward`() {
        val active = session(lastActive = created + 2 * day)
        assertTrue(SessionPolicy.isValid(active, created + 5 * day))
    }

    @Test
    fun `absolute limit is exactly seven days even when active`() {
        val active = session(lastActive = created + 6 * day)
        assertTrue(SessionPolicy.isValid(active, created + 7 * day))
        assertFalse(SessionPolicy.isValid(active, created + 7 * day + 1))
    }

    @Test
    fun `clock moved back before last activity invalidates the session`() {
        val active = session(lastActive = created + day)
        assertFalse(SessionPolicy.isValid(active, created + day - 1))
    }

    @Test
    fun `corrupted values are rejected`() {
        assertFalse(SessionPolicy.isValid(SessionData(0, created, created), created))
        assertFalse(SessionPolicy.isValid(SessionData(-1, created, created), created))
        assertFalse(SessionPolicy.isValid(SessionData(7, created, created - 1), created))
    }
}
