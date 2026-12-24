/*
 * File: app/src/test/java/com/focusflow/local/youtube/LinkParserTest.kt
 * Purpose: Unit tests LinkParser for playlist URLs, playlist IDs, channel IDs, and rejected @handles.
 * Called by: ./gradlew testDebugUnitTest.
 * What can break it: Loosening regex checks could let unsupported @handles pass through.
 */
package com.focusflow.local.youtube

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LinkParserTest {

    @Test
    fun parsesPlaylistUrl() {
        val result = LinkParser.parse("https://www.youtube.com/playlist?list=PL1234567890abcdef")
        assertTrue(result is LinkParseResult.Valid)
        val source = (result as LinkParseResult.Valid).source
        assertTrue(source is YouTubeSource.Playlist)
        assertEquals("PL1234567890abcdef", source.id)
    }

    @Test
    fun parsesBarePlaylistId() {
        val result = LinkParser.parse("PL1234567890abcdef")
        assertTrue(result is LinkParseResult.Valid)
        assertEquals("PL1234567890abcdef", (result as LinkParseResult.Valid).source.id)
    }

    @Test
    fun parsesBareChannelId() {
        val id = "UC" + "a".repeat(22)
        val result = LinkParser.parse(id)
        assertTrue(result is LinkParseResult.Valid)
        assertTrue((result as LinkParseResult.Valid).source is YouTubeSource.Channel)
        assertEquals(id, result.source.id)
    }

    @Test
    fun rejectsHandlesClearly() {
        assertEquals(LinkParseResult.HandleNotSupported, LinkParser.parse("@veritasium"))
        assertEquals(
            LinkParseResult.HandleNotSupported,
            LinkParser.parse("https://www.youtube.com/@veritasium")
        )
    }

    @Test
    fun rejectsRandomText() {
        assertEquals(LinkParseResult.Invalid, LinkParser.parse("not a link"))
        assertEquals(LinkParseResult.Invalid, LinkParser.parse(""))
    }
}
