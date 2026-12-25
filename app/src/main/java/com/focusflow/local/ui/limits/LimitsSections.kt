/*
 * File: app/src/main/java/com/focusflow/local/ui/limits/LimitsSections.kt
 * Purpose: Reusable section cards for LimitsScreen (permissions, website blocker, app limit rows).
 * Called by: LimitsScreen.
 * What can break it: Keeping these separate keeps LimitsScreen.kt short and readable (Rule 2).
 */
package com.focusflow.local.ui.limits

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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

@Composable
fun PermissionCardsSection(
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
fun WebsiteBlockerCard(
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
        SiteInputRow(
            value = uiState.blockedSiteInput,
            label = stringResource(R.string.limits_blocked_site_label),
            domains = uiState.blockedSites,
            onValueChange = onBlockedSiteInputChange,
            onAdd = onAddBlockedSite,
            onRemove = onRemoveBlockedSite
        )
        Spacer(modifier = Modifier.height(8.dp))
        SiteInputRow(
            value = uiState.allowedSiteInput,
            label = stringResource(R.string.limits_allowed_site_label),
            domains = uiState.allowedSites,
            onValueChange = onAllowedSiteInputChange,
            onAdd = onAddAllowedSite,
            onRemove = onRemoveAllowedSite
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SiteInputRow(
    value: String,
    label: String,
    domains: List<String>,
    onValueChange: (String) -> Unit,
    onAdd: () -> Unit,
    onRemove: (String) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
        Button(onClick = onAdd) {
            Text(stringResource(R.string.limits_site_add))
        }
    }
    if (domains.isNotEmpty()) {
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            domains.forEach { domain ->
                InputChip(
                    selected = true,
                    onClick = { onRemove(domain) },
                    label = { Text(domain) }
                )
            }
        }
    }
}

@Composable
fun AppLimitRowCard(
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
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = item.blockInFocus,
                    onClick = onToggleBlockInFocus,
                    modifier = Modifier.weight(1f),
                    label = {
                        Text(
                            text = stringResource(R.string.limits_block_in_focus),
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            maxLines = 1
                        )
                    }
                )
                FilterChip(
                    selected = item.isDistracting,
                    onClick = onToggleDistracting,
                    modifier = Modifier.weight(1f),
                    label = {
                        Text(
                            text = stringResource(R.string.limits_distracting),
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            maxLines = 1
                        )
                    }
                )
            }
        }
    }
}
