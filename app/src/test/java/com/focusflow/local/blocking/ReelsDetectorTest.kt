/*
 * File: app/src/test/java/com/focusflow/local/blocking/ReelsDetectorTest.kt
 * Purpose: Unit tests ReelsDetector view-ID matching, per-app toggles, and 1.5s debounce.
 * Called by: ./gradlew testDebugUnitTest.
 * What can break it: Matching plain words instead of player view IDs would falsely block normal screens.
 */
package com.focusflow.local.blocking

import com.focusflow.local.core.Constants
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReelsDetectorTest {

    @Test
    fun blocksYouTubeShortsPlayerViewIdWhenEnabled() {
        val result = ReelsDetector.shouldNavigateBack(
            packageName = Constants.PKG_YOUTUBE,
            visibleViewIds = setOf("com.google.android.youtube:id/reel_player_page_container"),
            toggles = ReelsToggles(blockYouTubeShorts = true),
            lastBackActionMs = 0L,
            nowMs = 5_000L
        )
        assertTrue(result)
    }

    @Test
    fun doesNotBlockNormalYouTubeMenuScreens() {
        val result = ReelsDetector.shouldNavigateBack(
            packageName = Constants.PKG_YOUTUBE,
            visibleViewIds = setOf("com.google.android.youtube:id/pivot_bar", "shorts_tab_label"),
            toggles = ReelsToggles(blockYouTubeShorts = true),
            lastBackActionMs = 0L,
            nowMs = 5_000L
        )
        assertFalse(result)
    }

    @Test
    fun respectsPerAppToggleAndDebounce() {
        val togglesOff = ReelsToggles(blockInstagramReels = false)
        assertFalse(
            ReelsDetector.shouldNavigateBack(
                packageName = Constants.PKG_INSTAGRAM,
                visibleViewIds = setOf("com.instagram.android:id/clips_viewer_view_pager"),
                toggles = togglesOff,
                lastBackActionMs = 0L,
                nowMs = 5_000L
            )
        )
        val debounced = ReelsDetector.shouldNavigateBack(
            packageName = Constants.PKG_INSTAGRAM,
            visibleViewIds = setOf("com.instagram.android:id/clips_viewer_view_pager"),
            toggles = ReelsToggles(blockInstagramReels = true),
            lastBackActionMs = 4_000L,
            nowMs = 5_000L
        )
        assertFalse(debounced)
    }
}
