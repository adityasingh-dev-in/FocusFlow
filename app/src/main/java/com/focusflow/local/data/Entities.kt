/*
 * File: app/src/main/java/com/focusflow/local/data/Entities.kt
 * Purpose: Defines all Room database tables required by Section 4 of Project Plan v2.
 * Called by: AppDatabase, AppDao, TimerManager, and upcoming feature modules.
 * What can break it: Changing any column or primary key requires bumping DATABASE_VERSION
 * and writing a manual Room Migration (never use fallbackToDestructiveMigration).
 */
package com.focusflow.local.data

import androidx.room.Entity
import androidx.room.PrimaryKey

object SessionOutcome {
    const val COMPLETED = "COMPLETED"
    const val CANCELLED = "CANCELLED"
    const val EMERGENCY_EXIT = "EMERGENCY_EXIT"
}

@Entity(
    tableName = "study_videos",
    primaryKeys = ["playlistId", "videoId"]
)
data class StudyVideo(
    val playlistId: String,
    val videoId: String,
    val title: String,
    val channelName: String,
    val position: Int,
    val isWatched: Boolean = false,
    val watchedAtMs: Long? = null,
    val lastPositionSec: Int = 0
)

@Entity(tableName = "saved_playlists")
data class SavedPlaylist(
    @PrimaryKey
    val playlistId: String,
    val title: String,
    val addedAtMs: Long,
    val lastSyncedAtMs: Long? = null
)

@Entity(tableName = "app_rules")
data class AppRule(
    @PrimaryKey
    val packageName: String,
    val appName: String,
    val dailyLimitMinutes: Int? = null,
    val blockInFocus: Boolean = false,
    val mindfulDelaySec: Int = 0,
    val isDistracting: Boolean = false
)

@Entity(tableName = "focus_sessions")
data class FocusSession(
    @PrimaryKey
    val id: String,
    val tag: String,
    val plannedMinutes: Int,
    val actualMinutes: Int,
    val startedAtMs: Long,
    val endedAtMs: Long,
    val wasStrict: Boolean,
    val outcome: String
)

@Entity(
    tableName = "daily_usage",
    primaryKeys = ["dateIso", "packageName"]
)
data class DailyUsage(
    val dateIso: String,
    val packageName: String,
    val minutes: Int
)

@Entity(tableName = "allowed_channels")
data class AllowedChannel(
    @PrimaryKey
    val channelName: String,
    val addedAtMs: Long
)

@Entity(tableName = "blocked_sites")
data class BlockedSite(
    @PrimaryKey
    val domain: String,
    val addedAtMs: Long
)

@Entity(tableName = "allowed_sites")
data class AllowedSite(
    @PrimaryKey
    val domain: String,
    val addedAtMs: Long
)

@Entity(tableName = "schedules")
data class Schedule(
    @PrimaryKey
    val id: String,
    val title: String,
    val hourOfDay: Int,
    val minuteOfHour: Int,
    val durationMinutes: Int,
    val isRepeatingDaily: Boolean = true,
    val isEnabled: Boolean = true,
    val isStrict: Boolean = false
)

@Entity(tableName = "daily_goals")
data class DailyGoal(
    @PrimaryKey
    val id: Int = 1,
    val dailyScreenTimeGoalMinutes: Int = 180,
    val breakReminderIntervalMinutes: Int = 45,
    val remindersEnabled: Boolean = false
)
