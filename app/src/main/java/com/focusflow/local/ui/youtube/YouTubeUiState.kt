/*
 * File: app/src/main/java/com/focusflow/local/ui/youtube/YouTubeUiState.kt
 * Purpose: Holds immutable UI state for the YouTube Study tab.
 * Called by: YouTubeViewModel and YouTubeScreen.
 * What can break it: Keeping mutable lists here stops Compose from updating.
 */
package com.focusflow.local.ui.youtube

import com.focusflow.local.data.SavedPlaylist
import com.focusflow.local.data.StudyVideo

enum class YouTubeErrorType {
    HANDLE_NOT_SUPPORTED,
    INVALID_LINK,
    NETWORK_FAILED
}

data class YouTubeUiState(
    val inputText: String = "",
    val playlists: List<SavedPlaylist> = emptyList(),
    val selectedPlaylistId: String? = null,
    val videos: List<StudyVideo> = emptyList(),
    val playingVideo: StudyVideo? = null,
    val isLoading: Boolean = false,
    val errorType: YouTubeErrorType? = null
)
