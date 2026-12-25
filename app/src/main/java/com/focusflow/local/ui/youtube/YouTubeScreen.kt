/*
 * File: app/src/main/java/com/focusflow/local/ui/youtube/YouTubeScreen.kt
 * Purpose: Draws playlist sync controls, progress counts, offline states, video list, and PlayerScreen.
 * Called by: MainActivity when the YouTube tab is selected.
 * What can break it: Network or DB calls never happen directly here (Rule 8).
 */
package com.focusflow.local.ui.youtube

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.focusflow.local.R
import com.focusflow.local.data.StudyVideo
import com.focusflow.local.ui.components.FocusCard
import com.focusflow.local.ui.theme.FocusFlowColors
import com.focusflow.local.ui.theme.FocusFlowDimensions
import com.focusflow.local.youtube.PlayerScreen

@Composable
fun YouTubeScreen(
    uiState: YouTubeUiState,
    onInputChange: (String) -> Unit,
    onAddClick: () -> Unit,
    onSelectPlaylist: (String) -> Unit,
    onRefreshClick: () -> Unit,
    onVideoClick: (StudyVideo) -> Unit,
    onClosePlayer: () -> Unit,
    onProgressUpdate: (StudyVideo, Int) -> Unit,
    onMarkWatched: (StudyVideo) -> Unit,
    onBackToBlocking: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val activeVideo = uiState.playingVideo
    if (activeVideo != null) {
        PlayerScreen(
            video = activeVideo,
            onProgressUpdate = { pos -> onProgressUpdate(activeVideo, pos) },
            onMarkWatched = { onMarkWatched(activeVideo) },
            onClose = onClosePlayer,
            modifier = modifier
        )
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(FocusFlowDimensions.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(FocusFlowDimensions.SectionSpacing)
    ) {
        item {
            OutlinedButton(onClick = onBackToBlocking) {
                Text(stringResource(R.string.blocking_back_to_blocking))
            }
        }

        item {
            Text(
                text = stringResource(R.string.youtube_screen_title),
                style = MaterialTheme.typography.headlineMedium,
                color = FocusFlowColors.TextPrimary
            )
        }

        item {
            FocusCard {
                OutlinedTextField(
                    value = uiState.inputText,
                    onValueChange = onInputChange,
                    label = { Text(stringResource(R.string.youtube_input_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onAddClick, enabled = !uiState.isLoading) {
                        Text(stringResource(R.string.youtube_add_btn))
                    }
                    if (uiState.selectedPlaylistId != null) {
                        OutlinedButton(onClick = onRefreshClick, enabled = !uiState.isLoading) {
                            Text(stringResource(R.string.youtube_refresh_btn))
                        }
                    }
                }
                if (uiState.isLoading) {
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Text(
                        text = stringResource(R.string.youtube_loading),
                        style = MaterialTheme.typography.labelMedium,
                        color = FocusFlowColors.TextSecondary
                    )
                }
                val errorRes = when (uiState.errorType) {
                    YouTubeErrorType.HANDLE_NOT_SUPPORTED -> R.string.youtube_error_handle
                    YouTubeErrorType.INVALID_LINK -> R.string.youtube_error_invalid_link
                    YouTubeErrorType.NETWORK_FAILED -> R.string.youtube_error_network
                    null -> null
                }
                if (errorRes != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(errorRes),
                        style = MaterialTheme.typography.labelMedium,
                        color = FocusFlowColors.StrictRed
                    )
                }
            }
        }

        if (uiState.playlists.isNotEmpty()) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(uiState.playlists, key = { it.playlistId }) { playlist ->
                        FilterChip(
                            selected = playlist.playlistId == uiState.selectedPlaylistId,
                            onClick = { onSelectPlaylist(playlist.playlistId) },
                            label = { Text(playlist.title) }
                        )
                    }
                }
            }

            item {
                val watchedCount = uiState.videos.count { it.isWatched }
                Text(
                    text = stringResource(R.string.youtube_progress_label, watchedCount, uiState.videos.size),
                    style = MaterialTheme.typography.labelMedium,
                    color = FocusFlowColors.FocusGreen
                )
            }
        } else {
            item {
                Text(
                    text = stringResource(R.string.youtube_empty_playlists),
                    style = MaterialTheme.typography.bodyMedium,
                    color = FocusFlowColors.TextSecondary
                )
            }
        }

        if (uiState.selectedPlaylistId != null && uiState.videos.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.youtube_empty_videos),
                    style = MaterialTheme.typography.bodyMedium,
                    color = FocusFlowColors.TextSecondary
                )
            }
        } else {
            items(uiState.videos, key = { "${it.playlistId}_${it.videoId}" }) { video ->
                FocusCard(modifier = Modifier.clickable { onVideoClick(video) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = video.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = FocusFlowColors.TextPrimary
                            )
                            Text(
                                text = video.channelName,
                                style = MaterialTheme.typography.labelMedium,
                                color = FocusFlowColors.TextSecondary
                            )
                        }
                        if (video.isWatched) {
                            Text(
                                text = stringResource(R.string.youtube_watched_badge),
                                style = MaterialTheme.typography.labelMedium,
                                color = FocusFlowColors.FocusGreen
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = stringResource(R.string.youtube_offline_note),
                style = MaterialTheme.typography.labelMedium,
                color = FocusFlowColors.FocusGreen
            )
        }
    }
}
