/*
 * File: app/src/main/java/com/focusflow/local/ui/stats/StatsUiState.kt
 * Purpose: Holds immutable UI state for the Stats tab (7-day chart, Reels toggles, allowed channels).
 * Called by: StatsViewModel and StatsScreen.
 * What can break it: Using mutable lists prevents Compose redraws.
 */
package com.focusflow.local.ui.stats

import com.focusflow.local.core.Constants
import com.focusflow.local.data.Schedule

data class DailyStatBar(
    val dayLabel: String,
    val studyMinutes: Int,
    val distractingMinutes: Int
)

data class TagStat(
    val tag: String,
    val minutes: Int
)

data class StatsUiState(
    val bars: List<DailyStatBar> = emptyList(),
    val totalStudyMinutes: Int = 0,
    val totalDistractingMinutes: Int = 0,
    val reelsScrolledToday: Int = 0,
    val youtubeMinutesToday: Int = 0,
    val tagStats: List<TagStat> = emptyList(),
    val schedules: List<Schedule> = emptyList(),
    val dailyScreenTimeGoalMinutes: Int = Constants.DEFAULT_SCREEN_TIME_GOAL_MINUTES,
    val breakReminderIntervalMinutes: Int = Constants.DEFAULT_BREAK_REMINDER_MINUTES,
    val showGoalDialog: Boolean = false,
    val editingScreenTimeGoalText: String = "",
    val editingBreakReminderText: String = "",
    val editingGoalError: Boolean = false,
    val blockYouTubeShorts: Boolean = false,
    val blockInstagramReels: Boolean = false,
    val blockSnapchatSpotlight: Boolean = false,
    val blockFacebookReels: Boolean = false,
    val youTubeStudyModeEnabled: Boolean = false,
    val allowedChannels: List<String> = emptyList(),
    val channelInput: String = ""
)
