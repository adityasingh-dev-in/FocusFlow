/*
 * File: app/src/main/java/com/focusflow/local/ui/limits/LimitsUiState.kt
 * Purpose: Holds immutable UI state for the App Limits tab (permissions, app rows, dialogs).
 * Called by: LimitsViewModel and LimitsScreen.
 * What can break it: Using mutable collections prevents Compose from noticing updates.
 */
package com.focusflow.local.ui.limits

import com.focusflow.local.core.PermissionStatus

data class AppLimitItem(
    val packageName: String,
    val appName: String,
    val usedMinutesToday: Int,
    val dailyLimitMinutes: Int?,
    val blockInFocus: Boolean,
    val isDistracting: Boolean,
    val isProtected: Boolean
)

data class LimitsUiState(
    val permissions: PermissionStatus = PermissionStatus(),
    val whitelistModeEnabled: Boolean = false,
    val adultSiteBlockerEnabled: Boolean = true,
    val browserStudyModeEnabled: Boolean = false,
    val blockedSites: List<String> = emptyList(),
    val allowedSites: List<String> = emptyList(),
    val blockedSiteInput: String = "",
    val allowedSiteInput: String = "",
    val searchQuery: String = "",
    val apps: List<AppLimitItem> = emptyList(),
    val showAccessibilityExplanationDialog: Boolean = false,
    val editingApp: AppLimitItem? = null,
    val editingLimitText: String = "",
    val editingLimitError: Boolean = false,
    val settingsOpenError: Boolean = false
)
