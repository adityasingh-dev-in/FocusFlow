/*
 * File: app/src/main/java/com/focusflow/local/core/Constants.kt
 * Purpose: Stores non-UI constants: package name, routes, durations, database name, and notification IDs.
 * Called by: FocusFlowApp, MainActivity, TimerManager, TimerAlarmReceiver, and future modules.
 * What can break it: Changing route strings or broadcast action names breaks navigation or alarms.
 */
package com.focusflow.local.core

object Constants {
    const val APP_PACKAGE_NAME = "com.focusflow.local"

    // Database
    const val DATABASE_NAME = "focusflow.db"
    const val DATABASE_VERSION = 4

    // SharedPreferences
    const val PREFS_NAME = "focusflow_prefs"

    // Bottom navigation tab routes
    const val ROUTE_FOCUS = "focus"
    const val ROUTE_BLOCKING = "blocking"
    const val ROUTE_YOUTUBE = "youtube"
    const val ROUTE_LIMITS = "limits"
    const val ROUTE_STATS = "stats"

    // Focus timer preset durations in minutes
    const val FOCUS_PRESET_SHORT_MINUTES = 25
    const val FOCUS_PRESET_MEDIUM_MINUTES = 50
    const val FOCUS_PRESET_LONG_MINUTES = 90
    const val FOCUS_MIN_DURATION_MINUTES = 1
    const val FOCUS_MAX_DURATION_MINUTES = 180

    // Default Pomodoro cycle durations in minutes
    const val POMODORO_FOCUS_MINUTES = 25
    const val POMODORO_SHORT_BREAK_MINUTES = 5
    const val POMODORO_LONG_BREAK_MINUTES = 15
    const val POMODORO_CYCLES_BEFORE_LONG_BREAK = 4

    // Time conversions and UI tick interval
    const val MILLIS_PER_SECOND = 1_000L
    const val SECONDS_PER_MINUTE = 60L
    const val MILLIS_PER_MINUTE = SECONDS_PER_MINUTE * MILLIS_PER_SECOND
    const val TIMER_UI_TICK_INTERVAL_MS = 500L

    // Broadcast actions & notifications
    const val ACTION_TIMER_FINISHED = "com.focusflow.local.ACTION_TIMER_FINISHED"
    const val TIMER_ALARM_REQUEST_CODE = 2001
    const val TIMER_CHANNEL_ID = "focus_timer_channel"
    const val TIMER_ONGOING_NOTIFICATION_ID = 1001
    const val TIMER_DONE_NOTIFICATION_ID = 1002
    const val RECENT_SESSIONS_LIMIT = 5
    const val DEFAULT_SESSION_TAG = "Study"

    // Safety and blocking intervals (used starting in Phases 4, 5, and 7)
    const val USAGE_RECHECK_INTERVAL_MS = 10_000L
    const val MINDFUL_DELAY_SECONDS = 5
    const val MINDFUL_GRACE_PERIOD_MS = 5 * 60 * 1000L
    const val STRICT_EMERGENCY_WAIT_SECONDS = 60
    const val STRICT_EXIT_SENTENCE = "I choose to leave this strict focus session"
    const val SHORTS_BACK_DEBOUNCE_MS = 1_500L

    // App limit input bounds
    const val APP_LIMIT_MIN_MINUTES = 1
    const val APP_LIMIT_MAX_MINUTES = 1440

    // Lookback buffer before midnight so sessions crossing midnight are paired cleanly
    const val USAGE_MIDNIGHT_LOOKBACK_HOURS = 12L

    // System UI package name (never blocked per Rule 12)
    const val SYSTEM_UI_PACKAGE_NAME = "com.android.systemui"

    // Accessibility service class path used to check enabled state (service added in Phase 4)
    const val ACCESSIBILITY_SERVICE_CLASS = "com.focusflow.local.blocking.FocusAccessibilityService"

    // Reels / Shorts / Spotlight package names and player-only view IDs (Rule 6).
    // Match only player view IDs — never the plain word "shorts", which appears in normal menus.
    const val PKG_YOUTUBE = "com.google.android.youtube"
    const val PKG_INSTAGRAM = "com.instagram.android"
    const val PKG_SNAPCHAT = "com.snapchat.android"
    const val PKG_FACEBOOK = "com.facebook.katana"

