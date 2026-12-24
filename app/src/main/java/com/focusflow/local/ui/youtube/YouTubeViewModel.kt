/*
 * File: app/src/main/java/com/focusflow/local/ui/youtube/YouTubeViewModel.kt
 * Purpose: Coordinates YouTube RSS sync, playlist selection, and study player progress saving.
 * Called by: MainActivity and YouTubeScreen.
 * What can break it: Network sync must stay off the main thread (handled by YouTubeRepository).
 */
package com.focusflow.local.ui.youtube

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.focusflow.local.data.StudyVideo
import com.focusflow.local.youtube.LinkParseResult
import com.focusflow.local.youtube.LinkParser
import com.focusflow.local.youtube.YouTubeRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class YouTubeViewModel(
    private val repository: YouTubeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(YouTubeUiState())
    val uiState: StateFlow<YouTubeUiState> = _uiState.asStateFlow()

    private var videosJob: Job? = null

    init {
        observePlaylists()
    }

    fun updateInput(text: String) {
        _uiState.update { it.copy(inputText = text, errorType = null) }
    }

    fun addAndSyncFromInput() {
        val raw = _uiState.value.inputText
        when (val parsed = LinkParser.parse(raw)) {
            LinkParseResult.HandleNotSupported -> {
                _uiState.update { it.copy(errorType = YouTubeErrorType.HANDLE_NOT_SUPPORTED) }
            }
            LinkParseResult.Invalid -> {
                _uiState.update { it.copy(errorType = YouTubeErrorType.INVALID_LINK) }
            }
            is LinkParseResult.Valid -> {
                viewModelScope.launch {
                    _uiState.update { it.copy(isLoading = true, errorType = null) }
                    val result = repository.syncSource(parsed.source)
                    result.onSuccess { playlistId ->
                        _uiState.update { it.copy(inputText = "", isLoading = false) }
                        selectPlaylist(playlistId)
                    }.onFailure {
                        _uiState.update {
                            it.copy(isLoading = false, errorType = YouTubeErrorType.NETWORK_FAILED)
                        }
                    }
                }
            }
        }
    }

    fun selectPlaylist(playlistId: String) {
        _uiState.update { it.copy(selectedPlaylistId = playlistId, errorType = null) }
        videosJob?.cancel()
        videosJob = viewModelScope.launch {
            repository.observeVideos(playlistId).collect { list ->
                _uiState.update { it.copy(videos = list) }
            }
        }
    }

    fun refreshSelectedPlaylist() {
        val playlistId = _uiState.value.selectedPlaylistId ?: return
        val parsed = LinkParser.parse(playlistId)
        if (parsed !is LinkParseResult.Valid) {
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorType = null) }
            val result = repository.syncSource(parsed.source)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorType = if (result.isFailure) YouTubeErrorType.NETWORK_FAILED else null
                )
            }
        }
    }

    fun openVideo(video: StudyVideo) {
        _uiState.update { it.copy(playingVideo = video) }
    }

    fun closePlayer() {
        _uiState.update { it.copy(playingVideo = null) }
    }

    fun saveVideoProgress(video: StudyVideo, positionSec: Int) {
        viewModelScope.launch {
            repository.savePosition(video.playlistId, video.videoId, positionSec)
        }
    }

    fun markVideoWatched(video: StudyVideo) {
        viewModelScope.launch {
            repository.markWatched(video.playlistId, video.videoId)
        }
    }

    private fun observePlaylists() {
        viewModelScope.launch {
            repository.observePlaylists().collect { list ->
                _uiState.update { it.copy(playlists = list) }
                if (_uiState.value.selectedPlaylistId == null && list.isNotEmpty()) {
                    selectPlaylist(list.first().playlistId)
                }
            }
        }
    }

    class Factory(
        private val repository: YouTubeRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return YouTubeViewModel(repository) as T
        }
    }
}
