/*
 * File: app/src/test/java/com/focusflow/local/blocking/ChannelFilterTest.kt
 * Purpose: Unit tests ChannelFilter matching and safe defaults on empty lists or non-player screens.
 * Called by: ./gradlew testDebugUnitTest.
 * What can break it: Blocking null channel names would kick users out of YouTube search/home.
 */
package com.focusflow.local.blocking

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChannelFilterTest {

    @Test
    fun emptyAllowedListAllowsEverything() {
        assertTrue(ChannelFilter.isChannelAllowed("Any Channel", emptySet()))
    }

    @Test
    fun nullChannelNameAllowsHomeAndSearchScreens() {
        assertTrue(ChannelFilter.isChannelAllowed(null, setOf("MIT OpenCourseWare")))
    }

    @Test
    fun allowsListedChannelCaseInsensitively() {
        assertTrue(ChannelFilter.isChannelAllowed("mit opencourseware", setOf("MIT OpenCourseWare")))
    }

    @Test
    fun blocksUnlistedChannelWhenAllowedListExists() {
        assertFalse(ChannelFilter.isChannelAllowed("Random Vlogs", setOf("MIT OpenCourseWare")))
    }

    @Test
    fun extractsChannelNameFromYouTubeAccessibilityLabels() {
        assertEquals(
            "MIT OpenCourseWare",
            ChannelFilter.extractChannelFromContentDescription("Subscribe to MIT OpenCourseWare.")
        )
        assertEquals(
            "3Blue1Brown",
            ChannelFilter.extractChannelFromContentDescription("Unsubscribe from 3Blue1Brown")
        )
        assertEquals(
            "Veritasium",
            ChannelFilter.extractChannelFromContentDescription("Go to channel Veritasium, 16M subscribers")
        )
        assertEquals(null, ChannelFilter.extractChannelFromContentDescription("Home"))
    }
}
