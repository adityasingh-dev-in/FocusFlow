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
     * Reads only the node matching YouTube's channel-name view ID in memory, then discards it.
     */
    fun findChannelNameInMemory(root: AccessibilityNodeInfo?): String? {
        if (root == null) {
            return null
        }
        for (viewId in Constants.YOUTUBE_CHANNEL_NAME_VIEW_IDS) {
            val matches = root.findAccessibilityNodeInfosByViewId(viewId)
            val text = matches.firstOrNull()?.text?.toString()?.trim()
            if (!text.isNullOrEmpty()) {
                return text
            }
        }
        return null
    }
}
