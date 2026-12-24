/*
 * File: app/src/main/java/com/focusflow/local/data/AppDao.kt
 * Purpose: Holds all SQL queries for FocusFlow's Room database.
 * Called by: TimerManager, FocusViewModel, and future YouTube/Limits/Stats modules.
 * What can break it: Invalid SQL or changing table/column names in Entities.kt breaks Room compilation.
 */
package com.focusflow.local.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {

    // --- Focus sessions ---

    // IGNORE ensures a session with the same UUID can never be logged twice even across retries or alarms.
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSessionIfMissing(session: FocusSession): Long

    @Query("SELECT * FROM focus_sessions ORDER BY endedAtMs DESC LIMIT :limit")
    fun observeRecentSessions(limit: Int): Flow<List<FocusSession>>

    @Query("SELECT * FROM focus_sessions WHERE outcome = :completedOutcome ORDER BY endedAtMs DESC")
    fun observeCompletedSessions(completedOutcome: String = SessionOutcome.COMPLETED): Flow<List<FocusSession>>

    @Query("SELECT EXISTS(SELECT 1 FROM focus_sessions WHERE id = :sessionId)")
    suspend fun hasSession(sessionId: String): Boolean

    // --- Saved playlists & study videos (used starting in Phase 6) ---

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPlaylistIfMissing(playlist: SavedPlaylist): Long

    @Query("SELECT * FROM saved_playlists ORDER BY addedAtMs DESC")
    fun observePlaylists(): Flow<List<SavedPlaylist>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertVideoIfMissing(video: StudyVideo): Long

    @Query("UPDATE study_videos SET title = :title, channelName = :channelName, position = :position WHERE playlistId = :playlistId AND videoId = :videoId")
    suspend fun updateVideoMetadata(
        playlistId: String,
        videoId: String,
        title: String,
        channelName: String,
        position: Int
    )

    @Query("SELECT * FROM study_videos WHERE playlistId = :playlistId ORDER BY position ASC")
    fun observeVideosForPlaylist(playlistId: String): Flow<List<StudyVideo>>

    @Query("UPDATE study_videos SET isWatched = 1, watchedAtMs = :watchedAtMs WHERE playlistId = :playlistId AND videoId = :videoId")
    suspend fun markVideoWatched(playlistId: String, videoId: String, watchedAtMs: Long)

    @Query("UPDATE study_videos SET lastPositionSec = :positionSec WHERE playlistId = :playlistId AND videoId = :videoId")
    suspend fun updateVideoPosition(playlistId: String, videoId: String, positionSec: Int)

    // --- App rules & daily usage (used starting in Phases 3 and 7) ---

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAppRule(rule: AppRule)

    @Query("SELECT * FROM app_rules ORDER BY appName ASC")
    fun observeAppRules(): Flow<List<AppRule>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyUsage(usage: DailyUsage)

    @Query("SELECT * FROM daily_usage WHERE dateIso >= :fromDateIso ORDER BY dateIso ASC")
    fun observeDailyUsageSince(fromDateIso: String): Flow<List<DailyUsage>>

    // --- Allowed YouTube channels (Phase 7) ---

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllowedChannel(channel: AllowedChannel)

    @Query("DELETE FROM allowed_channels WHERE channelName = :channelName")
    suspend fun deleteAllowedChannel(channelName: String)

    @Query("SELECT * FROM allowed_channels ORDER BY channelName ASC")
    fun observeAllowedChannels(): Flow<List<AllowedChannel>>

    // --- Blocked & allowed websites (Phase 9) ---

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBlockedSite(site: BlockedSite)

    @Query("DELETE FROM blocked_sites WHERE domain = :domain")
    suspend fun deleteBlockedSite(domain: String)

    @Query("SELECT * FROM blocked_sites ORDER BY domain ASC")
    fun observeBlockedSites(): Flow<List<BlockedSite>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllowedSite(site: AllowedSite)

    @Query("DELETE FROM allowed_sites WHERE domain = :domain")
    suspend fun deleteAllowedSite(domain: String)

    @Query("SELECT * FROM allowed_sites ORDER BY domain ASC")
    fun observeAllowedSites(): Flow<List<AllowedSite>>

    // --- Schedules & daily goals (Phase 10) ---

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSchedule(schedule: Schedule)

    @Query("DELETE FROM schedules WHERE id = :scheduleId")
    suspend fun deleteSchedule(scheduleId: String)

    @Query("SELECT * FROM schedules ORDER BY hourOfDay ASC, minuteOfHour ASC")
    fun observeSchedules(): Flow<List<Schedule>>

    @Query("SELECT * FROM schedules WHERE isEnabled = 1")
    suspend fun getEnabledSchedules(): List<Schedule>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyGoal(goal: DailyGoal)

    @Query("SELECT * FROM daily_goals WHERE id = 1")
    fun observeDailyGoal(): Flow<DailyGoal?>
}
