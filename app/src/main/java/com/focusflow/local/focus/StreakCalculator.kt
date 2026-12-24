/*
 * File: app/src/main/java/com/focusflow/local/focus/StreakCalculator.kt
 * Purpose: Pure Kotlin helper that computes consecutive study days from completed session dates.
 * Called by: FocusViewModel and StreakCalculatorTest.
 * What can break it: Passing future dates is ignored; today does not break a streak until the day ends.
 */
package com.focusflow.local.focus

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

object StreakCalculator {

    fun calculateStreakDays(
        completedEndTimesMs: List<Long>,
        today: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Int {
        if (completedEndTimesMs.isEmpty()) {
            return 0
        }
        val completedDates = completedEndTimesMs
            .map { timestampMs ->
                Instant.ofEpochMilli(timestampMs).atZone(zoneId).toLocalDate()
            }
            .filter { date -> !date.isAfter(today) }
            .toSet()

        if (completedDates.isEmpty()) {
            return 0
        }

        // Today does not break the streak if the user completed a session yesterday.
        var cursorDate = when {
            completedDates.contains(today) -> today
            completedDates.contains(today.minusDays(1)) -> today.minusDays(1)
            else -> return 0
        }

        var streakDays = 0
        while (completedDates.contains(cursorDate)) {
            streakDays += 1
            cursorDate = cursorDate.minusDays(1)
        }
        return streakDays
    }
}
