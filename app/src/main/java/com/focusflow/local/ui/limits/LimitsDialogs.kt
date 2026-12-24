/*
 * File: app/src/main/java/com/focusflow/local/ui/limits/LimitsDialogs.kt
 * Purpose: Dialog composables for the Accessibility explanation and daily app limit editor.
 * Called by: LimitsScreen.
 * What can break it: Keeping these separate keeps LimitsScreen.kt short and readable (Rule 2).
 */
package com.focusflow.local.ui.limits

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.focusflow.local.R
import com.focusflow.local.ui.theme.FocusFlowColors

@Composable
fun AccessibilityExplanationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.limits_a11y_dialog_title)) },
        text = { Text(stringResource(R.string.limits_a11y_dialog_body)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.limits_a11y_dialog_continue))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.limits_a11y_dialog_cancel))
            }
        }
    )
}

@Composable
fun DailyLimitDialog(
    appName: String,
    limitText: String,
    isError: Boolean,
    hasExistingLimit: Boolean,
    onTextChange: (String) -> Unit,
    onSave: () -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.limits_dialog_title, appName)) },
        text = {
            OutlinedTextField(
                value = limitText,
                onValueChange = onTextChange,
                label = { Text(stringResource(R.string.limits_dialog_hint)) },
                isError = isError,
                supportingText = if (isError) {
                    { Text(stringResource(R.string.limits_dialog_error)) }
                } else {
                    null
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(onClick = onSave) {
                Text(stringResource(R.string.limits_dialog_save))
            }
        },
        dismissButton = {
            if (hasExistingLimit) {
                TextButton(onClick = onClear) {
                    Text(
                        text = stringResource(R.string.limits_dialog_clear),
                        color = FocusFlowColors.StrictRed
                    )
                }
            } else {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.limits_dialog_cancel))
                }
            }
        }
    )
}
