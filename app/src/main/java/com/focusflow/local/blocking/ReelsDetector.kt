/*
 * File: app/src/main/java/com/focusflow/local/blocking/ReelsDetector.kt
 * Purpose: Detects Shorts/Reels/Spotlight players by exact view ID (never plain text like "shorts").
 * Called by: FocusAccessibilityService and ReelsDetectorTest.
 * What can break it: App updates can rename view IDs; keep IDs in Constants.kt so they are easy to update.
 */
package com.focusflow.local.blocking

import android.view.accessibility.AccessibilityNodeInfo
import com.focusflow.local.core.Constants

data class ReelsToggles(
    val blockYouTubeShorts: Boolean = false,
    val blockInstagramReels: Boolean = false,
    val blockSnapchatSpotlight: Boolean = false,
    val blockFacebookReels: Boolean = false
)

object ReelsDetector {

    /**
     * Pure Kotlin matcher so JVM unit tests can verify detection without AccessibilityNodeInfo.
     */
    fun shouldNavigateBack(
        packageName: String,
        visibleViewIds: Set<String>,
        toggles: ReelsToggles,
        lastBackActionMs: Long,
        nowMs: Long
    ): Boolean {
        if ((nowMs - lastBackActionMs) < Constants.SHORTS_BACK_DEBOUNCE_MS) {
            return false
        }
        val targetIds = when (packageName) {
            Constants.PKG_YOUTUBE -> if (toggles.blockYouTubeShorts) {
                Constants.YOUTUBE_SHORTS_PLAYER_VIEW_IDS
            } else {
                return false
            }
            Constants.PKG_INSTAGRAM -> if (toggles.blockInstagramReels) {
                Constants.INSTAGRAM_REELS_PLAYER_VIEW_IDS
            } else {
                return false
            }
            Constants.PKG_SNAPCHAT -> if (toggles.blockSnapchatSpotlight) {
                Constants.SNAPCHAT_SPOTLIGHT_PLAYER_VIEW_IDS
            } else {
                return false
            }
            Constants.PKG_FACEBOOK -> if (toggles.blockFacebookReels) {
                Constants.FACEBOOK_REELS_PLAYER_VIEW_IDS
            } else {
                return false
            }
            else -> return false
        }
        return visibleViewIds.any { id -> targetIds.contains(id) }
    }

    /**
     * Collects only resource view IDs (never screen text!) in memory, then discards them (Rule 11).
     */
    fun collectViewIds(root: AccessibilityNodeInfo?, maxNodes: Int = 120): Set<String> {
        if (root == null) {
            return emptySet()
        }
        val collected = mutableSetOf<String>()
        val stack = ArrayDeque<AccessibilityNodeInfo>()
        stack.add(root)
        var visited = 0

        while (stack.isNotEmpty() && visited < maxNodes) {
            val node = stack.removeLast()
            visited += 1
            node.viewIdResourceName?.takeIf { it.isNotBlank() }?.let { collected.add(it) }
            for (i in 0 until node.childCount) {
                val child = node.getChild(i) ?: continue
                stack.add(child)
            }
        }
        return collected
    }
}
