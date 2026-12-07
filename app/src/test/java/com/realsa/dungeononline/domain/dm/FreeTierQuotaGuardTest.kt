package com.realsa.dungeononline.domain.dm

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FreeTierQuotaGuardTest {
    @Test
    fun offlineOrMissingKeyFallsBackToLocal() {
        val guard = FreeTierQuotaGuard(QuotaPolicy(2, 5)) { 1_000L }
        assertTrue(guard.tryAcquire(hasApiKey = true, isOnline = false) is QuotaDecision.FallbackToLocal)
        assertTrue(guard.tryAcquire(hasApiKey = false, isOnline = true) is QuotaDecision.FallbackToLocal)
    }

    @Test
    fun enforcesMinuteAndDailyCapsThenResetsAfter24Hours() {
        var now = 1_000L
        val guard = FreeTierQuotaGuard(QuotaPolicy(maxRequestsPerMinute = 2, maxRequestsPerDay = 3)) { now }

        assertTrue(guard.tryAcquire(true, true) is QuotaDecision.Allowed)
        now += 10_000L
        assertTrue(guard.tryAcquire(true, true) is QuotaDecision.Allowed)
        now += 10_000L
        assertTrue(guard.tryAcquire(true, true) is QuotaDecision.FallbackToLocal)

        now += 61_000L
        assertTrue(guard.tryAcquire(true, true) is QuotaDecision.Allowed)
        assertEquals(0, guard.remainingToday())

        now += 86_400_001L
        assertEquals(3, guard.remainingToday())
    }
}
