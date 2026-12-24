/*
 * File: app/src/main/java/com/focusflow/local/ui/focus/FocusDialogs.kt
 * Purpose: Confirmation dialog for starting Strict Mode and the typed+60s Emergency Exit dialog.
 * Called by: FocusScreen.
 * What can break it: Keeping dialogs separate keeps FocusScreen.kt concise (Rule 2).
 */
package com.focusflow.local.ui.focus

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.focusflow.local.R
import com.focusflow.local.core.Constants
import com.focusflow.local.ui.theme.FocusFlowColors

@Composable
fun StrictModeConfirmDialog(
    onConfirmStart: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.focus_strict_confirm_title)) },
        text = { Text(stringResource(R.string.focus_strict_confirm_body)) },
        confirmButton = {
            TextButton(onClick = onConfirmStart) {
                Text(
                    text = stringResource(R.string.focus_strict_confirm_start),
                    color = FocusFlowColors.StrictRed
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.focus_strict_confirm_cancel))
            }
        }
    )
}

@Composable
fun EmergencyExitDialog(
    inputText: String,
    sentenceMatched: Boolean,
    remainingSeconds: Int,
    onInputChange: (String) -> Unit,
    onConfirmExit: () -> Unit,
    onDismiss: () -> Unit
) {
    val canExit = sentenceMatched && remainingSeconds <= 0
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.focus_emergency_exit_title)) },
        text = {
            Column {
                Text(
                    text = stringResource(
                        R.string.focus_emergency_exit_instruction,
                        Constants.STRICT_EXIT_SENTENCE
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = inputText,
                    onValueChange = onInputChange,
                    label = { Text(stringResource(R.string.focus_emergency_exit_input_label)) },
                    modifier = Modifier.fillMaxWidth()
                )
                if (sentenceMatched) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (remainingSeconds > 0) {
                            stringResource(R.string.focus_emergency_exit_wait, remainingSeconds)
                        } else {
                            stringResource(R.string.focus_emergency_exit_ready)
                        },
                        color = if (remainingSeconds > 0) {
                            FocusFlowColors.TextSecondary
                        } else {
                            FocusFlowColors.FocusGreen
                        }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirmExit, enabled = canExit) {
                Text(
                    text = stringResource(R.string.focus_emergency_exit_confirm),
                    color = if (canExit) FocusFlowColors.StrictRed else FocusFlowColors.TextSecondary
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.focus_emergency_exit_cancel))
            }
        }
    )
}
