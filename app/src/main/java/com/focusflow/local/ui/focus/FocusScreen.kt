/*
 * File: app/src/main/java/com/focusflow/local/ui/focus/FocusScreen.kt
 * Purpose: Draws the Focus tab UI (Timer, Pomodoro, Stopwatch, presets, streak, and recent sessions).
 * Called by: MainActivity when the Focus tab is selected.
 * What can break it: Placing database, alarm, or timer logic inside this composable violates Rule 8.
 */
package com.focusflow.local.ui.focus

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.focusflow.local.R
import com.focusflow.local.core.Constants
import com.focusflow.local.data.Prefs
import com.focusflow.local.data.SessionOutcome
import com.focusflow.local.ui.companion.CompanionBanner
import com.focusflow.local.ui.components.FocusCard
import com.focusflow.local.ui.theme.FocusFlowColors
import com.focusflow.local.ui.theme.FocusFlowDimensions

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FocusScreen(
    uiState: FocusUiState,
    onSelectMode: (String) -> Unit,
    onSelectPresetMinutes: (Int) -> Unit,
    onCustomMinutesChange: (String) -> Unit,
    onTagChange: (String) -> Unit,
    onSelectSound: (String) -> Unit,
    onSelectTheme: (String) -> Unit,
    onToggleStrictMode: () -> Unit,
    onStartClick: () -> Unit,
    onConfirmStrictStart: () -> Unit,
    onDismissStrictConfirm: () -> Unit,
    onPauseClick: () -> Unit,
    onResumeClick: () -> Unit,
    onStopClick: () -> Unit,
    onEmergencyInputChange: (String) -> Unit,
    onConfirmEmergencyExit: () -> Unit,
    onDismissEmergencyExit: () -> Unit,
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
            text = stringResource(R.string.focus_screen_title),
            style = MaterialTheme.typography.headlineMedium,
            color = FocusFlowColors.TextPrimary
        )

        CompanionBanner(
            isRunning = uiState.isRunning,
            streakDays = uiState.streakDays,
            recentCompletedCount = uiState.recentSessions.count { it.outcome == SessionOutcome.COMPLETED }
        )

        ModeSelectorRow(
            selectedMode = uiState.selectedMode,
            enabled = !uiState.isRunning,
            onSelectMode = onSelectMode
        )

        FocusCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = FocusFlowDimensions.CardPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (uiState.selectedMode == Prefs.MODE_POMODORO) {
                    Text(
                        text = stringResource(
                            R.string.focus_pomodoro_cycle,
                            uiState.pomodoroCycle,
                            Constants.POMODORO_CYCLES_BEFORE_LONG_BREAK
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = FocusFlowColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }

                Text(
                    text = formatDuration(uiState.displayTimeMs),
                    style = MaterialTheme.typography.displayLarge,
                    color = if (uiState.activePhase == Prefs.PHASE_FOCUS) {
                        FocusFlowColors.TimerIndigo
                    } else {
                        FocusFlowColors.FocusGreen
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (uiState.streakDays > 0) {
                        stringResource(R.string.focus_streak_days, uiState.streakDays)
                    } else {
                        stringResource(R.string.focus_streak_zero)
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = FocusFlowColors.FocusGreen
                )

                if (uiState.isStrictActive) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.focus_strict_active_badge),
                        style = MaterialTheme.typography.labelMedium,
                        color = FocusFlowColors.StrictRed
                    )
                }

                Spacer(modifier = Modifier.height(FocusFlowDimensions.CardPadding))

                TimerControlsRow(
                    isRunning = uiState.isRunning,
                    isPaused = uiState.isPaused,
                    isStrictActive = uiState.isStrictActive,
                    canStart = !uiState.customMinutesError,
                    onStartClick = onStartClick,
                    onPauseClick = onPauseClick,
                    onResumeClick = onResumeClick,
                    onStopClick = onStopClick
                )
            }
        }

        if (!uiState.isRunning) {
            FocusCard {
                OutlinedTextField(
                    value = uiState.tagText,
                    onValueChange = onTagChange,
                    label = { Text(stringResource(R.string.focus_tag_label)) },
                    placeholder = { Text(stringResource(R.string.focus_tag_placeholder)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (uiState.selectedMode == Prefs.MODE_TIMER) {
                    Spacer(modifier = Modifier.height(FocusFlowDimensions.SectionSpacing))
                    PresetRow(
                        selectedMinutes = uiState.selectedMinutes,
                        onSelectPreset = onSelectPresetMinutes
                    )
                    Spacer(modifier = Modifier.height(FocusFlowDimensions.SectionSpacing))
                    OutlinedTextField(
                        value = uiState.customMinutesText,
                        onValueChange = onCustomMinutesChange,
                        label = { Text(stringResource(R.string.focus_custom_minutes_label)) },
                        isError = uiState.customMinutesError,
                        supportingText = if (uiState.customMinutesError) {
                            { Text(stringResource(R.string.focus_custom_minutes_error)) }
                        } else {
                            null
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (uiState.selectedMode != Prefs.MODE_STOPWATCH) {
                    Spacer(modifier = Modifier.height(FocusFlowDimensions.SectionSpacing))
                    FilterChip(
                        selected = uiState.strictModeSelected,
                        onClick = onToggleStrictMode,
                        label = { Text(stringResource(R.string.focus_strict_toggle_label)) }
                    )
                }
            }
        }

        if (uiState.showExactAlarmFallbackNote) {
            Text(
                text = stringResource(R.string.focus_exact_alarm_fallback),
                style = MaterialTheme.typography.labelMedium,
                color = FocusFlowColors.TextSecondary
            )
        }

        if (uiState.showNotificationPermissionNote) {
            Text(
                text = stringResource(R.string.focus_notification_permission_note),
                style = MaterialTheme.typography.labelMedium,
                color = FocusFlowColors.TextSecondary
            )
        }

        FocusCard {
            Text(
                text = stringResource(R.string.focus_sound_title),
                style = MaterialTheme.typography.titleMedium,
                color = FocusFlowColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val sounds = listOf(
                    Constants.SOUND_OFF to R.string.focus_sound_off,
                    Constants.SOUND_RAIN to R.string.focus_sound_rain,
                    Constants.SOUND_WHITE_NOISE to R.string.focus_sound_white_noise,
                    Constants.SOUND_LOFI to R.string.focus_sound_lofi
                )
                sounds.forEach { (soundId, labelRes) ->
                    FilterChip(
                        selected = uiState.selectedSound == soundId,
                        onClick = { onSelectSound(soundId) },
                        label = { Text(stringResource(labelRes)) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.focus_theme_title),
                style = MaterialTheme.typography.titleMedium,
                color = FocusFlowColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val themes = listOf(
                    Constants.THEME_MIDNIGHT to R.string.theme_midnight,
                    Constants.THEME_FOREST to R.string.theme_forest,
                    Constants.THEME_OCEAN to R.string.theme_ocean,
                    Constants.THEME_EMBER to R.string.theme_ember
                )
                themes.forEach { (themeId, labelRes) ->
                    FilterChip(
                        selected = uiState.selectedThemeId == themeId,
                        onClick = { onSelectTheme(themeId) },
                        label = { Text(stringResource(labelRes)) }
                    )
                }
            }
        }

        FocusCard {
            Text(
                text = stringResource(R.string.focus_recent_sessions_title),
                style = MaterialTheme.typography.titleMedium,
                color = FocusFlowColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (uiState.recentSessions.isEmpty()) {
                Text(
                    text = stringResource(R.string.focus_recent_sessions_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = FocusFlowColors.TextSecondary
                )
            } else {
                uiState.recentSessions.forEach { session ->
                    val outcomeLabel = when (session.outcome) {
                        SessionOutcome.COMPLETED -> stringResource(R.string.outcome_completed)
                        SessionOutcome.EMERGENCY_EXIT -> stringResource(R.string.outcome_emergency_exit)
                        else -> stringResource(R.string.outcome_cancelled)
                    }
                    Text(
                        text = stringResource(
                            R.string.focus_session_row,
                            session.tag,
                            session.actualMinutes,
                            outcomeLabel
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = FocusFlowColors.TextSecondary,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
        }

        Text(
            text = stringResource(R.string.focus_strict_note),
            style = MaterialTheme.typography.labelMedium,
            color = FocusFlowColors.StrictRed
        )
    }

    if (uiState.showStrictConfirmDialog) {
        StrictModeConfirmDialog(
            onConfirmStart = onConfirmStrictStart,
            onDismiss = onDismissStrictConfirm
        )
    }

    if (uiState.showEmergencyExitDialog) {
        EmergencyExitDialog(
            inputText = uiState.emergencyExitInput,
            sentenceMatched = uiState.emergencyExitSentenceMatched,
            remainingSeconds = uiState.emergencyExitRemainingSeconds,
            onInputChange = onEmergencyInputChange,
            onConfirmExit = onConfirmEmergencyExit,
            onDismiss = onDismissEmergencyExit
        )
    }
}

@Composable
private fun ModeSelectorRow(
    selectedMode: String,
    enabled: Boolean,
    onSelectMode: (String) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = selectedMode == Prefs.MODE_TIMER,
            onClick = { onSelectMode(Prefs.MODE_TIMER) },
            enabled = enabled,
            label = { Text(stringResource(R.string.focus_mode_timer)) }
        )
        FilterChip(
            selected = selectedMode == Prefs.MODE_POMODORO,
            onClick = { onSelectMode(Prefs.MODE_POMODORO) },
            enabled = enabled,
            label = { Text(stringResource(R.string.focus_mode_pomodoro)) }
        )
        FilterChip(
            selected = selectedMode == Prefs.MODE_STOPWATCH,
            onClick = { onSelectMode(Prefs.MODE_STOPWATCH) },
            enabled = enabled,
            label = { Text(stringResource(R.string.focus_mode_stopwatch)) }
        )
    }
}

@Composable
private fun PresetRow(
    selectedMinutes: Int,
    onSelectPreset: (Int) -> Unit
) {
    val presets = listOf(
        Constants.FOCUS_PRESET_SHORT_MINUTES,
        Constants.FOCUS_PRESET_MEDIUM_MINUTES,
        Constants.FOCUS_PRESET_LONG_MINUTES
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        presets.forEach { minutes ->
            FilterChip(
                selected = selectedMinutes == minutes,
                onClick = { onSelectPreset(minutes) },
                label = { Text(stringResource(R.string.focus_preset_minutes, minutes)) }
            )
        }
    }
}

@Composable
private fun TimerControlsRow(
    isRunning: Boolean,
    isPaused: Boolean,
    isStrictActive: Boolean,
    canStart: Boolean,
    onStartClick: () -> Unit,
    onPauseClick: () -> Unit,
    onResumeClick: () -> Unit,
    onStopClick: () -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        if (!isRunning) {
            Button(
                onClick = onStartClick,
                enabled = canStart,
                colors = ButtonDefaults.buttonColors(containerColor = FocusFlowColors.FocusGreen)
            ) {
                Text(stringResource(R.string.focus_start), color = FocusFlowColors.Background)
            }
        } else if (isStrictActive) {
            OutlinedButton(onClick = onStopClick) {
                Text(
                    text = stringResource(R.string.focus_emergency_exit_btn),
                    color = FocusFlowColors.StrictRed
                )
            }
        } else {
            Button(
                onClick = if (isPaused) onResumeClick else onPauseClick,
                colors = ButtonDefaults.buttonColors(containerColor = FocusFlowColors.TimerIndigo)
            ) {
                Text(stringResource(if (isPaused) R.string.focus_resume else R.string.focus_pause))
            }
            OutlinedButton(onClick = onStopClick) {
                Text(stringResource(R.string.focus_stop), color = FocusFlowColors.StrictRed)
            }
        }
    }
}

private fun formatDuration(durationMs: Long): String {
    val totalSeconds = (durationMs / Constants.MILLIS_PER_SECOND).coerceAtLeast(0L)
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%02d:%02d".format(minutes, seconds)
    }
}
