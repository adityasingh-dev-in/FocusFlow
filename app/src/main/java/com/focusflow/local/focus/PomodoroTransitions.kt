/*
 * File: app/src/main/java/com/focusflow/local/focus/PomodoroTransitions.kt
 * Purpose: Pure Kotlin helper computing the next Pomodoro phase and cycle duration.
 * Called by: FocusViewModel.
 * What can break it: Keeping this pure avoids cluttering FocusViewModel and makes cycles easy to change.
 */
package com.focusflow.local.focus

import com.focusflow.local.core.Constants
import com.focusflow.local.data.Prefs

data class NextPomodoroStep(
    val phase: String,
    val durationMinutes: Int,
    val cycle: Int
)

object PomodoroTransitions {

    fun nextStep(finishedPhase: String, finishedCycle: Int): NextPomodoroStep {
        return if (finishedPhase == Prefs.PHASE_FOCUS) {
            if (finishedCycle >= Constants.POMODORO_CYCLES_BEFORE_LONG_BREAK) {
                NextPomodoroStep(
                    phase = Prefs.PHASE_LONG_BREAK,
                    durationMinutes = Constants.POMODORO_LONG_BREAK_MINUTES,
                    cycle = 1
                )
            } else {
                NextPomodoroStep(
                    phase = Prefs.PHASE_SHORT_BREAK,
                    durationMinutes = Constants.POMODORO_SHORT_BREAK_MINUTES,
                    cycle = finishedCycle
                )
            }
        } else {
            NextPomodoroStep(
                phase = Prefs.PHASE_FOCUS,
                durationMinutes = Constants.POMODORO_FOCUS_MINUTES,
                cycle = finishedCycle + 1
            )
        }
    }
}
