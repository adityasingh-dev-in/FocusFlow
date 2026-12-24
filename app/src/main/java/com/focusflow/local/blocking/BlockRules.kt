/*
 * File: app/src/main/java/com/focusflow/local/blocking/BlockRules.kt
 * Purpose: Pure Kotlin decision engine that determines whether an app should be blocked or paused.
 * Called by: FocusAccessibilityService and BlockRulesTest.
 * What can break it: Protected packages (Rule 12) must always return BlockDecision.Allow.
 */
package com.focusflow.local.blocking

import com.focusflow.local.core.Constants
import com.focusflow.local.data.AppRule

sealed class BlockDecision {
    data object Allow : BlockDecision()
    data class PauseAndBreathe(val delaySec: Int) : BlockDecision()
    data class BlockDailyLimit(val limitMinutes: Int) : BlockDecision()
    data object BlockFocusSession : BlockDecision()
    data object BlockWhitelistMode : BlockDecision()
    data object BlockStrictSettings : BlockDecision()
}

data class BlockContext(
    val packageName: String,
    val protectedPackages: Set<String>,
    val strictBlockedSystemPackages: Set<String> = emptySet(),
    val rule: AppRule?,
    val usedMinutesToday: Int,
    val isFocusSessionActive: Boolean,
    val isStrictModeActive: Boolean = false,
    val focusEndTimeWallMs: Long,
    val nowWallMs: Long,
    val whitelistModeEnabled: Boolean,
    val graceUntilMs: Long?
)

object BlockRules {

    /**
     * Safety rule from Section 5 (Strict Mode): if the focus end time is missing, expired,
     * or more than 180 minutes away, treat focus blocking as OFF so the user can never be
     * stuck blocked by corrupted state.
     */
    fun isFocusEndTimeValid(endTimeWallMs: Long, nowWallMs: Long): Boolean {
        if (endTimeWallMs <= 0L || endTimeWallMs <= nowWallMs) {
            return false
        }
        val maxAllowedMs = Constants.FOCUS_MAX_DURATION_MINUTES * Constants.MILLIS_PER_MINUTE
        return (endTimeWallMs - nowWallMs) <= maxAllowedMs
    }

    fun evaluate(context: BlockContext): BlockDecision {
        // Rule 12: never block dialer, emergency calling, launcher, keyboard, System UI, or this app.
        if (context.protectedPackages.contains(context.packageName)) {
            return BlockDecision.Allow
        }

        // Respect the 5-minute grace period granted after "Pause & Breathe" -> Continue.
        val graceUntil = context.graceUntilMs
        if (graceUntil != null && context.nowWallMs < graceUntil) {
            return BlockDecision.Allow
        }

        val rule = context.rule
        val focusBlockingActive = context.isFocusSessionActive &&
            isFocusEndTimeValid(context.focusEndTimeWallMs, context.nowWallMs)

        if (focusBlockingActive) {
            if (context.isStrictModeActive &&
                context.strictBlockedSystemPackages.contains(context.packageName)
            ) {
                return BlockDecision.BlockStrictSettings
            }
            if (context.whitelistModeEnabled) {
                // Whitelist mode blocks every non-protected app unless explicitly marked allowed
                // (for now, blockInFocus == false apps stay allowed when explicitly saved in rules).
                val explicitlyAllowed = rule != null && !rule.blockInFocus
                if (!explicitlyAllowed) {
                    return BlockDecision.BlockWhitelistMode
                }
            } else if (rule?.blockInFocus == true) {
                return BlockDecision.BlockFocusSession
            }
        }

        val dailyLimit = rule?.dailyLimitMinutes
        if (dailyLimit != null && context.usedMinutesToday >= dailyLimit) {
            return BlockDecision.BlockDailyLimit(limitMinutes = dailyLimit)
        }

        val mindfulDelaySec = rule?.mindfulDelaySec ?: 0
        if (mindfulDelaySec > 0) {
            return BlockDecision.PauseAndBreathe(delaySec = mindfulDelaySec)
        }

        return BlockDecision.Allow
    }
}
