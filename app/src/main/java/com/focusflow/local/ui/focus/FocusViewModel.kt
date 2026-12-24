/*
 * File: app/src/main/java/com/focusflow/local/ui/focus/FocusViewModel.kt
 * Purpose: Owns Focus tab state and delegates timer/database actions to TimerManager and AppDao.
 * Called by: MainActivity and FocusScreen.
 * What can break it: Running blocking DB work on the main thread violates Rule 13;
 * all DAO calls stay inside suspend functions on viewModelScope.
 */
package com.focusflow.local.ui.focus

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.focusflow.local.blocking.StrictModeHelper
import com.focusflow.local.core.Constants
import com.focusflow.local.data.ActiveTimerState
import com.focusflow.local.data.AppDao
import com.focusflow.local.data.Prefs
import com.focusflow.local.focus.SoundService
import com.focusflow.local.focus.StreakCalculator
import com.focusflow.local.focus.TimerManager
import com.focusflow.local.focus.TimerNotifications
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FocusViewModel(
    private val appContext: Context,
    private val timerManager: TimerManager,
    private val dao: AppDao,
    private val notifications: TimerNotifications,
    private val prefs: Prefs
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        FocusUiState(
            selectedSound = prefs.getSelectedSound(),
            selectedThemeId = prefs.getSelectedThemeId()
        )
    )
    val uiState: StateFlow<FocusUiState> = _uiState.asStateFlow()

    private var tickJob: Job? = null
    private var emergencyCountdownJob: Job? = null

    init {
        observeSessions()
        observeStreak()
        restoreActiveTimer()
    }

    fun selectMode(mode: String) {
        if (_uiState.value.isRunning) {
            return
        }
        val defaultMinutes = when (mode) {
            Prefs.MODE_POMODORO -> Constants.POMODORO_FOCUS_MINUTES
            else -> _uiState.value.selectedMinutes
        }
        val displayMs = if (mode == Prefs.MODE_STOPWATCH) {
            0L
        } else {
            defaultMinutes * Constants.MILLIS_PER_MINUTE
        }
        _uiState.update { state ->
            state.copy(
                selectedMode = mode,
                selectedMinutes = defaultMinutes,
                customMinutesError = false,
                displayTimeMs = displayMs
            )
        }
    }

    fun selectPresetMinutes(minutes: Int) {
        if (_uiState.value.isRunning) {
            return
        }
        _uiState.update { state ->
            state.copy(
                selectedMinutes = minutes,
                customMinutesText = "",
                customMinutesError = false,
                displayTimeMs = minutes * Constants.MILLIS_PER_MINUTE
            )
        }
    }

    fun updateCustomMinutes(input: String) {
        if (_uiState.value.isRunning) {
            return
        }
        val digitsOnly = input.filter { it.isDigit() }
        val parsed = digitsOnly.toIntOrNull()
        val isValid = parsed != null &&
            parsed in Constants.FOCUS_MIN_DURATION_MINUTES..Constants.FOCUS_MAX_DURATION_MINUTES

        _uiState.update { state ->
            state.copy(
                customMinutesText = digitsOnly,
                customMinutesError = digitsOnly.isNotEmpty() && !isValid,
                selectedMinutes = if (isValid && parsed != null) parsed else state.selectedMinutes,
                displayTimeMs = if (isValid && parsed != null) {
                    parsed * Constants.MILLIS_PER_MINUTE
                } else {
                    state.displayTimeMs
                }
            )
        }
    }

    fun updateTag(input: String) {
        _uiState.update { it.copy(tagText = input) }
    }

    fun selectSound(soundType: String) {
        prefs.setSelectedSound(soundType)
        _uiState.update { it.copy(selectedSound = soundType) }
        if (_uiState.value.isRunning && !_uiState.value.isPaused) {
            SoundService.start(appContext, soundType)
        }
    }

    fun selectTheme(themeId: String) {
        prefs.setSelectedThemeId(themeId)
        _uiState.update { it.copy(selectedThemeId = themeId) }
    }

    fun toggleStrictModeSelection() {
        if (_uiState.value.isRunning) {
            return
        }
        _uiState.update { it.copy(strictModeSelected = !it.strictModeSelected) }
    }

    fun requestStartSession() {
        val current = _uiState.value
        if (current.customMinutesError) {
            return
        }
        if (current.strictModeSelected && current.selectedMode != Prefs.MODE_STOPWATCH) {
            _uiState.update { it.copy(showStrictConfirmDialog = true) }
        } else {
            startSession(isStrict = false)
        }
    }

    fun dismissStrictConfirmDialog() {
        _uiState.update { it.copy(showStrictConfirmDialog = false) }
    }

    fun confirmStartStrictSession() {
        _uiState.update { it.copy(showStrictConfirmDialog = false) }
        startSession(isStrict = true)
    }

    fun startSession(isStrict: Boolean = false) {
        val current = _uiState.value
        if (current.customMinutesError) {
            return
        }
        val missingNotifPermission = !notifications.hasNotificationPermission()

        if (current.selectedMode == Prefs.MODE_STOPWATCH) {
            val started = timerManager.startStopwatch(current.tagText)
            applyActiveTimer(started, usedExactAlarm = true, missingNotifPermission = missingNotifPermission)
        } else {
            val durationMinutes = when (current.selectedMode) {
                Prefs.MODE_POMODORO -> Constants.POMODORO_FOCUS_MINUTES
                else -> current.selectedMinutes
            }
            val result = timerManager.startCountdown(
                mode = current.selectedMode,
                phase = Prefs.PHASE_FOCUS,
                tag = current.tagText,
                durationMinutes = durationMinutes,
                pomodoroCycle = 1,
                isStrict = isStrict
            )
            applyActiveTimer(
                state = result.state,
                usedExactAlarm = result.usedExactAlarm,
                missingNotifPermission = missingNotifPermission
            )
        }
        startTickLoop()
        SoundService.start(appContext, _uiState.value.selectedSound)
    }

    fun pauseSession() {
        val updated = timerManager.pause() ?: return
        tickJob?.cancel()
        SoundService.stop(appContext)
        _uiState.update { state ->
            state.copy(
                isPaused = true,
                displayTimeMs = displayMsFor(updated)
            )
        }
    }

    fun resumeSession() {
        val result = timerManager.resume() ?: return
        _uiState.update { state ->
            state.copy(
                isPaused = false,
                showExactAlarmFallbackNote = !result.usedExactAlarm,
                displayTimeMs = displayMsFor(result.state)
            )
        }
        startTickLoop()
        SoundService.start(appContext, _uiState.value.selectedSound)
    }

    fun stopSession() {
        if (_uiState.value.isStrictActive) {
            openEmergencyExitDialog()
            return
        }
        tickJob?.cancel()
        viewModelScope.launch {
            timerManager.stopActiveSession()
            resetToIdle()
        }
    }

    fun openEmergencyExitDialog() {
        emergencyCountdownJob?.cancel()
        _uiState.update {
            it.copy(
                showEmergencyExitDialog = true,
                emergencyExitInput = "",
                emergencyExitSentenceMatched = false,
                emergencyExitRemainingSeconds = Constants.STRICT_EMERGENCY_WAIT_SECONDS
            )
        }
    }

    fun dismissEmergencyExitDialog() {
        emergencyCountdownJob?.cancel()
        _uiState.update {
            it.copy(
                showEmergencyExitDialog = false,
                emergencyExitInput = "",
                emergencyExitSentenceMatched = false,
                emergencyExitRemainingSeconds = Constants.STRICT_EMERGENCY_WAIT_SECONDS
            )
        }
    }

    fun updateEmergencyExitInput(input: String) {
        val matched = StrictModeHelper.isEmergencySentenceMatching(input)
        val wasMatched = _uiState.value.emergencyExitSentenceMatched
        _uiState.update { it.copy(emergencyExitInput = input, emergencyExitSentenceMatched = matched) }

        if (matched && !wasMatched) {
            startEmergencyCountdown()
        } else if (!matched && wasMatched) {
            emergencyCountdownJob?.cancel()
            _uiState.update {
                it.copy(emergencyExitRemainingSeconds = Constants.STRICT_EMERGENCY_WAIT_SECONDS)
            }
        }
    }

    fun confirmEmergencyExit() {
        val state = _uiState.value
        if (!state.emergencyExitSentenceMatched || state.emergencyExitRemainingSeconds > 0) {
            return
        }
        emergencyCountdownJob?.cancel()
        tickJob?.cancel()
        viewModelScope.launch {
            timerManager.emergencyExitStrictSession()
            dismissEmergencyExitDialog()
            resetToIdle()
        }
    }

    private fun startEmergencyCountdown() {
        emergencyCountdownJob?.cancel()
        _uiState.update {
            it.copy(emergencyExitRemainingSeconds = Constants.STRICT_EMERGENCY_WAIT_SECONDS)
        }
        emergencyCountdownJob = viewModelScope.launch {
            var remaining = Constants.STRICT_EMERGENCY_WAIT_SECONDS
            while (remaining > 0) {
                delay(Constants.MILLIS_PER_SECOND)
                remaining -= 1
                _uiState.update { it.copy(emergencyExitRemainingSeconds = remaining) }
            }
        }
    }

    private fun restoreActiveTimer() {
        viewModelScope.launch {
            val completed = timerManager.completeIfExpired()
            if (completed) {
                resetToIdle()
                return@launch
            }
            val active = timerManager.readActiveTimer() ?: return@launch
            applyActiveTimer(
                state = active,
                usedExactAlarm = true,
                missingNotifPermission = !notifications.hasNotificationPermission()
            )
            if (!active.isPaused) {
                startTickLoop()
            }
        }
    }

    private fun startTickLoop() {
        tickJob?.cancel()
        tickJob = viewModelScope.launch {
            while (true) {
                val active = timerManager.readActiveTimer()
                if (active == null) {
                    resetToIdle()
                    break
                }
                if (active.mode != Prefs.MODE_STOPWATCH && !active.isPaused) {
                    val remainingMs = timerManager.computeRemainingMs(active)
                    if (remainingMs <= 0L) {
                        val completedMode = active.mode
                        val completedPhase = active.phase
                        val completedCycle = active.pomodoroCycle
                        val completedTag = active.tag
                        timerManager.completeIfExpired()
                        handleCountdownFinished(completedMode, completedPhase, completedCycle, completedTag)
                        break
                    }
                    _uiState.update { it.copy(displayTimeMs = remainingMs) }
                } else if (active.mode == Prefs.MODE_STOPWATCH && !active.isPaused) {
                    _uiState.update {
                        it.copy(displayTimeMs = timerManager.computeStopwatchElapsedMs(active))
                    }
                }
                delay(Constants.TIMER_UI_TICK_INTERVAL_MS)
            }
        }
    }

    private fun handleCountdownFinished(
        mode: String,
        finishedPhase: String,
        finishedCycle: Int,
        tag: String
    ) {
        if (mode != Prefs.MODE_POMODORO) {
            resetToIdle()
            return
        }

        val (nextPhase, nextDurationMinutes, nextCycle) = if (finishedPhase == Prefs.PHASE_FOCUS) {
            val isLongBreak = finishedCycle >= Constants.POMODORO_CYCLES_BEFORE_LONG_BREAK
            if (isLongBreak) {
                Triple(Prefs.PHASE_LONG_BREAK, Constants.POMODORO_LONG_BREAK_MINUTES, 1)
            } else {
                Triple(Prefs.PHASE_SHORT_BREAK, Constants.POMODORO_SHORT_BREAK_MINUTES, finishedCycle)
            }
        } else {
            Triple(Prefs.PHASE_FOCUS, Constants.POMODORO_FOCUS_MINUTES, finishedCycle + 1)
        }

        val next = timerManager.startCountdown(
            mode = Prefs.MODE_POMODORO,
            phase = nextPhase,
            tag = tag,
            durationMinutes = nextDurationMinutes,
            pomodoroCycle = nextCycle
        )
        applyActiveTimer(
            state = next.state,
            usedExactAlarm = next.usedExactAlarm,
            missingNotifPermission = !notifications.hasNotificationPermission()
        )
        startTickLoop()
    }

    private fun applyActiveTimer(
        state: ActiveTimerState,
        usedExactAlarm: Boolean,
        missingNotifPermission: Boolean
    ) {
        _uiState.update { current ->
            current.copy(
                selectedMode = state.mode,
                tagText = state.tag,
                isRunning = true,
                isPaused = state.isPaused,
                isStrictActive = state.wasStrict,
                activePhase = state.phase,
                pomodoroCycle = state.pomodoroCycle,
                displayTimeMs = displayMsFor(state),
                showExactAlarmFallbackNote = !usedExactAlarm,
                showNotificationPermissionNote = missingNotifPermission
            )
        }
    }

    private fun displayMsFor(state: ActiveTimerState): Long {
        return if (state.mode == Prefs.MODE_STOPWATCH) {
            timerManager.computeStopwatchElapsedMs(state)
        } else {
            timerManager.computeRemainingMs(state)
        }
    }

    private fun resetToIdle() {
        _uiState.update { state ->
            val idleMs = if (state.selectedMode == Prefs.MODE_STOPWATCH) {
                0L
            } else {
                state.selectedMinutes * Constants.MILLIS_PER_MINUTE
            }
            state.copy(
                isRunning = false,
                isPaused = false,
                isStrictActive = false,
                activePhase = Prefs.PHASE_FOCUS,
                pomodoroCycle = 1,
                displayTimeMs = idleMs,
                showExactAlarmFallbackNote = false
            )
        }
    }

    private fun observeSessions() {
        viewModelScope.launch {
            dao.observeRecentSessions(Constants.RECENT_SESSIONS_LIMIT).collect { sessions ->
                _uiState.update { it.copy(recentSessions = sessions) }
            }
        }
    }

    private fun observeStreak() {
        viewModelScope.launch {
            dao.observeCompletedSessions().collect { completed ->
                val streak = StreakCalculator.calculateStreakDays(completed.map { it.endedAtMs })
                _uiState.update { it.copy(streakDays = streak) }
            }
        }
    }

    class Factory(
        private val appContext: Context,
        private val timerManager: TimerManager,
        private val dao: AppDao,
        private val notifications: TimerNotifications,
        private val prefs: Prefs
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FocusViewModel(appContext, timerManager, dao, notifications, prefs) as T
        }
    }
}
