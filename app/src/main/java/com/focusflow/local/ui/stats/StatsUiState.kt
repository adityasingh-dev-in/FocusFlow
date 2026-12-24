/*
 * File: app/src/main/java/com/focusflow/local/ui/stats/StatsUiState.kt
 * Purpose: Holds immutable UI state for the Stats tab (7-day chart, Reels toggles, allowed channels).
 * Called by: StatsViewModel and StatsScreen.
 * What can break it: Using mutable lists prevents Compose redraws.
 */
package com.focusflow.local.ui.stats

data class DailyStatBar(
    val dayLabel: String,
    val studyMinutes: Int,
    val distractingMinutes: Int
)

data class StatsUiState(
    val bars: List<DailyStatBar> = emptyList(),
    val totalStudyMinutes: Int = 0,
    val totalDistractingMinutes: Int = 0,
    val blockYouTubeShorts: Boolean = false,
    val blockInstagramReels: Boolean = false,
    val blockSnapchatSpotlight: Boolean = false,
    val blockFacebookReels: Boolean = false,
    val youTubeStudyModeEnabled: Boolean = false,
    val allowedChannels: List<String> = emptyList(),
    val channelInput: String = ""
)
