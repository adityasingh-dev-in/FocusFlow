/*
 * File: app/src/main/java/com/focusflow/local/ui/limits/LimitsScreen.kt
 * Purpose: Draws the App Limits tab by composing permission, whitelist, website, and app-row sections.
 * Called by: MainActivity when the Limits tab is selected.
 * What can break it: Calling PackageManager or UsageStatsManager directly here violates Rule 8.
 */
package com.focusflow.local.ui.limits

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.focusflow.local.R
import com.focusflow.local.ui.components.FocusCard
import com.focusflow.local.ui.theme.FocusFlowColors
import com.focusflow.local.ui.theme.FocusFlowDimensions

@Composable
fun LimitsScreen(
    uiState: LimitsUiState,
    onSearchQueryChange: (String) -> Unit,
    onToggleWhitelistMode: () -> Unit,
    onToggleAdultBlocker: () -> Unit,
    onToggleBrowserStudyMode: () -> Unit,
    onBlockedSiteInputChange: (String) -> Unit,
    onAllowedSiteInputChange: (String) -> Unit,
    onAddBlockedSite: () -> Unit,
    onRemoveBlockedSite: (String) -> Unit,
    onAddAllowedSite: () -> Unit,
    onRemoveAllowedSite: (String) -> Unit,
    onUsageAccessClick: () -> Unit,
    onAccessibilityClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onAppInfoClick: () -> Unit,
    onDismissAccessibilityDialog: () -> Unit,
    onConfirmOpenAccessibility: () -> Unit,
    onSetLimitClick: (AppLimitItem) -> Unit,
    onToggleBlockInFocus: (AppLimitItem) -> Unit,
    onToggleDistracting: (AppLimitItem) -> Unit,
    onLimitTextChange: (String) -> Unit,
    onSaveLimit: () -> Unit,
    onClearLimit: () -> Unit,
    onDismissLimitDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val query = uiState.searchQuery.trim()
    val filteredApps = if (query.isEmpty()) {
        uiState.apps
    } else {
        uiState.apps.filter { app ->
            app.appName.contains(query, ignoreCase = true) ||
                app.packageName.contains(query, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(FocusFlowDimensions.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(FocusFlowDimensions.SectionSpacing)
    ) {
        item {
            Text(
                text = stringResource(R.string.limits_screen_title),
                style = MaterialTheme.typography.headlineMedium,
                color = FocusFlowColors.TextPrimary
            )
        }

        item {
            PermissionCardsSection(
                uiState = uiState,
                onUsageAccessClick = onUsageAccessClick,
                onAccessibilityClick = onAccessibilityClick,
                onNotificationsClick = onNotificationsClick,
                onAppInfoClick = onAppInfoClick
            )
        }

        if (uiState.settingsOpenError) {
            item {
                Text(
                    text = stringResource(R.string.limits_settings_open_error),
                    style = MaterialTheme.typography.labelMedium,
                    color = FocusFlowColors.StrictRed
                )
            }
        }

        item {
            FocusCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = stringResource(R.string.limits_whitelist_mode_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = FocusFlowColors.TextPrimary
                        )
                        Text(
                            text = stringResource(R.string.limits_whitelist_mode_desc),
                            style = MaterialTheme.typography.labelMedium,
                            color = FocusFlowColors.TextSecondary
                        )
                    }
                    FilterChip(
                        selected = uiState.whitelistModeEnabled,
                        onClick = onToggleWhitelistMode,
                        label = {
                            Text(
                                stringResource(
                                    if (uiState.whitelistModeEnabled) R.string.limits_whitelist_on
                                    else R.string.limits_whitelist_off
                                )
                            )
                        }
                    )
                }
            }
        }

        item {
            WebsiteBlockerCard(
                uiState = uiState,
                onToggleAdultBlocker = onToggleAdultBlocker,
                onToggleBrowserStudyMode = onToggleBrowserStudyMode,
                onBlockedSiteInputChange = onBlockedSiteInputChange,
                onAllowedSiteInputChange = onAllowedSiteInputChange,
                onAddBlockedSite = onAddBlockedSite,
                onRemoveBlockedSite = onRemoveBlockedSite,
                onAddAllowedSite = onAddAllowedSite,
                onRemoveAllowedSite = onRemoveAllowedSite
            )
        }

        item {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                label = { Text(stringResource(R.string.limits_search_hint)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (!uiState.permissions.usageAccessGranted) {
            item {
                Text(
                    text = stringResource(R.string.limits_usage_missing_banner),
                    style = MaterialTheme.typography.labelMedium,
                    color = FocusFlowColors.TextSecondary
                )
            }
        }

        if (filteredApps.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.limits_apps_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = FocusFlowColors.TextSecondary
                )
            }
        } else {
            items(filteredApps, key = { it.packageName }) { app ->
                AppLimitRowCard(
                    item = app,
                    onSetLimitClick = { onSetLimitClick(app) },
                    onToggleBlockInFocus = { onToggleBlockInFocus(app) },
                    onToggleDistracting = { onToggleDistracting(app) }
                )
            }
        }

        item {
            Text(
                text = stringResource(R.string.limits_safety_note),
                style = MaterialTheme.typography.labelMedium,
                color = FocusFlowColors.FocusGreen
            )
        }
    }

    if (uiState.showAccessibilityExplanationDialog) {
        AccessibilityExplanationDialog(
            onConfirm = onConfirmOpenAccessibility,
            onDismiss = onDismissAccessibilityDialog
        )
    }

    val editing = uiState.editingApp
    if (editing != null) {
        DailyLimitDialog(
            appName = editing.appName,
            limitText = uiState.editingLimitText,
            isError = uiState.editingLimitError,
            hasExistingLimit = editing.dailyLimitMinutes != null,
            onTextChange = onLimitTextChange,
            onSave = onSaveLimit,
            onClear = onClearLimit,
            onDismiss = onDismissLimitDialog
        )
    }
}
