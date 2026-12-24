/*
 * File: app/src/main/java/com/focusflow/local/usage/UsageEventCalculator.kt
 * Purpose: Pure Kotlin calculator that pairs foreground resume/pause events into per-app durations.
 * Called by: UsageMonitor and UsageEventCalculatorTest.
 * What can break it: Passing unsorted events yields wrong durations; events are sorted by time first.
 */
package com.focusflow.local.usage

data class UsageEventEntry(
    val packageName: String,
    val timestampMs: Long,
    val isResumed: Boolean
)

object UsageEventCalculator {

    /**
     * Pairs resume and pause events for each package within [startOfDayMs, nowMs].
     * Any session that started before midnight is clamped to startOfDayMs so only
     * today's share is counted. An app still open at nowMs is counted up to nowMs.
     */
    fun calculateUsedMsByPackage(
        events: List<UsageEventEntry>,
        startOfDayMs: Long,
        nowMs: Long
    ): Map<String, Long> {
        if (events.isEmpty() || nowMs <= startOfDayMs) {
            return emptyMap()
        }

        val sortedEvents = events.sortedBy { it.timestampMs }
        val activeStartMsByPackage = mutableMapOf<String, Long>()
        val totalMsByPackage = mutableMapOf<String, Long>()

        for (event in sortedEvents) {
            if (event.timestampMs > nowMs) {
                break
            }
            if (event.isResumed) {
                // Keep the earliest unmatched resume timestamp if duplicates arrive.
                if (!activeStartMsByPackage.containsKey(event.packageName)) {
                    activeStartMsByPackage[event.packageName] = event.timestampMs
                }
            } else {
                val startedAtMs = activeStartMsByPackage.remove(event.packageName) ?: continue
                val clampedStartMs = maxOf(startedAtMs, startOfDayMs)
                val durationMs = (event.timestampMs - clampedStartMs).coerceAtLeast(0L)
                if (durationMs > 0L) {
                    totalMsByPackage[event.packageName] =
                        (totalMsByPackage[event.packageName] ?: 0L) + durationMs
                }
            }
        }

        // Count any app currently open in the foreground up to nowMs.
        for ((packageName, startedAtMs) in activeStartMsByPackage) {
            val clampedStartMs = maxOf(startedAtMs, startOfDayMs)
            val durationMs = (nowMs - clampedStartMs).coerceAtLeast(0L)
            if (durationMs > 0L) {
                totalMsByPackage[packageName] =
                    (totalMsByPackage[packageName] ?: 0L) + durationMs
            }
        }

        return totalMsByPackage
    }
}
