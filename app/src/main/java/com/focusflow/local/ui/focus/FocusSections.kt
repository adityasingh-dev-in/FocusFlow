/*
 * File: app/src/main/java/com/focusflow/local/ui/focus/FocusSections.kt
 * Purpose: Reusable UI controls and duration formatting helper for FocusScreen.
 * Called by: FocusScreen.
 * What can break it: Keeping these separate keeps FocusScreen.kt concise and readable (Rule 2).
 */
package com.focusflow.local.ui.focus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.focusflow.local.R
import com.focusflow.local.core.Constants
import com.focusflow.local.data.Prefs
import com.focusflow.local.ui.components.FocusCard
import com.focusflow.local.ui.theme.FocusFlowColors

@Composable
fun ModeSelectorRow(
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
fun PresetRow(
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
fun TimerControlsRow(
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SoundAndThemeCard(
    selectedSound: String,
    selectedThemeId: String,
    onSelectSound: (String) -> Unit,
    onSelectTheme: (String) -> Unit
) {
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
                    selected = selectedSound == soundId,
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
                    selected = selectedThemeId == themeId,
                    onClick = { onSelectTheme(themeId) },
                    label = { Text(stringResource(labelRes)) }
                )
            }
        }
    }
}

fun formatDuration(durationMs: Long): String {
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
