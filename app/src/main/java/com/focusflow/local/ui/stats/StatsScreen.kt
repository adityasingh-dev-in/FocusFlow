/*
 * File: app/src/main/java/com/focusflow/local/ui/stats/StatsScreen.kt
 * Purpose: Draws the 7-day study vs. distracting chart, Reels/Shorts toggles, and allowed channel list.
 * Called by: MainActivity when the Stats tab is selected.
 * What can break it: Querying Room directly inside this composable violates Rule 8.
 */
package com.focusflow.local.ui.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.focusflow.local.R
import com.focusflow.local.data.Prefs
import com.focusflow.local.ui.components.FocusCard
import com.focusflow.local.ui.theme.FocusFlowColors
import com.focusflow.local.ui.theme.FocusFlowDimensions

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StatsScreen(
    uiState: StatsUiState,
    onToggleReels: (String) -> Unit,
    onToggleYouTubeStudyMode: () -> Unit,
    onChannelInputChange: (String) -> Unit,
    onAddChannel: () -> Unit,
    onRemoveChannel: (String) -> Unit,
    onAddQuickSchedule: () -> Unit,
    onDeleteSchedule: (String) -> Unit,
    onEditGoalsClick: () -> Unit,
    onGoalScreenTimeChange: (String) -> Unit,
    onGoalBreakReminderChange: (String) -> Unit,
    onSaveGoals: () -> Unit,
    onDismissGoals: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(FocusFlowDimensions.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(FocusFlowDimensions.SectionSpacing)
    ) {
        Text(
            text = stringResource(R.string.stats_screen_title),
            style = MaterialTheme.typography.headlineMedium,
            color = FocusFlowColors.TextPrimary
        )

        FocusCard {
            Text(
                text = stringResource(R.string.stats_chart_title),
                style = MaterialTheme.typography.titleMedium,
                color = FocusFlowColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = stringResource(R.string.stats_legend_study, uiState.totalStudyMinutes),
                    style = MaterialTheme.typography.labelMedium,
                    color = FocusFlowColors.FocusGreen
                )
                Text(
                    text = stringResource(R.string.stats_legend_distracting, uiState.totalDistractingMinutes),
                    style = MaterialTheme.typography.labelMedium,
                    color = FocusFlowColors.StrictRed
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            SevenDayBarChart(bars = uiState.bars)
        }

        FocusCard {
            Text(
                text = stringResource(R.string.stats_today_insights_title),
                style = MaterialTheme.typography.titleMedium,
                color = FocusFlowColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.stats_reels_scrolled_today, uiState.reelsScrolledToday),
                style = MaterialTheme.typography.bodyMedium,
                color = FocusFlowColors.TextSecondary
            )
            Text(
                text = stringResource(R.string.stats_youtube_minutes_today, uiState.youtubeMinutesToday),
                style = MaterialTheme.typography.bodyMedium,
                color = FocusFlowColors.TextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.stats_tags_title),
                style = MaterialTheme.typography.titleMedium,
                color = FocusFlowColors.TextPrimary
            )
            if (uiState.tagStats.isEmpty()) {
                Text(
                    text = stringResource(R.string.stats_tags_empty),
                    style = MaterialTheme.typography.labelMedium,
                    color = FocusFlowColors.TextSecondary
                )
            } else {
                uiState.tagStats.forEach { stat ->
                    Text(
                        text = stringResource(R.string.stats_tag_row, stat.tag, stat.minutes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = FocusFlowColors.FocusGreen
                    )
                }
            }
        }

        FocusCard {
            Text(
                text = stringResource(R.string.stats_schedules_title),
                style = MaterialTheme.typography.titleMedium,
                color = FocusFlowColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            uiState.schedules.forEach { schedule ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(
                            R.string.stats_schedule_row,
                            schedule.title,
                            schedule.hourOfDay,
                            schedule.minuteOfHour,
                            schedule.durationMinutes
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = FocusFlowColors.TextSecondary
                    )
                    OutlinedButton(onClick = { onDeleteSchedule(schedule.id) }) {
                        Text(stringResource(R.string.focus_stop))
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedButton(onClick = onAddQuickSchedule) {
                Text(stringResource(R.string.stats_schedule_add_default))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.stats_goals_title),
                style = MaterialTheme.typography.titleMedium,
                color = FocusFlowColors.TextPrimary
            )
            Text(
                text = stringResource(R.string.stats_goal_screen_time, uiState.dailyScreenTimeGoalMinutes),
                style = MaterialTheme.typography.labelMedium,
                color = FocusFlowColors.TextSecondary
            )
            Text(
                text = stringResource(R.string.stats_goal_break_reminder, uiState.breakReminderIntervalMinutes),
                style = MaterialTheme.typography.labelMedium,
                color = FocusFlowColors.TextSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedButton(onClick = onEditGoalsClick) {
                Text(stringResource(R.string.stats_goal_edit_btn))
            }
        }

        FocusCard {
            Text(
                text = stringResource(R.string.stats_reels_title),
                style = MaterialTheme.typography.titleMedium,
                color = FocusFlowColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = uiState.blockYouTubeShorts,
                    onClick = { onToggleReels(Prefs.KEY_BLOCK_YT_SHORTS) },
                    label = { Text(stringResource(R.string.stats_toggle_yt_shorts)) }
                )
                FilterChip(
                    selected = uiState.blockInstagramReels,
                    onClick = { onToggleReels(Prefs.KEY_BLOCK_IG_REELS) },
                    label = { Text(stringResource(R.string.stats_toggle_ig_reels)) }
                )
                FilterChip(
                    selected = uiState.blockSnapchatSpotlight,
                    onClick = { onToggleReels(Prefs.KEY_BLOCK_SNAP_SPOTLIGHT) },
                    label = { Text(stringResource(R.string.stats_toggle_snap_spotlight)) }
                )
                FilterChip(
                    selected = uiState.blockFacebookReels,
                    onClick = { onToggleReels(Prefs.KEY_BLOCK_FB_REELS) },
                    label = { Text(stringResource(R.string.stats_toggle_fb_reels)) }
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            FilterChip(
                selected = uiState.youTubeStudyModeEnabled,
                onClick = onToggleYouTubeStudyMode,
                label = { Text(stringResource(R.string.stats_toggle_yt_study)) }
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = uiState.channelInput,
                    onValueChange = onChannelInputChange,
                    label = { Text(stringResource(R.string.stats_channel_label)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = onAddChannel) {
                    Text(stringResource(R.string.stats_channel_add))
                }
            }
            if (uiState.allowedChannels.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.allowedChannels.forEach { channel ->
                        InputChip(
                            selected = true,
                            onClick = { onRemoveChannel(channel) },
                            label = { Text(channel) }
                        )
                    }
                }
            }
        }

        Text(
            text = stringResource(R.string.stats_privacy_note),
            style = MaterialTheme.typography.labelMedium,
            color = FocusFlowColors.FocusGreen
        )
    }

    if (uiState.showGoalDialog) {
        DailyGoalDialog(
            screenTimeGoalText = uiState.editingScreenTimeGoalText,
            breakReminderText = uiState.editingBreakReminderText,
            isError = uiState.editingGoalError,
            onScreenTimeGoalChange = onGoalScreenTimeChange,
            onBreakReminderChange = onGoalBreakReminderChange,
            onSave = onSaveGoals,
            onDismiss = onDismissGoals
        )
    }
}

@Composable
private fun SevenDayBarChart(bars: List<DailyStatBar>) {
    if (bars.isEmpty()) {
        return
    }
    val maxMinutes = (bars.maxOfOrNull { maxOf(it.studyMinutes, it.distractingMinutes) } ?: 0)
        .coerceAtLeast(10)

    Column {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            val slotWidth = size.width / bars.size
            val barWidth = slotWidth * 0.28f
            val chartHeight = size.height

            bars.forEachIndexed { index, bar ->
                val centerX = slotWidth * index + slotWidth / 2f
                val studyHeight = (bar.studyMinutes.toFloat() / maxMinutes) * chartHeight
                val distractingHeight = (bar.distractingMinutes.toFloat() / maxMinutes) * chartHeight

                drawRect(
                    color = FocusFlowColors.FocusGreen,
                    topLeft = Offset(centerX - barWidth - 2f, chartHeight - studyHeight),
                    size = Size(barWidth, studyHeight)
                )
                drawRect(
                    color = FocusFlowColors.StrictRed,
                    topLeft = Offset(centerX + 2f, chartHeight - distractingHeight),
                    size = Size(barWidth, distractingHeight)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            bars.forEach { bar ->
                Text(
                    text = bar.dayLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = FocusFlowColors.TextSecondary
                )
            }
        }
    }
}
