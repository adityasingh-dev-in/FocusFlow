/*
 * File: app/src/main/java/com/focusflow/local/core/Constants.kt
 * Purpose: Stores non-UI constants: package name, route names, durations, and limits (Rule 6).
 * Called by: FocusFlowApp, MainActivity, and future timer/blocking/YouTube modules.
 * What can break it: Changing route strings without updating MainActivity breaks tab switching.
 */
package com.focusflow.local.core

object Constants {
    const val APP_PACKAGE_NAME = "com.focusflow.local"

    // Bottom navigation tab routes
    const val ROUTE_FOCUS = "focus"
    const val ROUTE_YOUTUBE = "youtube"
    const val ROUTE_LIMITS = "limits"
    const val ROUTE_STATS = "stats"

    // Focus timer preset durations in minutes (used starting in Phase 2)
    const val FOCUS_PRESET_SHORT_MINUTES = 25
    const val FOCUS_PRESET_MEDIUM_MINUTES = 50
    const val FOCUS_PRESET_LONG_MINUTES = 90
    const val FOCUS_MIN_DURATION_MINUTES = 1
    const val FOCUS_MAX_DURATION_MINUTES = 180

    // Safety and blocking intervals (used starting in Phases 4, 5, and 7)
    const val USAGE_RECHECK_INTERVAL_MS = 10_000L
    const val MINDFUL_DELAY_SECONDS = 5
    const val MINDFUL_GRACE_PERIOD_MS = 5 * 60 * 1000L
    const val STRICT_EMERGENCY_WAIT_SECONDS = 60
    const val SHORTS_BACK_DEBOUNCE_MS = 1_500L

    // YouTube player referrer base URL to avoid Error 153 (used starting in Phase 6)
    const val YOUTUBE_PLAYER_BASE_URL = "https://com.focusflow.local"
}
