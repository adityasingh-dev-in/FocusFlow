/*
 * File: app/src/main/java/com/focusflow/local/data/Prefs.kt
 * Purpose: Saves and loads active timer state in SharedPreferences so sessions survive app kills and reboots.
 * Called by: TimerManager, TimerAlarmReceiver, and FocusViewModel.
 * What can break it: Losing or corrupting endTimeWallMs prevents reboot recovery; readActiveTimer returns null safely.
 */
package com.focusflow.local.data

import android.content.Context
import com.focusflow.local.core.Constants

data class ActiveTimerState(
    val sessionId: String,
    val mode: String,
    val phase: String,
    val tag: String,
    val plannedMinutes: Int,
    val startedAtWallMs: Long,
    val startedAtElapsedMs: Long,
    val endTimeWallMs: Long,
    val endTimeElapsedMs: Long,
    val isPaused: Boolean,
    val pausedRemainingMs: Long,
    val elapsedBeforePauseMs: Long,
    val pomodoroCycle: Int,
    val wasStrict: Boolean
)

class Prefs(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        Constants.PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun saveActiveTimer(state: ActiveTimerState) {
        prefs.edit()
            .putBoolean(KEY_HAS_ACTIVE_TIMER, true)
            .putString(KEY_SESSION_ID, state.sessionId)
            .putString(KEY_MODE, state.mode)
            .putString(KEY_PHASE, state.phase)
            .putString(KEY_TAG, state.tag)
            .putInt(KEY_PLANNED_MINUTES, state.plannedMinutes)
            .putLong(KEY_STARTED_AT_WALL_MS, state.startedAtWallMs)
            .putLong(KEY_STARTED_AT_ELAPSED_MS, state.startedAtElapsedMs)
            .putLong(KEY_END_TIME_WALL_MS, state.endTimeWallMs)
            .putLong(KEY_END_TIME_ELAPSED_MS, state.endTimeElapsedMs)
            .putBoolean(KEY_IS_PAUSED, state.isPaused)
            .putLong(KEY_PAUSED_REMAINING_MS, state.pausedRemainingMs)
            .putLong(KEY_ELAPSED_BEFORE_PAUSE_MS, state.elapsedBeforePauseMs)
            .putInt(KEY_POMODORO_CYCLE, state.pomodoroCycle)
            .putBoolean(KEY_WAS_STRICT, state.wasStrict)
            .apply()
    }

    fun readActiveTimer(): ActiveTimerState? {
        if (!prefs.getBoolean(KEY_HAS_ACTIVE_TIMER, false)) {
            return null
        }
        val sessionId = prefs.getString(KEY_SESSION_ID, null) ?: return null
        val mode = prefs.getString(KEY_MODE, MODE_TIMER) ?: MODE_TIMER
        val phase = prefs.getString(KEY_PHASE, PHASE_FOCUS) ?: PHASE_FOCUS
        val tag = prefs.getString(KEY_TAG, Constants.DEFAULT_SESSION_TAG)
            ?: Constants.DEFAULT_SESSION_TAG

        return ActiveTimerState(
            sessionId = sessionId,
            mode = mode,
            phase = phase,
            tag = tag,
            plannedMinutes = prefs.getInt(KEY_PLANNED_MINUTES, Constants.FOCUS_PRESET_SHORT_MINUTES),
            startedAtWallMs = prefs.getLong(KEY_STARTED_AT_WALL_MS, 0L),
            startedAtElapsedMs = prefs.getLong(KEY_STARTED_AT_ELAPSED_MS, 0L),
            endTimeWallMs = prefs.getLong(KEY_END_TIME_WALL_MS, 0L),
            endTimeElapsedMs = prefs.getLong(KEY_END_TIME_ELAPSED_MS, 0L),
            isPaused = prefs.getBoolean(KEY_IS_PAUSED, false),
            pausedRemainingMs = prefs.getLong(KEY_PAUSED_REMAINING_MS, 0L),
            elapsedBeforePauseMs = prefs.getLong(KEY_ELAPSED_BEFORE_PAUSE_MS, 0L),
            pomodoroCycle = prefs.getInt(KEY_POMODORO_CYCLE, 1),
            wasStrict = prefs.getBoolean(KEY_WAS_STRICT, false)
        )
    }

    fun clearActiveTimer() {
        prefs.edit()
            .putBoolean(KEY_HAS_ACTIVE_TIMER, false)
            .remove(KEY_SESSION_ID)
            .remove(KEY_MODE)
            .remove(KEY_PHASE)
            .remove(KEY_TAG)
            .remove(KEY_PLANNED_MINUTES)
            .remove(KEY_STARTED_AT_WALL_MS)
            .remove(KEY_STARTED_AT_ELAPSED_MS)
            .remove(KEY_END_TIME_WALL_MS)
            .remove(KEY_END_TIME_ELAPSED_MS)
            .remove(KEY_IS_PAUSED)
            .remove(KEY_PAUSED_REMAINING_MS)
            .remove(KEY_ELAPSED_BEFORE_PAUSE_MS)
            .remove(KEY_POMODORO_CYCLE)
            .remove(KEY_WAS_STRICT)
            .apply()
    }

    fun isWhitelistModeEnabled(): Boolean {
        return prefs.getBoolean(KEY_WHITELIST_MODE_ENABLED, false)
    }

    fun setWhitelistModeEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_WHITELIST_MODE_ENABLED, enabled).apply()
    }

    fun getReelsToggle(key: String): Boolean = prefs.getBoolean(key, false)

    fun setReelsToggle(key: String, enabled: Boolean) {
        prefs.edit().putBoolean(key, enabled).apply()
    }

    fun isYouTubeStudyModeEnabled(): Boolean = prefs.getBoolean(KEY_YOUTUBE_STUDY_MODE, false)

    fun setYouTubeStudyModeEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_YOUTUBE_STUDY_MODE, enabled).apply()
    }

    fun getSelectedSound(): String = prefs.getString(KEY_SELECTED_SOUND, Constants.SOUND_OFF)
        ?: Constants.SOUND_OFF

    fun setSelectedSound(soundType: String) {
        prefs.edit().putString(KEY_SELECTED_SOUND, soundType).apply()
    }

    fun getSelectedThemeId(): String = prefs.getString(KEY_SELECTED_THEME, Constants.THEME_MIDNIGHT)
        ?: Constants.THEME_MIDNIGHT

    fun setSelectedThemeId(themeId: String) {
        prefs.edit().putString(KEY_SELECTED_THEME, themeId).apply()
    }

    fun isAdultSiteBlockerEnabled(): Boolean = prefs.getBoolean(KEY_ADULT_SITE_BLOCKER, true)

    fun setAdultSiteBlockerEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ADULT_SITE_BLOCKER, enabled).apply()
    }

    fun isBrowserStudyModeEnabled(): Boolean = prefs.getBoolean(KEY_BROWSER_STUDY_MODE, false)

    fun setBrowserStudyModeEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BROWSER_STUDY_MODE, enabled).apply()
    }

    fun getReelsCountForDate(dateIso: String): Int {
        return if (prefs.getString(KEY_REELS_COUNT_DATE, null) == dateIso) {
            prefs.getInt(KEY_REELS_COUNT_TODAY, 0)
        } else {
            0
        }
    }

    fun incrementReelsCountForDate(dateIso: String) {
        val current = getReelsCountForDate(dateIso)
        prefs.edit()
            .putString(KEY_REELS_COUNT_DATE, dateIso)
            .putInt(KEY_REELS_COUNT_TODAY, current + 1)
            .apply()
    }

    companion object {
        const val MODE_TIMER = "TIMER"
        const val MODE_STOPWATCH = "STOPWATCH"
        const val MODE_POMODORO = "POMODORO"

        const val PHASE_FOCUS = "FOCUS"
        const val PHASE_SHORT_BREAK = "SHORT_BREAK"
        const val PHASE_LONG_BREAK = "LONG_BREAK"

        private const val KEY_HAS_ACTIVE_TIMER = "has_active_timer"
        private const val KEY_SESSION_ID = "timer_session_id"
        private const val KEY_MODE = "timer_mode"
        private const val KEY_PHASE = "timer_phase"
        private const val KEY_TAG = "timer_tag"
        private const val KEY_PLANNED_MINUTES = "timer_planned_minutes"
        private const val KEY_STARTED_AT_WALL_MS = "timer_started_at_wall_ms"
        private const val KEY_STARTED_AT_ELAPSED_MS = "timer_started_at_elapsed_ms"
        private const val KEY_END_TIME_WALL_MS = "timer_end_time_wall_ms"
        private const val KEY_END_TIME_ELAPSED_MS = "timer_end_time_elapsed_ms"
        private const val KEY_IS_PAUSED = "timer_is_paused"
        private const val KEY_PAUSED_REMAINING_MS = "timer_paused_remaining_ms"
        private const val KEY_ELAPSED_BEFORE_PAUSE_MS = "timer_elapsed_before_pause_ms"
        private const val KEY_POMODORO_CYCLE = "timer_pomodoro_cycle"
        private const val KEY_WAS_STRICT = "timer_was_strict"
        private const val KEY_WHITELIST_MODE_ENABLED = "whitelist_mode_enabled"
        const val KEY_BLOCK_YT_SHORTS = "block_yt_shorts"
        const val KEY_BLOCK_IG_REELS = "block_ig_reels"
        const val KEY_BLOCK_SNAP_SPOTLIGHT = "block_snap_spotlight"
        const val KEY_BLOCK_FB_REELS = "block_fb_reels"
        private const val KEY_YOUTUBE_STUDY_MODE = "youtube_study_mode"
        private const val KEY_SELECTED_SOUND = "selected_focus_sound"
        private const val KEY_SELECTED_THEME = "selected_theme_id"
        private const val KEY_ADULT_SITE_BLOCKER = "adult_site_blocker_enabled"
        private const val KEY_BROWSER_STUDY_MODE = "browser_study_mode_enabled"
        private const val KEY_REELS_COUNT_DATE = "reels_count_date"
        private const val KEY_REELS_COUNT_TODAY = "reels_count_today"
    }
}
