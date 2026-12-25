/*
 * File: app/src/main/java/com/focusflow/local/ui/blocking/BlockingScreen.kt
 * Purpose: Unified tab containing all blocking controls (YouTube, Reels/Spotlight, websites, whitelist).
 * Called by: MainActivity when the Blocking tab is selected.
 * What can break it: Placing DB or system calls directly inside this composable violates Rule 8.
 */
package com.focusflow.local.ui.blocking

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.focusflow.local.R
import com.focusflow.local.data.Prefs
import com.focusflow.local.ui.components.FocusCard
import com.focusflow.local.ui.limits.LimitsUiState
import com.focusflow.local.ui.limits.WebsiteBlockerCard
import com.focusflow.local.ui.stats.StatsUiState
import com.focusflow.local.ui.theme.FocusFlowColors
import com.focusflow.local.ui.theme.FocusFlowDimensions

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BlockingScreen(
    statsUiState: StatsUiState,
    limitsUiState: LimitsUiState,
    onToggleReels: (String) -> Unit,
    onToggleYouTubeStudyMode: () -> Unit,
    onChannelInputChange: (String) -> Unit,
    onAddChannel: () -> Unit,
    onRemoveChannel: (String) -> Unit,
    onOpenStudyPlayer: () -> Unit,
    onToggleWhitelistMode: () -> Unit,
    onToggleAdultBlocker: () -> Unit,
    onToggleBrowserStudyMode: () -> Unit,
    onBlockedSiteInputChange: (String) -> Unit,
    onAllowedSiteInputChange: (String) -> Unit,
    onAddBlockedSite: () -> Unit,
    onRemoveBlockedSite: (String) -> Unit,
    onAddAllowedSite: () -> Unit,
    onRemoveAllowedSite: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primary,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(FocusFlowDimensions.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(FocusFlowDimensions.SectionSpacing)
    ) {
        Text(
            text = stringResource(R.string.blocking_screen_title),
            style = MaterialTheme.typography.headlineMedium,
            color = FocusFlowColors.TextPrimary
        )

        // --- YouTube blocking & Study Mode ---
        FocusCard {
            Text(
                text = stringResource(R.string.blocking_youtube_section_title),
                style = MaterialTheme.typography.titleMedium,
                color = FocusFlowColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            FilterChip(
                selected = statsUiState.blockYouTubeShorts,
                onClick = { onToggleReels(Prefs.KEY_BLOCK_YT_SHORTS) },
                modifier = Modifier.fillMaxWidth(),
                colors = chipColors,
                label = {
                    Text(
                        text = stringResource(R.string.stats_toggle_yt_shorts),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            )
            Spacer(modifier = Modifier.height(6.dp))
            FilterChip(
                selected = statsUiState.youTubeStudyModeEnabled,
                onClick = onToggleYouTubeStudyMode,
                modifier = Modifier.fillMaxWidth(),
                colors = chipColors,
                label = {
                    Text(
                        text = stringResource(R.string.stats_toggle_yt_study),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = statsUiState.channelInput,
                    onValueChange = onChannelInputChange,
                    label = { Text(stringResource(R.string.stats_channel_label)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = onAddChannel) {
                    Text(stringResource(R.string.stats_channel_add))
                }
            }
            if (statsUiState.allowedChannels.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    statsUiState.allowedChannels.forEach { channel ->
                        InputChip(
                            selected = true,
                            onClick = { onRemoveChannel(channel) },
                            label = { Text(channel) }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onOpenStudyPlayer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.blocking_open_study_player))
            }
        }

        // --- Instagram, Snapchat & Facebook Reels blocking ---
        FocusCard {
            Text(
                text = stringResource(R.string.blocking_reels_section_title),
                style = MaterialTheme.typography.titleMedium,
                color = FocusFlowColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = statsUiState.blockInstagramReels,
                    onClick = { onToggleReels(Prefs.KEY_BLOCK_IG_REELS) },
                    modifier = Modifier.weight(1f),
                    colors = chipColors,
                    label = {
                        Text(
                            text = stringResource(R.string.stats_toggle_ig_reels),
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                )
                FilterChip(
                    selected = statsUiState.blockSnapchatSpotlight,
                    onClick = { onToggleReels(Prefs.KEY_BLOCK_SNAP_SPOTLIGHT) },
                    modifier = Modifier.weight(1f),
                    colors = chipColors,
                    label = {
                        Text(
                            text = stringResource(R.string.stats_toggle_snap_spotlight),
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            FilterChip(
                selected = statsUiState.blockFacebookReels,
                onClick = { onToggleReels(Prefs.KEY_BLOCK_FB_REELS) },
                modifier = Modifier.fillMaxWidth(),
                colors = chipColors,
                label = {
                    Text(
                        text = stringResource(R.string.stats_toggle_fb_reels),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            )
        }

        // --- Whitelist mode ---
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
                    selected = limitsUiState.whitelistModeEnabled,
                    onClick = onToggleWhitelistMode,
                    colors = chipColors,
                    label = {
                        Text(
                            stringResource(
                                if (limitsUiState.whitelistModeEnabled) R.string.limits_whitelist_on
                                else R.string.limits_whitelist_off
                            )
                        )
                    }
                )
            }
        }

        // --- Websites & Adult-site blocker ---
        WebsiteBlockerCard(
            uiState = limitsUiState,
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
}
