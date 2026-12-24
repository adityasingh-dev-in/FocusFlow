/*
 * File: app/src/main/java/com/focusflow/local/ui/companion/CompanionMessages.kt
 * Purpose: Chooses friendly, calm, non-shaming study nudges for FocusFlow's minimal companion.
 * Called by: CompanionBanner and CompanionMessagesTest.
 * What can break it: Keep every message supportive and shame-free (Section 2A #15).
 */
package com.focusflow.local.ui.companion

object CompanionMessages {

    fun messageFor(isRunning: Boolean, streakDays: Int, recentCompletedCount: Int): String {
        return when {
            isRunning -> "Stay steady — one quiet block at a time."
            streakDays >= 3 -> "Nice rhythm. $streakDays days going strong."
            recentCompletedCount > 0 -> "Welcome back. Ready for another calm session?"
            else -> "Start small — even 10 quiet minutes counts."
        }
    }
}
