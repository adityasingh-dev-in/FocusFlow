/*
 * File: app/src/main/java/com/focusflow/local/youtube/YouTubeRepository.kt
 * Purpose: Fetches public YouTube RSS feeds and merges them into Room without losing watched state.
 * Called by: FocusFlowApp and YouTubeViewModel.
 * What can break it: Offline or failing requests return Result.failure while keeping existing Room data.
 */
package com.focusflow.local.youtube

import android.util.Log
import com.focusflow.local.core.Constants
import com.focusflow.local.data.AppDao
import com.focusflow.local.data.SavedPlaylist
import com.focusflow.local.data.StudyVideo
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.xml.sax.SAXException

class YouTubeRepository(private val dao: AppDao) {

    fun observePlaylists(): Flow<List<SavedPlaylist>> = dao.observePlaylists()

    fun observeVideos(playlistId: String): Flow<List<StudyVideo>> {
        return dao.observeVideosForPlaylist(playlistId)
    }

    suspend fun syncSource(source: YouTubeSource): Result<String> = withContext(Dispatchers.IO) {
        try {
            val xml = fetchText(source.rssUrl)
            val parsed = FeedParser.parseRssXml(xml)
            val nowMs = System.currentTimeMillis()

            dao.insertPlaylistIfMissing(
                SavedPlaylist(
                    playlistId = source.id,
                    title = parsed.title,
                    addedAtMs = nowMs,
                    lastSyncedAtMs = nowMs
                )
            )

            // Insert new videos and update only metadata; NEVER overwrite isWatched or lastPositionSec.
            for (item in parsed.videos) {
                val insertedRow = dao.insertVideoIfMissing(
                    StudyVideo(
                        playlistId = source.id,
                        videoId = item.videoId,
                        title = item.title,
                        channelName = item.channelName,
                        position = item.position
                    )
                )
                if (insertedRow == -1L) {
                    dao.updateVideoMetadata(
                        playlistId = source.id,
                        videoId = item.videoId,
                        title = item.title,
                        channelName = item.channelName,
                        position = item.position
                    )
                }
            }
            Result.success(source.id)
        } catch (exception: IOException) {
            Log.w(TAG, "Network error syncing YouTube RSS for ${source.id}", exception)
            Result.failure(exception)
        } catch (exception: SAXException) {
            Log.w(TAG, "XML parse error syncing YouTube RSS for ${source.id}", exception)
            Result.failure(exception)
        }
    }

    suspend fun markWatched(playlistId: String, videoId: String) {
        dao.markVideoWatched(playlistId, videoId, System.currentTimeMillis())
    }

    suspend fun savePosition(playlistId: String, videoId: String, positionSec: Int) {
        if (positionSec >= 0) {
            dao.updateVideoPosition(playlistId, videoId, positionSec)
        }
    }

    private fun fetchText(urlString: String): String {
        val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = Constants.YOUTUBE_HTTP_TIMEOUT_MS
            readTimeout = Constants.YOUTUBE_HTTP_TIMEOUT_MS
        }
        return try {
            val code = connection.responseCode
            if (code !in 200..299) {
                throw IOException("HTTP $code while fetching feed")
            }
            connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    companion object {
        private const val TAG = "YouTubeRepository"
    }
}
