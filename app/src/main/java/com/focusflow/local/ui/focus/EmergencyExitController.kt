/*
 * File: app/src/main/java/com/focusflow/local/ui/focus/EmergencyExitController.kt
 * Purpose: Manages the Strict Mode emergency exit sentence check and 60-second countdown.
 * Called by: FocusViewModel.
 * What can break it: Keeping this separate keeps FocusViewModel.kt shorter and easier to read (Rule 2).
 */
package com.focusflow.local.ui.focus

import com.focusflow.local.blocking.StrictModeHelper
import com.focusflow.local.core.Constants
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EmergencyExitController(
    private val scope: CoroutineScope,
    private val uiState: MutableStateFlow<FocusUiState>
) {
    private var countdownJob: Job? = null

    fun open() {
        countdownJob?.cancel()
        uiState.update {
            it.copy(
                showEmergencyExitDialog = true,
                emergencyExitInput = "",
                emergencyExitSentenceMatched = false,
                emergencyExitRemainingSeconds = Constants.STRICT_EMERGENCY_WAIT_SECONDS
            )
        }
    }

    fun dismiss() {
        countdownJob?.cancel()
        uiState.update {
            it.copy(
                showEmergencyExitDialog = false,
                emergencyExitInput = "",
                emergencyExitSentenceMatched = false,
                emergencyExitRemainingSeconds = Constants.STRICT_EMERGENCY_WAIT_SECONDS
            )
        }
    }

    fun updateInput(input: String) {
        val matched = StrictModeHelper.isEmergencySentenceMatching(input)
        val wasMatched = uiState.value.emergencyExitSentenceMatched
        uiState.update { it.copy(emergencyExitInput = input, emergencyExitSentenceMatched = matched) }

        if (matched && !wasMatched) {
            startCountdown()
        } else if (!matched && wasMatched) {
            countdownJob?.cancel()
            uiState.update {
                it.copy(emergencyExitRemainingSeconds = Constants.STRICT_EMERGENCY_WAIT_SECONDS)
            }
        }
    }

    fun canConfirmExit(): Boolean {
        val state = uiState.value
        return state.emergencyExitSentenceMatched && state.emergencyExitRemainingSeconds <= 0
    }

    fun cancelCountdown() {
        countdownJob?.cancel()
    }

    private fun startCountdown() {
        countdownJob?.cancel()
        uiState.update {
            it.copy(emergencyExitRemainingSeconds = Constants.STRICT_EMERGENCY_WAIT_SECONDS)
        }
        countdownJob = scope.launch {
            var remaining = Constants.STRICT_EMERGENCY_WAIT_SECONDS
            while (remaining > 0) {
                delay(Constants.MILLIS_PER_SECOND)
                remaining -= 1
                uiState.update { it.copy(emergencyExitRemainingSeconds = remaining) }
            }
        }
    }
}
