/*
 * File: app/src/main/java/com/focusflow/local/focus/TimerManager.kt
 * Purpose: Manages starting, pausing, resuming, stopping, completing, and recovering focus sessions.
 * Called by: FocusFlowApp, FocusViewModel, and TimerAlarmReceiver.
 * What can break it: Alarm scheduling falls back to inexact alarms if SCHEDULE_EXACT_ALARM is denied;
 * Room insert uses OnConflictStrategy.IGNORE so each session is logged at most once.
 */
package com.focusflow.local.focus

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import android.util.Log
import com.focusflow.local.core.Constants
import com.focusflow.local.data.ActiveTimerState
import com.focusflow.local.data.AppDao
import com.focusflow.local.data.FocusSession
import com.focusflow.local.data.Prefs
import com.focusflow.local.data.SessionOutcome
import java.util.UUID

data class StartTimerResult(
    val state: ActiveTimerState,
    val usedExactAlarm: Boolean
)

class TimerManager(
    private val context: Context,
    private val prefs: Prefs,
    private val dao: AppDao,
    private val notifications: TimerNotifications
) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager

    fun readActiveTimer(): ActiveTimerState? = prefs.readActiveTimer()

    fun startCountdown(
        mode: String,
        phase: String,
        tag: String,
        durationMinutes: Int,
        pomodoroCycle: Int = 1,
        isStrict: Boolean = false
    ): StartTimerResult {
        val safeMinutes = durationMinutes.coerceIn(
            Constants.FOCUS_MIN_DURATION_MINUTES,
            Constants.FOCUS_MAX_DURATION_MINUTES
        )
        val durationMs = safeMinutes * Constants.MILLIS_PER_MINUTE
        val nowWallMs = System.currentTimeMillis()
        val nowElapsedMs = SystemClock.elapsedRealtime()
        val cleanTag = tag.trim().ifEmpty { Constants.DEFAULT_SESSION_TAG }

        val state = ActiveTimerState(
            sessionId = UUID.randomUUID().toString(),
            mode = mode,
            phase = phase,
            tag = cleanTag,
            plannedMinutes = safeMinutes,
            startedAtWallMs = nowWallMs,
            startedAtElapsedMs = nowElapsedMs,
            endTimeWallMs = nowWallMs + durationMs,
            endTimeElapsedMs = nowElapsedMs + durationMs,
            isPaused = false,
            pausedRemainingMs = 0L,
            elapsedBeforePauseMs = 0L,
            pomodoroCycle = pomodoroCycle,
            wasStrict = isStrict
        )

        prefs.saveActiveTimer(state)
        val usedExactAlarm = scheduleCompletionAlarm(state.endTimeWallMs, state.endTimeElapsedMs)
        notifications.showRunning(state.tag, state.plannedMinutes, isPaused = false)
        return StartTimerResult(state = state, usedExactAlarm = usedExactAlarm)
    }

    fun startStopwatch(tag: String): ActiveTimerState {
        val nowWallMs = System.currentTimeMillis()
        val nowElapsedMs = SystemClock.elapsedRealtime()
        val cleanTag = tag.trim().ifEmpty { Constants.DEFAULT_SESSION_TAG }

        val state = ActiveTimerState(
            sessionId = UUID.randomUUID().toString(),
            mode = Prefs.MODE_STOPWATCH,
            phase = Prefs.PHASE_FOCUS,
            tag = cleanTag,
            plannedMinutes = 0,
            startedAtWallMs = nowWallMs,
            startedAtElapsedMs = nowElapsedMs,
            endTimeWallMs = 0L,
            endTimeElapsedMs = 0L,
            isPaused = false,
            pausedRemainingMs = 0L,
            elapsedBeforePauseMs = 0L,
            pomodoroCycle = 1,
            wasStrict = false
        )
        prefs.saveActiveTimer(state)
        notifications.showRunning(state.tag, 0, isPaused = false)
        return state
    }

    fun pause(): ActiveTimerState? {
        val active = prefs.readActiveTimer() ?: return null
        if (active.isPaused || active.wasStrict) {
            return active
        }
        cancelCompletionAlarm()
        val nowElapsedMs = SystemClock.elapsedRealtime()
        val updated = if (active.mode == Prefs.MODE_STOPWATCH) {
            val totalElapsedMs = active.elapsedBeforePauseMs + (nowElapsedMs - active.startedAtElapsedMs).coerceAtLeast(0L)
            active.copy(isPaused = true, elapsedBeforePauseMs = totalElapsedMs)
        } else {
            val remainingMs = computeRemainingMs(active)
            active.copy(isPaused = true, pausedRemainingMs = remainingMs)
        }
        prefs.saveActiveTimer(updated)
        notifications.showRunning(updated.tag, updated.plannedMinutes, isPaused = true)
        return updated
    }

    fun resume(): StartTimerResult? {
        val active = prefs.readActiveTimer() ?: return null
        if (!active.isPaused) {
            return StartTimerResult(active, usedExactAlarm = true)
        }
        val nowWallMs = System.currentTimeMillis()
        val nowElapsedMs = SystemClock.elapsedRealtime()

        val updated = if (active.mode == Prefs.MODE_STOPWATCH) {
            active.copy(
                isPaused = false,
                startedAtElapsedMs = nowElapsedMs
            )
        } else {
            active.copy(
                isPaused = false,
                endTimeWallMs = nowWallMs + active.pausedRemainingMs,
                endTimeElapsedMs = nowElapsedMs + active.pausedRemainingMs,
                pausedRemainingMs = 0L
            )
        }

        prefs.saveActiveTimer(updated)
        val usedExact = if (updated.mode == Prefs.MODE_STOPWATCH) {
            true
        } else {
            scheduleCompletionAlarm(updated.endTimeWallMs, updated.endTimeElapsedMs)
        }
        notifications.showRunning(updated.tag, updated.plannedMinutes, isPaused = false)
        return StartTimerResult(state = updated, usedExactAlarm = usedExact)
    }

    /**
     * Uses elapsedRealtime() while in the same boot session so changing the wall clock
     * cannot finish a session early. After a reboot, elapsedRealtime resets, so we fall
     * back to the saved wall-clock endTimeWallMs.
     */
    fun computeRemainingMs(state: ActiveTimerState): Long {
        if (state.isPaused) {
            return state.pausedRemainingMs.coerceAtLeast(0L)
        }
        val nowElapsedMs = SystemClock.elapsedRealtime()
        val sameBootSession = nowElapsedMs >= state.startedAtElapsedMs && state.endTimeElapsedMs > 0L
        return if (sameBootSession) {
            (state.endTimeElapsedMs - nowElapsedMs).coerceAtLeast(0L)
        } else {
            (state.endTimeWallMs - System.currentTimeMillis()).coerceAtLeast(0L)
        }
    }

    fun computeStopwatchElapsedMs(state: ActiveTimerState): Long {
        if (state.isPaused) {
            return state.elapsedBeforePauseMs.coerceAtLeast(0L)
        }
        val nowElapsedMs = SystemClock.elapsedRealtime()
        val sameBootSession = nowElapsedMs >= state.startedAtElapsedMs
        val currentLegMs = if (sameBootSession) {
            (nowElapsedMs - state.startedAtElapsedMs).coerceAtLeast(0L)
        } else {
            (System.currentTimeMillis() - state.startedAtWallMs).coerceAtLeast(0L)
        }
        return state.elapsedBeforePauseMs + currentLegMs
    }

    suspend fun completeIfExpired(): Boolean {
        val active = prefs.readActiveTimer() ?: return false
        if (active.mode == Prefs.MODE_STOPWATCH || active.isPaused) {
            return false
        }
        if (computeRemainingMs(active) > 0L) {
            return false
        }
        finishSession(active, SessionOutcome.COMPLETED)
        return true
    }

    suspend fun stopActiveSession(): Boolean {
        val active = prefs.readActiveTimer() ?: return false
        if (active.wasStrict) {
            // Strict Mode sessions can only exit early via emergencyExitStrictSession().
            return false
        }
        val outcome = if (active.mode == Prefs.MODE_STOPWATCH) {
            SessionOutcome.COMPLETED
        } else {
            SessionOutcome.CANCELLED
        }
        finishSession(active, outcome)
        return true
    }

    suspend fun emergencyExitStrictSession(): Boolean {
        val active = prefs.readActiveTimer() ?: return false
        finishSession(active, SessionOutcome.EMERGENCY_EXIT)
        return true
    }

    suspend fun recoverAfterReboot() {
        val active = prefs.readActiveTimer() ?: return
        if (active.mode == Prefs.MODE_STOPWATCH || active.isPaused) {
            return
        }
        val remainingMs = (active.endTimeWallMs - System.currentTimeMillis()).coerceAtLeast(0L)
        if (remainingMs <= 0L) {
            finishSession(active, SessionOutcome.COMPLETED)
            return
        }
        // Re-anchor elapsedRealtime to the new boot session using the surviving wall-clock end time.
        val nowElapsedMs = SystemClock.elapsedRealtime()
        val reanchored = active.copy(
            startedAtElapsedMs = nowElapsedMs,
            endTimeElapsedMs = nowElapsedMs + remainingMs
        )
        prefs.saveActiveTimer(reanchored)
        scheduleCompletionAlarm(reanchored.endTimeWallMs, reanchored.endTimeElapsedMs)
        notifications.showRunning(reanchored.tag, reanchored.plannedMinutes, isPaused = false)
    }

    private suspend fun finishSession(state: ActiveTimerState, outcome: String) {
        cancelCompletionAlarm()
        prefs.clearActiveTimer()
        SoundService.stop(context)

        val endedAtMs = System.currentTimeMillis()
        val actualMs = if (state.mode == Prefs.MODE_STOPWATCH) {
            computeStopwatchElapsedMs(state)
        } else {
            (endedAtMs - state.startedAtWallMs).coerceAtLeast(0L)
        }
        val actualMinutes = (actualMs / Constants.MILLIS_PER_MINUTE).toInt()

        // Only log focus phases into the database; breaks simply advance cleanly.
        if (state.phase == Prefs.PHASE_FOCUS) {
            val session = FocusSession(
                id = state.sessionId,
                tag = state.tag,
                plannedMinutes = state.plannedMinutes,
                actualMinutes = actualMinutes,
                startedAtMs = state.startedAtWallMs,
                endedAtMs = endedAtMs,
                wasStrict = state.wasStrict,
                outcome = outcome
            )
            dao.insertSessionIfMissing(session)
        }

        if (outcome == SessionOutcome.COMPLETED) {
            notifications.showCompleted(state.tag, actualMinutes)
        } else {
            notifications.cancelRunning()
        }
    }

    private fun scheduleCompletionAlarm(endTimeWallMs: Long, endTimeElapsedMs: Long): Boolean {
        val manager = alarmManager ?: return false
        val pendingIntent = createAlarmPendingIntent()
        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            manager.canScheduleExactAlarms()
        } else {
            true
        }

        return try {
            if (canExact) {
                manager.setExactAndAllowWhileIdle(
                    AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    endTimeElapsedMs,
                    pendingIntent
                )
                true
            } else {
                manager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    endTimeWallMs,
                    pendingIntent
                )
                false
            }
        } catch (exception: SecurityException) {
            Log.w(TAG, "Exact alarm denied; falling back to inexact alarm", exception)
            manager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                endTimeWallMs,
                pendingIntent
            )
            false
        }
    }

    private fun cancelCompletionAlarm() {
        alarmManager?.cancel(createAlarmPendingIntent())
    }

    private fun createAlarmPendingIntent(): PendingIntent {
        val intent = Intent(context, TimerAlarmReceiver::class.java).apply {
            action = Constants.ACTION_TIMER_FINISHED
        }
        return PendingIntent.getBroadcast(
            context,
            Constants.TIMER_ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        private const val TAG = "TimerManager"
    }
}
