/*
 * File: app/src/main/java/com/focusflow/local/blocking/FocusAccessibilityService.kt
 * Purpose: Monitors the active app package and enforces daily limits and focus blocks via BlockOverlay.
 * Called by: Android Accessibility framework when bound.
 * What can break it: Never log, store, or send text read from the screen (Rule 11).
 * Always keep protected system packages (Rule 12) unblocked.
 */
package com.focusflow.local.blocking

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.telecom.TelecomManager
import android.view.accessibility.AccessibilityEvent
import com.focusflow.local.FocusFlowApp
import com.focusflow.local.R
import com.focusflow.local.core.Constants
import com.focusflow.local.data.AppRule
import com.focusflow.local.data.Prefs
import java.time.LocalDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class FocusAccessibilityService : AccessibilityService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mainHandler = Handler(Looper.getMainLooper())

    private lateinit var overlay: BlockOverlay
    private var cachedRulesByPackage: Map<String, AppRule> = emptyMap()
    private var cachedAllowedChannels: Set<String> = emptySet()
    private var cachedBlockedSites: Set<String> = emptySet()
    private var cachedAllowedSites: Set<String> = emptySet()
    private val graceUntilByPackage = mutableMapOf<String, Long>()
    private var currentPackageName: String? = null
    private var recheckRunning = false
    private var lastReelsBackMs = 0L

    private val recheckRunnable = object : Runnable {
        override fun run() {
            val activePkg = currentPackageName
            if (activePkg != null) {
                evaluatePackage(activePkg)
                mainHandler.postDelayed(this, Constants.USAGE_RECHECK_INTERVAL_MS)
            } else {
                recheckRunning = false
            }
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        overlay = BlockOverlay(this)
        val app = applicationContext as? FocusFlowApp ?: return
        serviceScope.launch {
            app.database.appDao().observeAppRules().collect { rules ->
                cachedRulesByPackage = rules.associateBy { it.packageName }
            }
        }
        serviceScope.launch {
            app.database.appDao().observeAllowedChannels().collect { channels ->
                cachedAllowedChannels = channels.map { it.channelName }.toSet()
            }
        }
        serviceScope.launch {
            app.database.appDao().observeBlockedSites().collect { sites ->
                cachedBlockedSites = sites.map { it.domain }.toSet()
            }
        }
        serviceScope.launch {
            app.database.appDao().observeAllowedSites().collect { sites ->
                cachedAllowedSites = sites.map { it.domain }.toSet()
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) {
            return
        }
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
            event.eventType != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
        ) {
            return
        }
        // Only inspect the package name; never read, log, or store arbitrary screen text (Rule 11).
        val packageName = event.packageName?.toString() ?: return

        // Only evaluate foreground app switches on TYPE_WINDOW_STATE_CHANGED.
        // TYPE_WINDOW_CONTENT_CHANGED fires constantly from status bar, overlays, and keyboards;
        // letting it change currentPackageName would immediately dismiss our block overlay.
        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED) {
            if (packageName == currentPackageName) {
                checkReelsAndChannelFilters(packageName)
                checkBrowserWebsiteRules(packageName)
            }
            return
        }

        // Ignore transient system UI (status bar, volume HUD, nav pill) and keyboard windows
        // so they never dismiss an active block overlay over a blocked app.
        if (packageName == Constants.SYSTEM_UI_PACKAGE_NAME || isDefaultKeyboardPackage(packageName)) {
            return
        }

        // Our own TYPE_ACCESSIBILITY_OVERLAY emits window events with our package name
        // (e.g. LinearLayout). Only dismiss when the user genuinely returns to MainActivity.
        if (packageName == this.packageName) {
            val className = event.className?.toString() ?: ""
            if (!className.contains("MainActivity")) {
                return
            }
        }

        currentPackageName = packageName
        evaluatePackage(packageName)
        checkReelsAndChannelFilters(packageName)
        checkBrowserWebsiteRules(packageName)
        ensureRecheckScheduled()
    }

    private fun isDefaultKeyboardPackage(pkg: String): Boolean {
        val defaultIme = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.DEFAULT_INPUT_METHOD
        ) ?: return false
        return defaultIme.substringBefore('/') == pkg
    }

    private fun checkReelsAndChannelFilters(packageName: String) {
        val app = applicationContext as? FocusFlowApp ?: return
        val toggles = ReelsToggles(
            blockYouTubeShorts = app.prefs.getReelsToggle(Prefs.KEY_BLOCK_YT_SHORTS),
            blockInstagramReels = app.prefs.getReelsToggle(Prefs.KEY_BLOCK_IG_REELS),
            blockSnapchatSpotlight = app.prefs.getReelsToggle(Prefs.KEY_BLOCK_SNAP_SPOTLIGHT),
            blockFacebookReels = app.prefs.getReelsToggle(Prefs.KEY_BLOCK_FB_REELS)
        )
        val studyMode = app.prefs.isYouTubeStudyModeEnabled()
        val anyReelsActive = toggles.blockYouTubeShorts ||
            toggles.blockInstagramReels ||
            toggles.blockSnapchatSpotlight ||
            toggles.blockFacebookReels
        if (!anyReelsActive && !studyMode) {
            return
        }

        val root = rootInActiveWindow ?: return
        val nowMs = System.currentTimeMillis()
        val viewIds = ReelsDetector.collectViewIds(root)
        val isOnAnyReelsPlayer = (packageName == Constants.PKG_YOUTUBE && viewIds.any { Constants.YOUTUBE_SHORTS_PLAYER_VIEW_IDS.contains(it) }) ||
            (packageName == Constants.PKG_INSTAGRAM && viewIds.any { Constants.INSTAGRAM_REELS_PLAYER_VIEW_IDS.contains(it) }) ||
            (packageName == Constants.PKG_SNAPCHAT && viewIds.any { Constants.SNAPCHAT_SPOTLIGHT_PLAYER_VIEW_IDS.contains(it) }) ||
            (packageName == Constants.PKG_FACEBOOK && viewIds.any { Constants.FACEBOOK_REELS_PLAYER_VIEW_IDS.contains(it) })
        if (isOnAnyReelsPlayer && (nowMs - lastReelsBackMs) >= Constants.SHORTS_BACK_DEBOUNCE_MS) {
            app.prefs.incrementReelsCountForDate(LocalDate.now().toString())
        }
        if (ReelsDetector.shouldNavigateBack(packageName, viewIds, toggles, lastReelsBackMs, nowMs)) {
            lastReelsBackMs = nowMs
            performGlobalAction(GLOBAL_ACTION_BACK)
            return
        }

        if (packageName == Constants.PKG_YOUTUBE && studyMode &&
            (nowMs - lastReelsBackMs) >= Constants.SHORTS_BACK_DEBOUNCE_MS
        ) {
            val channelName = ChannelFilter.findChannelNameInMemory(root)
            if (!ChannelFilter.isChannelAllowed(channelName, cachedAllowedChannels)) {
                lastReelsBackMs = nowMs
                performGlobalAction(GLOBAL_ACTION_BACK)
            }
        }
    }

    private fun checkBrowserWebsiteRules(packageName: String) {
        if (!Constants.KNOWN_BROWSER_PACKAGES.contains(packageName)) {
            return
        }
        val app = applicationContext as? FocusFlowApp ?: return
        val adultEnabled = app.prefs.isAdultSiteBlockerEnabled()
        val studyMode = app.prefs.isBrowserStudyModeEnabled()
        val activeTimer = app.prefs.readActiveTimer()
        val isFocusActive = activeTimer != null && !activeTimer.isPaused &&
            BlockRules.isFocusEndTimeValid(activeTimer.endTimeWallMs, System.currentTimeMillis())

        val root = rootInActiveWindow ?: return
        // URL is read in memory, checked against local rules, then discarded immediately (Rule 11).
        val rawUrl = WebsiteBlocker.readAddressBarInMemory(packageName, root) ?: return
        val decision = WebsiteBlocker.evaluate(
            WebsiteContext(
                rawUrlOrDomain = rawUrl,
                adultBlockerEnabled = adultEnabled,
                blockedDomains = cachedBlockedSites,
                allowedDomains = cachedAllowedSites,
                browserStudyModeEnabled = studyMode,
                isFocusSessionActive = isFocusActive
            )
        )
        if (decision != WebsiteDecision.Allow) {
            val reasonRes = when (decision) {
                WebsiteDecision.BlockAdultSite -> R.string.overlay_reason_adult_site
                WebsiteDecision.BlockUserListedSite -> R.string.overlay_reason_blocked_site
                WebsiteDecision.BlockStudyModeSite -> R.string.overlay_reason_browser_study
                WebsiteDecision.Allow -> return
            }
            mainHandler.post {
                overlay.showBlocked(
                    packageName = packageName,
                    message = getString(reasonRes),
                    onCloseApp = { performGlobalAction(GLOBAL_ACTION_HOME) }
                )
            }
        }
    }

    override fun onInterrupt() {
        stopRecheck()
        if (::overlay.isInitialized) {
            overlay.dismiss()
        }
    }

    override fun onDestroy() {
        stopRecheck()
        if (::overlay.isInitialized) {
            overlay.dismiss()
        }
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun ensureRecheckScheduled() {
        if (!recheckRunning) {
            recheckRunning = true
            mainHandler.postDelayed(recheckRunnable, Constants.USAGE_RECHECK_INTERVAL_MS)
        }
    }

    private fun stopRecheck() {
        mainHandler.removeCallbacks(recheckRunnable)
        recheckRunning = false
    }

    private fun evaluatePackage(packageName: String) {
        val app = applicationContext as? FocusFlowApp ?: return
        val protectedPackages = resolveProtectedPackages()
        if (protectedPackages.contains(packageName)) {
            mainHandler.post { overlay.dismiss() }
            return
        }

        val rule = cachedRulesByPackage[packageName]
        val activeTimer = app.prefs.readActiveTimer()
        val nowWallMs = System.currentTimeMillis()
        val whitelistEnabled = app.prefs.isWhitelistModeEnabled()
        val graceUntilMs = graceUntilByPackage[packageName]

        // Only query usage stats if this app actually has a daily limit configured.
        val usedMinutesToday = if (rule?.dailyLimitMinutes != null) {
            app.usageMonitor.queryTodayUsedMinutes()[packageName] ?: 0
        } else {
            0
        }

        val decision = BlockRules.evaluate(
            BlockContext(
                packageName = packageName,
                protectedPackages = protectedPackages,
                strictBlockedSystemPackages = if (activeTimer?.wasStrict == true) {
                    StrictModeHelper.resolveStrictBlockedSystemPackages(this)
                } else {
                    emptySet()
                },
                rule = rule,
                usedMinutesToday = usedMinutesToday,
                isFocusSessionActive = activeTimer != null && !activeTimer.isPaused,
                isStrictModeActive = activeTimer?.wasStrict == true,
                focusEndTimeWallMs = activeTimer?.endTimeWallMs ?: 0L,
                nowWallMs = nowWallMs,
                whitelistModeEnabled = whitelistEnabled,
                graceUntilMs = graceUntilMs
            )
        )

        mainHandler.post {
            when (decision) {
                BlockDecision.Allow -> overlay.dismiss()
                is BlockDecision.BlockDailyLimit -> {
                    overlay.showBlocked(
                        packageName = packageName,
                        message = getString(R.string.overlay_reason_daily_limit, decision.limitMinutes),
                        onCloseApp = { performGlobalAction(GLOBAL_ACTION_HOME) }
                    )
                }
                BlockDecision.BlockFocusSession -> {
                    overlay.showBlocked(
                        packageName = packageName,
                        message = getString(R.string.overlay_reason_focus),
                        onCloseApp = { performGlobalAction(GLOBAL_ACTION_HOME) }
                    )
                }
                BlockDecision.BlockWhitelistMode -> {
                    overlay.showBlocked(
                        packageName = packageName,
                        message = getString(R.string.overlay_reason_whitelist),
                        onCloseApp = { performGlobalAction(GLOBAL_ACTION_HOME) }
                    )
                }
                BlockDecision.BlockStrictSettings -> {
                    overlay.showBlocked(
                        packageName = packageName,
                        message = getString(R.string.overlay_reason_strict_settings),
                        onCloseApp = { performGlobalAction(GLOBAL_ACTION_HOME) }
                    )
                }
                is BlockDecision.PauseAndBreathe -> {
                    overlay.showPauseAndBreathe(
                        packageName = packageName,
                        delaySeconds = decision.delaySec,
                        onContinue = {
                            graceUntilByPackage[packageName] =
                                System.currentTimeMillis() + Constants.MINDFUL_GRACE_PERIOD_MS
                        },
                        onCloseApp = { performGlobalAction(GLOBAL_ACTION_HOME) }
                    )
                }
            }
        }
    }

    private fun resolveProtectedPackages(): Set<String> {
        val protectedSet = mutableSetOf(
            packageName,
            Constants.SYSTEM_UI_PACKAGE_NAME
        )
        val telecomManager = getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
        telecomManager?.defaultDialerPackage?.let { protectedSet.add(it) }

        val homeIntent = Intent(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_HOME) }
        val homeResolve = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.resolveActivity(homeIntent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            packageManager.resolveActivity(homeIntent, 0)
        }
        homeResolve?.activityInfo?.packageName?.let { protectedSet.add(it) }

        val defaultIme = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.DEFAULT_INPUT_METHOD
        )
        defaultIme?.substringBefore('/')?.takeIf { it.isNotBlank() }?.let {
            protectedSet.add(it)
        }
        return protectedSet
    }
}
