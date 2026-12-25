/*
 * File: app/src/main/java/com/focusflow/local/ui/stats/StatsViewModel.kt
 * Purpose: Aggregates 7-day study vs. distracting time and manages Reels/channel filter settings.
 * Called by: MainActivity and StatsScreen.
 * What can break it: All Room queries run off the main thread via coroutines.
 */
package com.focusflow.local.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.focusflow.local.core.Constants
import com.focusflow.local.data.AllowedChannel
import com.focusflow.local.data.AppDao
import com.focusflow.local.data.DailyGoal
import com.focusflow.local.data.DailyUsage
import com.focusflow.local.data.FocusSession
import com.focusflow.local.data.Prefs
import com.focusflow.local.data.Schedule
import com.focusflow.local.focus.ScheduleManager
import com.focusflow.local.usage.UsageMonitor
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StatsViewModel(
    private val dao: AppDao,
    private val prefs: Prefs,
    private val usageMonitor: UsageMonitor,
    private val scheduleManager: ScheduleManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(loadInitialToggles())
    val uiState: StateFlow<StatsUiState> = _uiState.asStateFlow()

    init {
        observeStats()
        observeAllowedChannels()
        observeSchedulesAndGoals()
        refreshTodayCounters()
    }

    fun refreshTodayCounters() {
        val todayIso = LocalDate.now().toString()
        val reelsToday = prefs.getReelsCountForDate(todayIso)
        viewModelScope.launch(Dispatchers.IO) {
            val ytMinutes = usageMonitor.queryTodayUsedMinutes()[Constants.PKG_YOUTUBE] ?: 0
            _uiState.update {
                it.copy(reelsScrolledToday = reelsToday, youtubeMinutesToday = ytMinutes)
            }
        }
    }

    fun addQuickMorningSchedule() {
        val schedule = Schedule(
            id = UUID.randomUUID().toString(),
            title = Constants.DEFAULT_SESSION_TAG,
            hourOfDay = 9,
            minuteOfHour = 0,
            durationMinutes = Constants.FOCUS_PRESET_MEDIUM_MINUTES,
            isRepeatingDaily = true,
            isEnabled = true,
            isStrict = false
        )
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertSchedule(schedule)
            scheduleManager.scheduleReminder(schedule)
        }
    }

    fun deleteSchedule(scheduleId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            scheduleManager.cancelReminder(scheduleId)
            dao.deleteSchedule(scheduleId)
        }
    }

    fun openGoalDialog() {
        val current = _uiState.value
        _uiState.update {
            it.copy(
                showGoalDialog = true,
                editingScreenTimeGoalText = current.dailyScreenTimeGoalMinutes.toString(),
                editingBreakReminderText = current.breakReminderIntervalMinutes.toString(),
                editingGoalError = false
            )
        }
    }

    fun dismissGoalDialog() {
        _uiState.update { it.copy(showGoalDialog = false, editingGoalError = false) }
    }

    fun updateEditingScreenTimeGoal(input: String) {
        _uiState.update {
            it.copy(editingScreenTimeGoalText = input.filter { ch -> ch.isDigit() }, editingGoalError = false)
        }
    }

    fun updateEditingBreakReminder(input: String) {
        _uiState.update {
            it.copy(editingBreakReminderText = input.filter { ch -> ch.isDigit() }, editingGoalError = false)
        }
    }

    fun saveDailyGoal() {
        val state = _uiState.value
        val screenGoal = state.editingScreenTimeGoalText.toIntOrNull()
        val breakInterval = state.editingBreakReminderText.toIntOrNull()
        val valid = screenGoal != null && screenGoal in 15..1440 &&
            breakInterval != null && breakInterval in 10..240
        if (!valid || screenGoal == null || breakInterval == null) {
            _uiState.update { it.copy(editingGoalError = true) }
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertDailyGoal(
                DailyGoal(
                    id = 1,
                    dailyScreenTimeGoalMinutes = screenGoal,
                    breakReminderIntervalMinutes = breakInterval,
                    remindersEnabled = true
                )
            )
        }
        _uiState.update { it.copy(showGoalDialog = false, editingGoalError = false) }
    }

    private fun observeSchedulesAndGoals() {
        viewModelScope.launch {
            dao.observeSchedules().collect { list ->
                _uiState.update { it.copy(schedules = list) }
            }
        }
        viewModelScope.launch {
            dao.observeDailyGoal().collect { goal ->
                if (goal != null) {
                    _uiState.update {
                        it.copy(
                            dailyScreenTimeGoalMinutes = goal.dailyScreenTimeGoalMinutes,
                            breakReminderIntervalMinutes = goal.breakReminderIntervalMinutes
                        )
                    }
                }
            }
        }
    }

    fun toggleReelsSetting(prefKey: String) {
        val next = !prefs.getReelsToggle(prefKey)
        prefs.setReelsToggle(prefKey, next)
        _uiState.update { state ->
            when (prefKey) {
                Prefs.KEY_BLOCK_YT_SHORTS -> state.copy(blockYouTubeShorts = next)
                Prefs.KEY_BLOCK_IG_REELS -> state.copy(blockInstagramReels = next)
                Prefs.KEY_BLOCK_SNAP_SPOTLIGHT -> state.copy(blockSnapchatSpotlight = next)
                Prefs.KEY_BLOCK_FB_REELS -> state.copy(blockFacebookReels = next)
                else -> state
            }
        }
    }

    fun toggleYouTubeStudyMode() {
        val next = !prefs.isYouTubeStudyModeEnabled()
        prefs.setYouTubeStudyModeEnabled(next)
        _uiState.update { it.copy(youTubeStudyModeEnabled = next) }
    }

    fun updateChannelInput(input: String) {
        _uiState.update { it.copy(channelInput = input) }
    }

    fun addAllowedChannel() {
        val clean = _uiState.value.channelInput.trim()
        if (clean.isEmpty()) {
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsertAllowedChannel(AllowedChannel(channelName = clean, addedAtMs = System.currentTimeMillis()))
        }
        _uiState.update { it.copy(channelInput = "") }
    }

    fun removeAllowedChannel(channelName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteAllowedChannel(channelName)
        }
    }

    private fun loadInitialToggles(): StatsUiState {
        return StatsUiState(
            blockYouTubeShorts = prefs.getReelsToggle(Prefs.KEY_BLOCK_YT_SHORTS),
            blockInstagramReels = prefs.getReelsToggle(Prefs.KEY_BLOCK_IG_REELS),
            blockSnapchatSpotlight = prefs.getReelsToggle(Prefs.KEY_BLOCK_SNAP_SPOTLIGHT),
            blockFacebookReels = prefs.getReelsToggle(Prefs.KEY_BLOCK_FB_REELS),
            youTubeStudyModeEnabled = prefs.isYouTubeStudyModeEnabled()
        )
    }

    private fun observeStats() {
        val today = LocalDate.now()
        val fromDate = today.minusDays((Constants.STATS_CHART_DAYS - 1).toLong())
        val fromDateIso = fromDate.toString()
        val zone = ZoneId.systemDefault()

        viewModelScope.launch {
            combine(
                dao.observeCompletedSessions(),
                dao.observeDailyUsageSince(fromDateIso),
                dao.observeAppRules()
            ) { sessions, usageRows, rules ->
                val distractingPackages = rules.filter { it.isDistracting }.map { it.packageName }.toSet()
                val bars = buildSevenDayBars(sessions, usageRows, distractingPackages, today, zone)
                val cutoffMs = fromDate.atStartOfDay(zone).toInstant().toEpochMilli()
                val tags = sessions
                    .filter { it.endedAtMs >= cutoffMs }
                    .groupBy { it.tag.ifBlank { Constants.DEFAULT_SESSION_TAG } }
                    .map { (tag, list) -> TagStat(tag = tag, minutes = list.sumOf { it.actualMinutes }) }
                    .sortedByDescending { it.minutes }
                Pair(bars, tags)
            }.collect { (bars, tags) ->
                _uiState.update { state ->
                    state.copy(
                        bars = bars,
                        tagStats = tags,
                        totalStudyMinutes = bars.sumOf { it.studyMinutes },
                        totalDistractingMinutes = bars.sumOf { it.distractingMinutes }
                    )
                }
            }
        }
    }

    private fun observeAllowedChannels() {
        viewModelScope.launch {
            dao.observeAllowedChannels().collect { list ->
                _uiState.update { state ->
                    state.copy(allowedChannels = list.map { it.channelName })
                }
            }
        }
    }

    private fun buildSevenDayBars(
        sessions: List<FocusSession>,
        usageRows: List<DailyUsage>,
        distractingPackages: Set<String>,
        today: LocalDate,
        zone: ZoneId
    ): List<DailyStatBar> {
        val studyByDate = mutableMapOf<String, Int>()
        for (session in sessions) {
            val dateIso = Instant.ofEpochMilli(session.endedAtMs).atZone(zone).toLocalDate().toString()
            studyByDate[dateIso] = (studyByDate[dateIso] ?: 0) + session.actualMinutes
        }

        val distractingByDate = mutableMapOf<String, Int>()
        for (row in usageRows) {
            if (distractingPackages.contains(row.packageName)) {
                distractingByDate[row.dateIso] = (distractingByDate[row.dateIso] ?: 0) + row.minutes
            }
        }

        return (Constants.STATS_CHART_DAYS - 1 downTo 0).map { daysAgo ->
            val date = today.minusDays(daysAgo.toLong())
            val iso = date.toString()
            DailyStatBar(
                dayLabel = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(3),
                studyMinutes = studyByDate[iso] ?: 0,
                distractingMinutes = distractingByDate[iso] ?: 0
            )
        }
    }

    class Factory(
        private val dao: AppDao,
        private val prefs: Prefs,
        private val usageMonitor: UsageMonitor,
        private val scheduleManager: ScheduleManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StatsViewModel(dao, prefs, usageMonitor, scheduleManager) as T
        }
    }
}
