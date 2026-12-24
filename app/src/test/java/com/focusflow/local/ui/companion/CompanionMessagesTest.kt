/*
 * File: app/src/test/java/com/focusflow/local/ui/companion/CompanionMessagesTest.kt
 * Purpose: Unit tests CompanionMessages to verify calm, supportive, non-shaming messages.
 * Called by: ./gradlew testDebugUnitTest.
 * What can break it: Empty strings or missing state branches.
 */
package com.focusflow.local.ui.companion

import org.junit.Assert.assertTrue
import org.junit.Test

class CompanionMessagesTest {

    @Test
    fun returnsSupportiveMessageInAllStates() {
        val running = CompanionMessages.messageFor(isRunning = true, streakDays = 0, recentCompletedCount = 0)
        val streak = CompanionMessages.messageFor(isRunning = false, streakDays = 5, recentCompletedCount = 3)
        val starter = CompanionMessages.messageFor(isRunning = false, streakDays = 0, recentCompletedCount = 0)

        assertTrue(running.isNotBlank())
        assertTrue(streak.contains("5"))
        assertTrue(starter.isNotBlank())
    }
}
