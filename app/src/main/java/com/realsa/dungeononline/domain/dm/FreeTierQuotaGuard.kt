package com.realsa.dungeononline.domain.dm

sealed class QuotaDecision {
    data object Allowed : QuotaDecision()
    data class FallbackToLocal(val reason: String) : QuotaDecision()
}

class FreeTierQuotaGuard(
    private val policy: QuotaPolicy = QuotaPolicy(),
    private val clock: () -> Long = { System.currentTimeMillis() }
) {
    private val timestamps = ArrayDeque<Long>()

    fun tryAcquire(hasApiKey: Boolean, isOnline: Boolean): QuotaDecision {
        if (!isOnline) {
            return QuotaDecision.FallbackToLocal("Perangkat luring; memakai DM Lokal ($0).")
        }
        if (!hasApiKey) {
            return QuotaDecision.FallbackToLocal("Kunci API belum diisi; memakai DM Lokal ($0).")
        }
        val now = clock()
        pruneExpired(now)
        if (timestamps.size >= policy.maxRequestsPerDay) {
            return QuotaDecision.FallbackToLocal("Batas harian (${policy.maxRequestsPerDay}/hari) tercapai; memakai DM Lokal.")
        }
        val lastMinuteCount = timestamps.count { now - it < 60_000L }
        if (lastMinuteCount >= policy.maxRequestsPerMinute) {
            return QuotaDecision.FallbackToLocal("Batas per menit (${policy.maxRequestsPerMinute}/menit) tercapai; memakai DM Lokal.")
        }
        timestamps.addLast(now)
        return QuotaDecision.Allowed
    }

    fun remainingToday(): Int {
        pruneExpired(clock())
        return (policy.maxRequestsPerDay - timestamps.size).coerceAtLeast(0)
    }

    private fun pruneExpired(now: Long) {
        val dayMs = 86_400_000L
        while (timestamps.isNotEmpty() && now - timestamps.first() >= dayMs) {
            timestamps.removeFirst()
        }
    }
}
