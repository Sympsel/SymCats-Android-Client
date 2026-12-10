package com.sympsel.symcats.data.local

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionValidityTest {
    @Test
    fun sessionIsUsableBeforeExpiry() {
        assertTrue(
            hasUsableSession(
                accessToken = "access-token",
                userId = "1",
                expiresAt = 2_000L,
                now = 1_000L
            )
        )
    }

    @Test
    fun expiredSessionIsNotUsable() {
        assertFalse(
            hasUsableSession(
                accessToken = "access-token",
                userId = "1",
                expiresAt = 1_000L,
                now = 1_000L
            )
        )
    }

    @Test
    fun sessionRequiresTokenAndUser() {
        assertFalse(
            hasUsableSession(
                accessToken = "",
                userId = "1",
                expiresAt = 2_000L,
                now = 1_000L
            )
        )
        assertFalse(
            hasUsableSession(
                accessToken = "access-token",
                userId = null,
                expiresAt = 2_000L,
                now = 1_000L
            )
        )
    }
}
