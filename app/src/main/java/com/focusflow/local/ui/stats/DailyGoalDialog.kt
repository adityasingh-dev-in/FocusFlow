/*
 * File: app/src/main/java/com/focusflow/local/ui/stats/DailyGoalDialog.kt
 * Purpose: Dialog composable for editing daily screen-time goal and break reminder interval.
 * Called by: StatsScreen.
 * What can break it: Keeping this separate keeps StatsScreen.kt under 300 lines (Rule 2).
 */
package com.focusflow.local.ui.stats

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.focusflow.local.R

@Composable
fun DailyGoalDialog(
    screenTimeGoalText: String,
    breakReminderText: String,
    isError: Boolean,
    onScreenTimeGoalChange: (String) -> Unit,
    onBreakReminderChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.stats_goal_dialog_title)) },
        text = {
            Column {
                OutlinedTextField(
                    value = screenTimeGoalText,
                    onValueChange = onScreenTimeGoalChange,
                    label = { Text(stringResource(R.string.stats_goal_dialog_screen_time_label)) },
                    isError = isError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = breakReminderText,
                    onValueChange = onBreakReminderChange,
                    label = { Text(stringResource(R.string.stats_goal_dialog_break_label)) },
                    isError = isError,
                    supportingText = if (isError) {
                        { Text(stringResource(R.string.stats_goal_dialog_error)) }
                    } else {
                        null
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onSave) {
                Text(stringResource(R.string.limits_dialog_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.limits_dialog_cancel))
            }
        }
    )
}
