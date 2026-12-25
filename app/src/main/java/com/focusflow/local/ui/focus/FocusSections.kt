/*
 * File: app/src/main/java/com/focusflow/local/ui/focus/FocusSections.kt
 * Purpose: Organized, beginner-friendly, Regain-inspired UI controls for FocusScreen.
 * Called by: FocusScreen.
 * What can break it: Keeping these separate keeps FocusScreen.kt concise and readable (Rule 2).
 */
package com.focusflow.local.ui.focus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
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
    val modes = listOf(
        Prefs.MODE_TIMER to R.string.focus_mode_timer,
        Prefs.MODE_POMODORO to R.string.focus_mode_pomodoro,
        Prefs.MODE_STOPWATCH to R.string.focus_mode_stopwatch
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        modes.forEach { (modeId, labelRes) ->
            FilterChip(
                selected = selectedMode == modeId,
                onClick = { onSelectMode(modeId) },
                enabled = enabled,
                modifier = Modifier.weight(1f),
                colors = cleanChipColors(),
                label = {
                    Text(
                        text = stringResource(labelRes),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            )
        }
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
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        presets.forEach { minutes ->
            FilterChip(
                selected = selectedMinutes == minutes,
                onClick = { onSelectPreset(minutes) },
                modifier = Modifier.weight(1f),
                colors = cleanChipColors(),
                label = {
                    Text(
                        text = stringResource(R.string.focus_preset_minutes, minutes),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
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
    val buttonShape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (!isRunning) {
            Button(
                onClick = onStartClick,
                enabled = canStart,
                shape = buttonShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FocusFlowColors.FocusGreen)
            ) {
                Text(
                    text = stringResource(R.string.focus_start),
                    color = FocusFlowColors.Background,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        } else if (isStrictActive) {
            OutlinedButton(
                onClick = onStopClick,
                shape = buttonShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = stringResource(R.string.focus_emergency_exit_btn),
                    color = FocusFlowColors.StrictRed,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        } else {
            Button(
                onClick = if (isPaused) onResumeClick else onPauseClick,
                shape = buttonShape,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(
                    text = stringResource(if (isPaused) R.string.focus_resume else R.string.focus_pause),
                    style = MaterialTheme.typography.titleMedium
                )
            }
            OutlinedButton(
                onClick = onStopClick,
                shape = buttonShape,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text(
                    text = stringResource(R.string.focus_stop),
                    color = FocusFlowColors.StrictRed,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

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
        TwoColumnChipGrid(
            items = listOf(
                Constants.SOUND_OFF to R.string.focus_sound_off,
                Constants.SOUND_RAIN to R.string.focus_sound_rain,
                Constants.SOUND_WHITE_NOISE to R.string.focus_sound_white_noise,
                Constants.SOUND_LOFI to R.string.focus_sound_lofi
            ),
            selectedId = selectedSound,
            onSelect = onSelectSound
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.focus_theme_title),
            style = MaterialTheme.typography.titleMedium,
            color = FocusFlowColors.TextPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        TwoColumnChipGrid(
            items = listOf(
                Constants.THEME_MIDNIGHT to R.string.theme_midnight,
                Constants.THEME_FOREST to R.string.theme_forest,
                Constants.THEME_OCEAN to R.string.theme_ocean,
                Constants.THEME_EMBER to R.string.theme_ember
            ),
            selectedId = selectedThemeId,
            onSelect = onSelectTheme
        )
    }
}

@Composable
private fun TwoColumnChipGrid(
    items: List<Pair<String, Int>>,
    selectedId: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { (id, labelRes) ->
                    FilterChip(
                        selected = selectedId == id,
                        onClick = { onSelect(id) },
                        modifier = Modifier.weight(1f),
                        colors = cleanChipColors(),
                        label = {
                            Text(
                                text = stringResource(labelRes),
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun cleanChipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = MaterialTheme.colorScheme.primary,
    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
)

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
