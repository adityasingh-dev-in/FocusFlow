/*
 * File: app/src/main/java/com/focusflow/local/blocking/ChannelFilter.kt
 * Purpose: Compares the visible YouTube channel name against the user's allowed list in memory.
 * Called by: FocusAccessibilityService and ChannelFilterTest.
 * What can break it: Never log, store, or send channel text read from the screen (Rule 11).
 */
package com.focusflow.local.blocking

import android.view.accessibility.AccessibilityNodeInfo
import com.focusflow.local.core.Constants

object ChannelFilter {

    private val subscribePrefixes = listOf(
        "Subscribe to ",
        "Unsubscribe from ",
        "Go to channel: ",
        "Go to channel "
    )

    fun isChannelAllowed(
        visibleChannelName: String?,
        allowedChannels: Set<String>
    ): Boolean {
        if (allowedChannels.isEmpty()) {
            // Do not lock the user out of YouTube until they actually add at least one allowed channel.
            return true
        }
        val candidate = visibleChannelName?.trim()
        if (candidate.isNullOrEmpty()) {
            // Normal home/search screens have no video player channel name — do not kick back.
            return true
        }
        return allowedChannels.any { allowed ->
            allowed.trim().equals(candidate, ignoreCase = true)
        }
    }

    /**
     * Pure Kotlin helper that extracts a channel name from YouTube accessibility labels
     * used on modern Litho watch pages where view IDs are often omitted.
     */
    fun extractChannelFromContentDescription(rawDescription: String?): String? {
        val desc = rawDescription?.trim() ?: return null
        if (desc.isEmpty()) {
            return null
        }
        for (prefix in subscribePrefixes) {
            if (desc.startsWith(prefix, ignoreCase = true)) {
                val extracted = desc.substring(prefix.length)
                    .trim()
                    .trimEnd('.')
                    .substringBefore(',')
                    .trim()
                if (extracted.isNotEmpty()) {
                    return extracted
                }
            }
        }
        return null
    }

    /**
     * Finds the active video's channel name strictly in memory, then discards it (Rule 11).
     * Checks known view IDs first, then falls back to accessibility labels when the watch
     * player is visible so newer YouTube builds without owner_text IDs still work.
     */
    fun findChannelNameInMemory(
        root: AccessibilityNodeInfo?,
        maxNodes: Int = 220
    ): String? {
        if (root == null) {
            return null
        }

        // Fast path: check known resource IDs.
        for (viewId in Constants.YOUTUBE_CHANNEL_NAME_VIEW_IDS) {
            val matches = root.findAccessibilityNodeInfosByViewId(viewId)
            val text = matches.firstOrNull()?.text?.toString()?.trim()
            if (!text.isNullOrEmpty()) {
                return text
            }
        }

        // Only run the fallback label scan when a video watch player is actually open,
        // so home/subscription feed screens are never falsely kicked back.
        val isWatchPlayerVisible = Constants.YOUTUBE_WATCH_PLAYER_VIEW_IDS.any { playerId ->
            root.findAccessibilityNodeInfosByViewId(playerId).isNotEmpty()
        }
        if (!isWatchPlayerVisible) {
            return null
        }

        val stack = ArrayDeque<AccessibilityNodeInfo>()
        stack.add(root)
        var visited = 0

        while (stack.isNotEmpty() && visited < maxNodes) {
            val node = stack.removeLast()
            visited += 1
            val fromDescription = extractChannelFromContentDescription(
                node.contentDescription?.toString()
            )
            if (!fromDescription.isNullOrEmpty()) {
                return fromDescription
            }
            for (i in 0 until node.childCount) {
                val child = node.getChild(i) ?: continue
                stack.add(child)
            }
        }
        return null
    }
}
