/*
 * File: app/src/main/java/com/focusflow/local/ui/focus/FocusUiState.kt
 * Purpose: Holds the immutable UI state rendered by FocusScreen.
 * Called by: FocusViewModel and FocusScreen.
 * What can break it: Keeping mutable fields here would stop Compose from redrawing reliably.
 */
package com.focusflow.local.ui.focus

import com.focusflow.local.core.Constants
import com.focusflow.local.data.FocusSession
import com.focusflow.local.data.Prefs

data class FocusUiState(
    val selectedMode: String = Prefs.MODE_TIMER,
    val selectedMinutes: Int = Constants.FOCUS_PRESET_SHORT_MINUTES,
    val customMinutesText: String = "",
    val customMinutesError: Boolean = false,
    val tagText: String = Constants.DEFAULT_SESSION_TAG,
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val strictModeSelected: Boolean = false,
    val isStrictActive: Boolean = false,
    val showStrictConfirmDialog: Boolean = false,
    val showEmergencyExitDialog: Boolean = false,
    val emergencyExitInput: String = "",
    val emergencyExitSentenceMatched: Boolean = false,
    val emergencyExitRemainingSeconds: Int = Constants.STRICT_EMERGENCY_WAIT_SECONDS,
    val activePhase: String = Prefs.PHASE_FOCUS,
    val pomodoroCycle: Int = 1,
    val displayTimeMs: Long = Constants.FOCUS_PRESET_SHORT_MINUTES * Constants.MILLIS_PER_MINUTE,
    val streakDays: Int = 0,
    val recentSessions: List<FocusSession> = emptyList(),
    val showExactAlarmFallbackNote: Boolean = false,
    val showNotificationPermissionNote: Boolean = false,
    val selectedSound: String = Constants.SOUND_OFF,
    val selectedThemeId: String = Constants.THEME_MIDNIGHT
)
