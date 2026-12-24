/*
 * File: app/src/test/java/com/focusflow/local/blocking/BlockRulesTest.kt
 * Purpose: Unit tests BlockRules for protected apps, daily limits, grace periods, and focus blocking.
 * Called by: ./gradlew testDebugUnitTest.
 * What can break it: Changing priority order or end-time validity checks in BlockRules.
 */
package com.focusflow.local.blocking

import com.focusflow.local.core.Constants
import com.focusflow.local.data.AppRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BlockRulesTest {

    private val nowMs = 1_000_000_000L
    private val validEndMs = nowMs + 25 * Constants.MILLIS_PER_MINUTE
    private val protectedSet = setOf("com.focusflow.local", "com.android.systemui", "com.android.dialer")

    private fun baseRule(
        pkg: String = "com.example.social",
        limit: Int? = null,
        blockInFocus: Boolean = false,
        delaySec: Int = 0
    ) = AppRule(
        packageName = pkg,
        appName = "Social",
        dailyLimitMinutes = limit,
        blockInFocus = blockInFocus,
        mindfulDelaySec = delaySec
    )

    @Test
    fun protectedAppIsAlwaysAllowed() {
        val decision = BlockRules.evaluate(
            BlockContext(
                packageName = "com.android.dialer",
                protectedPackages = protectedSet,
                rule = baseRule(pkg = "com.android.dialer", limit = 1, blockInFocus = true),
                usedMinutesToday = 999,
                isFocusSessionActive = true,
                focusEndTimeWallMs = validEndMs,
                nowWallMs = nowMs,
                whitelistModeEnabled = true,
                graceUntilMs = null
            )
        )
        assertEquals(BlockDecision.Allow, decision)
    }

    @Test
    fun dailyLimitBlocksWhenReachedOrExceeded() {
        val decision = BlockRules.evaluate(
            BlockContext(
                packageName = "com.example.social",
                protectedPackages = protectedSet,
                rule = baseRule(limit = 30),
                usedMinutesToday = 30,
                isFocusSessionActive = false,
                focusEndTimeWallMs = 0L,
                nowWallMs = nowMs,
                whitelistModeEnabled = false,
                graceUntilMs = null
            )
        )
        assertEquals(BlockDecision.BlockDailyLimit(30), decision)
    }

    @Test
    fun gracePeriodAllowsTemporarily() {
        val decision = BlockRules.evaluate(
            BlockContext(
                packageName = "com.example.social",
                protectedPackages = protectedSet,
                rule = baseRule(limit = 10, blockInFocus = true),
                usedMinutesToday = 50,
                isFocusSessionActive = true,
                focusEndTimeWallMs = validEndMs,
                nowWallMs = nowMs,
                whitelistModeEnabled = false,
                graceUntilMs = nowMs + 60_000L
            )
        )
        assertEquals(BlockDecision.Allow, decision)
    }

    @Test
    fun invalidEndTimeMoreThan180MinutesDisablesFocusBlocking() {
        val tooFarMs = nowMs + (Constants.FOCUS_MAX_DURATION_MINUTES + 1) * Constants.MILLIS_PER_MINUTE
        val decision = BlockRules.evaluate(
            BlockContext(
                packageName = "com.example.social",
                protectedPackages = protectedSet,
                rule = baseRule(blockInFocus = true),
                usedMinutesToday = 0,
                isFocusSessionActive = true,
                focusEndTimeWallMs = tooFarMs,
                nowWallMs = nowMs,
                whitelistModeEnabled = false,
                graceUntilMs = null
            )
        )
        assertEquals(BlockDecision.Allow, decision)
    }

    @Test
    fun whitelistModeBlocksUnknownAppsDuringFocus() {
        val decision = BlockRules.evaluate(
            BlockContext(
                packageName = "com.example.random",
                protectedPackages = protectedSet,
                rule = null,
                usedMinutesToday = 0,
                isFocusSessionActive = true,
                focusEndTimeWallMs = validEndMs,
                nowWallMs = nowMs,
                whitelistModeEnabled = true,
                graceUntilMs = null
            )
        )
        assertEquals(BlockDecision.BlockWhitelistMode, decision)
    }

    @Test
    fun mindfulDelayReturnsPauseAndBreathe() {
        val decision = BlockRules.evaluate(
            BlockContext(
                packageName = "com.example.social",
                protectedPackages = protectedSet,
                rule = baseRule(delaySec = 5),
                usedMinutesToday = 0,
                isFocusSessionActive = false,
                focusEndTimeWallMs = 0L,
                nowWallMs = nowMs,
                whitelistModeEnabled = false,
                graceUntilMs = null
            )
        )
        assertTrue(decision is BlockDecision.PauseAndBreathe)
        assertEquals(5, (decision as BlockDecision.PauseAndBreathe).delaySec)
    }

    @Test
    fun strictModeBlocksSettingsAndInstallerPackages() {
        val strictSet = setOf("com.android.settings", "com.google.android.packageinstaller")
        val decision = BlockRules.evaluate(
            BlockContext(
                packageName = "com.android.settings",
                protectedPackages = protectedSet,
                strictBlockedSystemPackages = strictSet,
                rule = null,
                usedMinutesToday = 0,
                isFocusSessionActive = true,
                isStrictModeActive = true,
                focusEndTimeWallMs = validEndMs,
                nowWallMs = nowMs,
                whitelistModeEnabled = false,
                graceUntilMs = null
            )
        )
        assertEquals(BlockDecision.BlockStrictSettings, decision)
    }

    @Test
    fun strictModeNeverBlocksProtectedDialer() {
        val strictSet = setOf("com.android.settings", "com.android.dialer")
        val decision = BlockRules.evaluate(
            BlockContext(
                packageName = "com.android.dialer",
                protectedPackages = protectedSet,
                strictBlockedSystemPackages = strictSet,
                rule = null,
                usedMinutesToday = 0,
                isFocusSessionActive = true,
                isStrictModeActive = true,
                focusEndTimeWallMs = validEndMs,
                nowWallMs = nowMs,
                whitelistModeEnabled = true,
                graceUntilMs = null
            )
        )
        assertEquals(BlockDecision.Allow, decision)
    }

    @Test
    fun emergencySentenceMatchingIgnoresCaseAndWhitespace() {
        assertTrue(StrictModeHelper.isEmergencySentenceMatching("  i choose to leave this strict focus session  "))
    }
}
