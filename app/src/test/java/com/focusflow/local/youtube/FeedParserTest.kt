/*
 * File: app/src/test/java/com/focusflow/local/youtube/FeedParserTest.kt
 * Purpose: Unit tests FeedParser against a sample YouTube RSS Atom XML feed.
 * Called by: ./gradlew testDebugUnitTest.
 * What can break it: Changing XML namespace handling or element names breaks feed syncing.
 */
package com.focusflow.local.youtube

import org.junit.Assert.assertEquals
import org.junit.Test

class FeedParserTest {

    @Test
    fun parsesTitleAndEntries() {
        val sampleXml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <feed xmlns:yt="http://www.youtube.com/xml/schemas/2015" xmlns="http://www.w3.org/2005/Atom">
              <title>Study Playlist</title>
              <entry>
                <yt:videoId>abc123XYZ00</yt:videoId>
                <title>Linear Algebra Lesson 1</title>
                <author>
                  <name>Math Channel</name>
                </author>
              </entry>
              <entry>
                <yt:videoId>def456UVW11</yt:videoId>
                <title>Linear Algebra Lesson 2</title>
                <author>
                  <name>Math Channel</name>
                </author>
              </entry>
            </feed>
        """.trimIndent()

        val feed = FeedParser.parseRssXml(sampleXml)
        assertEquals("Study Playlist", feed.title)
        assertEquals(2, feed.videos.size)
        assertEquals("abc123XYZ00", feed.videos[0].videoId)
        assertEquals("Linear Algebra Lesson 1", feed.videos[0].title)
        assertEquals("Math Channel", feed.videos[0].channelName)
        assertEquals(0, feed.videos[0].position)
        assertEquals(1, feed.videos[1].position)
    }
}
