/*
 * File: app/src/main/java/com/focusflow/local/youtube/LinkParser.kt
 * Purpose: Parses user input into a YouTube playlist ID or channel ID (rejecting @handles).
 * Called by: YouTubeRepository, YouTubeViewModel, and LinkParserTest.
 * What can break it: YouTube URL query shapes can vary; invalid strings return ParseResult.Invalid.
 */
package com.focusflow.local.youtube

import com.focusflow.local.core.Constants

sealed class YouTubeSource {
    abstract val id: String
    abstract val rssUrl: String

    data class Playlist(override val id: String) : YouTubeSource() {
        override val rssUrl: String = "${Constants.YOUTUBE_RSS_PLAYLIST_URL}$id"
    }

    data class Channel(override val id: String) : YouTubeSource() {
        override val rssUrl: String = "${Constants.YOUTUBE_RSS_CHANNEL_URL}$id"
    }
}

sealed class LinkParseResult {
    data class Valid(val source: YouTubeSource) : LinkParseResult()
    data object HandleNotSupported : LinkParseResult()
    data object Invalid : LinkParseResult()
}

object LinkParser {

    private val channelIdRegex = Regex("^UC[A-Za-z0-9_-]{22}$")
    private val playlistIdRegex = Regex("^(PL|UU|FL|LL|OLAK5uy_)[A-Za-z0-9_-]{10,}$")
    private val listQueryParamRegex = Regex("[?&]list=([A-Za-z0-9_-]+)")
    private val channelUrlRegex = Regex("youtube\\.com/channel/(UC[A-Za-z0-9_-]{22})")

    fun parse(rawInput: String): LinkParseResult {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) {
            return LinkParseResult.Invalid
        }
        if (trimmed.startsWith("@") || trimmed.contains("/@")) {
            return LinkParseResult.HandleNotSupported
        }

        // Playlist URL (?list=...)
        val listMatch = listQueryParamRegex.find(trimmed)
        if (listMatch != null) {
            val playlistId = listMatch.groupValues[1]
            if (playlistId.length >= 10) {
                return LinkParseResult.Valid(YouTubeSource.Playlist(playlistId))
            }
        }

        // Channel URL (/channel/UC...)
        val channelUrlMatch = channelUrlRegex.find(trimmed)
        if (channelUrlMatch != null) {
            return LinkParseResult.Valid(YouTubeSource.Channel(channelUrlMatch.groupValues[1]))
        }

        // Bare channel ID (UC...)
        if (channelIdRegex.matches(trimmed)) {
            return LinkParseResult.Valid(YouTubeSource.Channel(trimmed))
        }

        // Bare playlist ID (PL..., UU..., etc.)
        if (playlistIdRegex.matches(trimmed)) {
            return LinkParseResult.Valid(YouTubeSource.Playlist(trimmed))
        }

        return LinkParseResult.Invalid
    }
}