    val YOUTUBE_SHORTS_PLAYER_VIEW_IDS = setOf(
        "com.google.android.youtube:id/reel_player_page_container",
        "com.google.android.youtube:id/reel_recycler"
    )
    val INSTAGRAM_REELS_PLAYER_VIEW_IDS = setOf(
        "com.instagram.android:id/clips_viewer_view_pager",
        "com.instagram.android:id/clips_video_container"
    )
    val SNAPCHAT_SPOTLIGHT_PLAYER_VIEW_IDS = setOf(
        "com.snapchat.android:id/spotlight_viewer_container",
        "com.snapchat.android:id/spotlight_feed_recycler_view"
    )
    val FACEBOOK_REELS_PLAYER_VIEW_IDS = setOf(
        "com.facebook.katana:id/reels_viewer_container",
        "com.facebook.katana:id/fb_reels_pager"
    )
    val YOUTUBE_CHANNEL_NAME_VIEW_IDS = setOf(
        "com.google.android.youtube:id/channel_name",
        "com.google.android.youtube:id/owner_text",
        "com.google.android.youtube:id/video_owner_name"
    )
    val YOUTUBE_WATCH_PLAYER_VIEW_IDS = setOf(
        "com.google.android.youtube:id/watch_player",
        "com.google.android.youtube:id/player_view",
        "com.google.android.youtube:id/player_overlays"
    )

    // Supported browsers and their address-bar view IDs (Phase 9)
    val BROWSER_ADDRESS_BAR_VIEW_IDS: Map<String, String> = mapOf(
        "com.android.chrome" to "com.android.chrome:id/url_bar",
        "org.mozilla.firefox" to "org.mozilla.firefox:id/mozac_browser_toolbar_url_view",
        "com.microsoft.emmx" to "com.microsoft.emmx:id/url_bar",
        "com.brave.browser" to "com.brave.browser:id/url_bar",
        "com.opera.browser" to "com.opera.browser:id/url_field",
        "com.sec.android.app.sbrowser" to "com.sec.android.app.sbrowser:id/location_bar_edit_text"
    )

    val KNOWN_BROWSER_PACKAGES = BROWSER_ADDRESS_BAR_VIEW_IDS.keys

    // Schedule reminders (Phase 10)
    const val ACTION_SCHEDULE_REMINDER = "com.focusflow.local.ACTION_SCHEDULE_REMINDER"
    const val EXTRA_SCHEDULE_TITLE = "extra_schedule_title"
    const val EXTRA_SCHEDULE_MINUTES = "extra_schedule_minutes"
    const val SCHEDULE_CHANNEL_ID = "focus_schedule_channel"
    const val SCHEDULE_NOTIFICATION_ID_BASE = 4000
    const val DEFAULT_SCREEN_TIME_GOAL_MINUTES = 180
    const val DEFAULT_BREAK_REMINDER_MINUTES = 45

    // Stats chart window
    const val STATS_CHART_DAYS = 7

    // Focus sounds foreground service (Phase 8)
    const val SOUND_CHANNEL_ID = "focus_sound_channel"
    const val SOUND_NOTIFICATION_ID = 1003
    const val ACTION_START_SOUND = "com.focusflow.local.ACTION_START_SOUND"
    const val ACTION_STOP_SOUND = "com.focusflow.local.ACTION_STOP_SOUND"
    const val EXTRA_SOUND_TYPE = "extra_sound_type"
    const val SOUND_OFF = "OFF"
    const val SOUND_RAIN = "RAIN"
    const val SOUND_WHITE_NOISE = "WHITE_NOISE"
    const val SOUND_LOFI = "LOFI"
    const val SOUND_SAMPLE_RATE_HZ = 22_050

    // Theme IDs (Phase 8)
    const val THEME_MIDNIGHT = "MIDNIGHT"
    const val THEME_FOREST = "FOREST"
    const val THEME_OCEAN = "OCEAN"
    const val THEME_EMBER = "EMBER"

    // YouTube RSS feed & player referrer base URL (prevents Error 153)
    const val YOUTUBE_PLAYER_BASE_URL = "https://com.focusflow.local"
    const val YOUTUBE_RSS_PLAYLIST_URL = "https://www.youtube.com/feeds/videos.xml?playlist_id="
    const val YOUTUBE_RSS_CHANNEL_URL = "https://www.youtube.com/feeds/videos.xml?channel_id="
    const val YOUTUBE_WATCHED_THRESHOLD_RATIO = 0.90
    const val YOUTUBE_HTTP_TIMEOUT_MS = 10_000
}
