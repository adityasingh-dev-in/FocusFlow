/*
 * File: app/src/test/java/com/focusflow/local/focus/StreakCalculatorTest.kt
 * Purpose: Unit tests StreakCalculator for consecutive day logic and edge cases.
 * Called by: ./gradlew testDebugUnitTest.
 * What can break it: Changing timezone or "today does not break streak" rules in StreakCalculator.
 */
package com.focusflow.local.focus

import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Test

class StreakCalculatorTest {

    private val zone = ZoneOffset.UTC
    private val today = LocalDate.of(2026, 12, 24)

    private fun epochMs(date: LocalDate, hour: Int = 12): Long {
        return date.atTime(hour, 0).toInstant(zone).toEpochMilli()
    }

    @Test
    fun emptySessionsReturnsZero() {
        assertEquals(0, StreakCalculator.calculateStreakDays(emptyList(), today, zone))
    }

    @Test
    fun todayAndPreviousTwoDaysReturnsThree() {
        val times = listOf(
            epochMs(today),
            epochMs(today.minusDays(1)),
            epochMs(today.minusDays(2))
        )
        assertEquals(3, StreakCalculator.calculateStreakDays(times, today, zone))
    }

    @Test
    fun todayMissingDoesNotBreakYesterdayStreak() {
        val times = listOf(
            epochMs(today.minusDays(1)),
            epochMs(today.minusDays(2))
        )
        assertEquals(2, StreakCalculator.calculateStreakDays(times, today, zone))
    }

    @Test
    fun gapBeforeYesterdayBreaksStreak() {
        val times = listOf(
            epochMs(today),
            epochMs(today.minusDays(2)),
            epochMs(today.minusDays(3))
        )
        assertEquals(1, StreakCalculator.calculateStreakDays(times, today, zone))
    }

    @Test
    fun multipleSessionsOnSameDayCountOnce() {
        val times = listOf(
            epochMs(today, 9),
            epochMs(today, 14),
            epochMs(today.minusDays(1), 20)
        )
        assertEquals(2, StreakCalculator.calculateStreakDays(times, today, zone))
    }

    @Test
    fun onlyOldSessionsReturnsZero() {
        val times = listOf(epochMs(today.minusDays(2)))
        assertEquals(0, StreakCalculator.calculateStreakDays(times, today, zone))
    }
}
