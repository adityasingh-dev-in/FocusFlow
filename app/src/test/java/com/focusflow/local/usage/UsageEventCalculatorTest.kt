/*
 * File: app/src/test/java/com/focusflow/local/usage/UsageEventCalculatorTest.kt
 * Purpose: Unit tests UsageEventCalculator for resume/pause pairing and midnight boundaries.
 * Called by: ./gradlew testDebugUnitTest.
 * What can break it: Changing midnight clamping or unmatched resume handling in UsageEventCalculator.
 */
package com.focusflow.local.usage

import org.junit.Assert.assertEquals
import org.junit.Test

class UsageEventCalculatorTest {

    private val startOfDayMs = 1_000_000L
    private val oneMinuteMs = 60_000L

    @Test
    fun emptyEventsReturnsEmptyMap() {
        val result = UsageEventCalculator.calculateUsedMsByPackage(
            events = emptyList(),
            startOfDayMs = startOfDayMs,
            nowMs = startOfDayMs + 10 * oneMinuteMs
        )
        assertEquals(emptyMap<String, Long>(), result)
    }

    @Test
    fun pairsNormalResumeAndPauseEvents() {
        val events = listOf(
            UsageEventEntry("com.example.a", startOfDayMs + 1 * oneMinuteMs, isResumed = true),
            UsageEventEntry("com.example.a", startOfDayMs + 6 * oneMinuteMs, isResumed = false),
            UsageEventEntry("com.example.a", startOfDayMs + 10 * oneMinuteMs, isResumed = true),
            UsageEventEntry("com.example.a", startOfDayMs + 13 * oneMinuteMs, isResumed = false)
        )
        val result = UsageEventCalculator.calculateUsedMsByPackage(
            events = events,
            startOfDayMs = startOfDayMs,
            nowMs = startOfDayMs + 20 * oneMinuteMs
        )
        assertEquals(8 * oneMinuteMs, result["com.example.a"])
    }

    @Test
    fun clampsSessionCrossingMidnight() {
        val events = listOf(
            UsageEventEntry("com.example.night", startOfDayMs - 30 * oneMinuteMs, isResumed = true),
            UsageEventEntry("com.example.night", startOfDayMs + 15 * oneMinuteMs, isResumed = false)
        )
        val result = UsageEventCalculator.calculateUsedMsByPackage(
            events = events,
            startOfDayMs = startOfDayMs,
            nowMs = startOfDayMs + 20 * oneMinuteMs
        )
        assertEquals(15 * oneMinuteMs, result["com.example.night"])
    }

    @Test
    fun countsCurrentlyOpenAppUntilNow() {
        val events = listOf(
            UsageEventEntry("com.example.open", startOfDayMs + 5 * oneMinuteMs, isResumed = true)
        )
        val result = UsageEventCalculator.calculateUsedMsByPackage(
            events = events,
            startOfDayMs = startOfDayMs,
            nowMs = startOfDayMs + 12 * oneMinuteMs
        )
        assertEquals(7 * oneMinuteMs, result["com.example.open"])
    }

    @Test
    fun ignoresDuplicateResumesAndOrphanPauses() {
        val events = listOf(
            UsageEventEntry("com.example.dup", startOfDayMs + 1 * oneMinuteMs, isResumed = false),
            UsageEventEntry("com.example.dup", startOfDayMs + 2 * oneMinuteMs, isResumed = true),
            UsageEventEntry("com.example.dup", startOfDayMs + 4 * oneMinuteMs, isResumed = true),
            UsageEventEntry("com.example.dup", startOfDayMs + 7 * oneMinuteMs, isResumed = false)
        )
        val result = UsageEventCalculator.calculateUsedMsByPackage(
            events = events,
            startOfDayMs = startOfDayMs,
            nowMs = startOfDayMs + 10 * oneMinuteMs
        )
        assertEquals(5 * oneMinuteMs, result["com.example.dup"])
    }
}
