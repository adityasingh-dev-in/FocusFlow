/*
 * File: app/src/main/java/com/focusflow/local/ui/limits/LimitsScreen.kt
 * Purpose: Draws permission cards, Android 13+ restricted-setting help, and the app limits list.
 * Called by: MainActivity when the Limits tab is selected.
 * What can break it: Calling PackageManager or UsageStatsManager directly here violates Rule 8.
 */
package com.focusflow.local.ui.limits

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.focusflow.local.R
import com.focusflow.local.ui.components.FocusCard
import com.focusflow.local.ui.theme.FocusFlowColors
import com.focusflow.local.ui.theme.FocusFlowDimensions

@OptIn(ExperimentalLayoutApi::class)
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
                                    if (uiState.whitelistModeEnabled) {
                                        R.string.limits_whitelist_on
                                    } else {
                                        R.string.limits_whitelist_off
                                    }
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

@Composable
private fun PermissionCardsSection(
    uiState: LimitsUiState,
    onUsageAccessClick: () -> Unit,
    onAccessibilityClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onAppInfoClick: () -> Unit
) {
    FocusCard {
        Text(
            text = stringResource(R.string.limits_permissions_title),
            style = MaterialTheme.typography.titleMedium,
            color = FocusFlowColors.TextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        PermissionRow(
            title = stringResource(R.string.limits_perm_usage_title),
            description = stringResource(R.string.limits_perm_usage_desc),
            granted = uiState.permissions.usageAccessGranted,
            onOpenClick = onUsageAccessClick
        )
        Spacer(modifier = Modifier.height(8.dp))
        PermissionRow(
            title = stringResource(R.string.limits_perm_accessibility_title),
            description = stringResource(R.string.limits_perm_accessibility_desc),
            granted = uiState.permissions.accessibilityEnabled,
            onOpenClick = onAccessibilityClick
        )
        Spacer(modifier = Modifier.height(8.dp))
        PermissionRow(
            title = stringResource(R.string.limits_perm_notifications_title),
            description = stringResource(R.string.limits_perm_notifications_desc),
            granted = uiState.permissions.notificationsGranted,
            onOpenClick = onNotificationsClick
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = stringResource(R.string.limits_restricted_help_title),
                    style = MaterialTheme.typography.labelMedium,
                    color = FocusFlowColors.TextPrimary
                )
                Text(
                    text = stringResource(R.string.limits_restricted_help_body),
                    style = MaterialTheme.typography.labelMedium,
                    color = FocusFlowColors.TextSecondary
                )
            }
            TextButton(onClick = onAppInfoClick) {
                Text(stringResource(R.string.limits_open_app_info))
            }
        }
    }
}

@Composable
private fun PermissionRow(
    title: String,
    description: String,
    granted: Boolean,
    onOpenClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = "$title · ${stringResource(if (granted) R.string.limits_perm_granted else R.string.limits_perm_missing)}",
                style = MaterialTheme.typography.bodyMedium,
                color = if (granted) FocusFlowColors.FocusGreen else FocusFlowColors.StrictRed
            )
            Text(
                text = description,
                style = MaterialTheme.typography.labelMedium,
                color = FocusFlowColors.TextSecondary
            )
        }
        OutlinedButton(onClick = onOpenClick) {
            Text(stringResource(R.string.limits_perm_open_settings))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WebsiteBlockerCard(
    uiState: LimitsUiState,
    onToggleAdultBlocker: () -> Unit,
    onToggleBrowserStudyMode: () -> Unit,
    onBlockedSiteInputChange: (String) -> Unit,
    onAllowedSiteInputChange: (String) -> Unit,
    onAddBlockedSite: () -> Unit,
    onRemoveBlockedSite: (String) -> Unit,
    onAddAllowedSite: () -> Unit,
    onRemoveAllowedSite: (String) -> Unit
) {
    FocusCard {
        Text(
            text = stringResource(R.string.limits_web_title),
            style = MaterialTheme.typography.titleMedium,
            color = FocusFlowColors.TextPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        FilterChip(
            selected = uiState.adultSiteBlockerEnabled,
            onClick = onToggleAdultBlocker,
            label = { Text(stringResource(R.string.limits_adult_toggle)) }
        )
        Spacer(modifier = Modifier.height(4.dp))
        FilterChip(
            selected = uiState.browserStudyModeEnabled,
            onClick = onToggleBrowserStudyMode,
            label = { Text(stringResource(R.string.limits_browser_study_toggle)) }
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.limits_adult_note),
            style = MaterialTheme.typography.labelMedium,
            color = FocusFlowColors.TextSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = uiState.blockedSiteInput,
                onValueChange = onBlockedSiteInputChange,
                label = { Text(stringResource(R.string.limits_blocked_site_label)) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(onClick = onAddBlockedSite) {
                Text(stringResource(R.string.limits_site_add))
            }
        }
        if (uiState.blockedSites.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                uiState.blockedSites.forEach { domain ->
                    InputChip(
                        selected = true,
                        onClick = { onRemoveBlockedSite(domain) },
                        label = { Text(domain) }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = uiState.allowedSiteInput,
                onValueChange = onAllowedSiteInputChange,
                label = { Text(stringResource(R.string.limits_allowed_site_label)) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(onClick = onAddAllowedSite) {
                Text(stringResource(R.string.limits_site_add))
            }
        }
        if (uiState.allowedSites.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                uiState.allowedSites.forEach { domain ->
                    InputChip(
                        selected = true,
                        onClick = { onRemoveAllowedSite(domain) },
                        label = { Text(domain) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AppLimitRowCard(
    item: AppLimitItem,
    onSetLimitClick: () -> Unit,
    onToggleBlockInFocus: () -> Unit,
    onToggleDistracting: () -> Unit
) {
    FocusCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = item.appName,
                    style = MaterialTheme.typography.titleMedium,
                    color = FocusFlowColors.TextPrimary
                )
                val limitLabel = item.dailyLimitMinutes?.let {
                    stringResource(R.string.limits_cap_value, it)
                } ?: stringResource(R.string.limits_cap_none)
                Text(
                    text = "${stringResource(R.string.limits_used_today, item.usedMinutesToday)} · $limitLabel",
                    style = MaterialTheme.typography.labelMedium,
                    color = FocusFlowColors.TextSecondary
                )
            }
            if (!item.isProtected) {
                OutlinedButton(onClick = onSetLimitClick) {
                    Text(stringResource(R.string.limits_set_cap))
                }
            }
        }
        if (item.isProtected) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.limits_protected_badge),
                style = MaterialTheme.typography.labelMedium,
                color = FocusFlowColors.FocusGreen
            )
        } else {
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = item.blockInFocus,
                    onClick = onToggleBlockInFocus,
                    label = { Text(stringResource(R.string.limits_block_in_focus)) }
                )
                FilterChip(
                    selected = item.isDistracting,
                    onClick = onToggleDistracting,
                    label = { Text(stringResource(R.string.limits_distracting)) }
                )
            }
        }
    }
}
