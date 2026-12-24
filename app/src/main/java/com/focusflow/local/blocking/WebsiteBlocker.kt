/*
 * File: app/src/main/java/com/focusflow/local/blocking/WebsiteBlocker.kt
 * Purpose: Normalizes browser address bar URLs in memory and evaluates block/study-mode rules.
 * Called by: FocusAccessibilityService and WebsiteBlockerTest.
 * What can break it: Never log, store, or send URLs read from the address bar (Rule 11).
 */
package com.focusflow.local.blocking

import android.view.accessibility.AccessibilityNodeInfo
import com.focusflow.local.core.Constants

sealed class WebsiteDecision {
    data object Allow : WebsiteDecision()
    data object BlockAdultSite : WebsiteDecision()
    data object BlockUserListedSite : WebsiteDecision()
    data object BlockStudyModeSite : WebsiteDecision()
}

data class WebsiteContext(
    val rawUrlOrDomain: String?,
    val adultBlockerEnabled: Boolean,
    val blockedDomains: Set<String>,
    val allowedDomains: Set<String>,
    val browserStudyModeEnabled: Boolean,
    val isFocusSessionActive: Boolean
)

object WebsiteBlocker {

    /**
     * Converts a raw address bar string (e.g. "https://www.example.com/path?a=1")
     * into a lowercase domain name ("example.com"). Returns null if empty/blank.
     */
    fun normalizeDomain(raw: String?): String? {
        val cleaned = raw?.trim()?.lowercase() ?: return null
        if (cleaned.isEmpty()) {
            return null
        }
        val withoutScheme = cleaned
            .removePrefix("https://")
            .removePrefix("http://")
        val hostPort = withoutScheme
            .substringBefore('/')
            .substringBefore('?')
            .substringBefore('#')
        val host = hostPort.substringBefore(':').removePrefix("www.").trim()
        return host.takeIf { it.contains('.') && !it.contains(' ') }
    }

    fun matchesDomain(host: String, domainList: Set<String>): Boolean {
        return domainList.any { rawRule ->
            val rule = normalizeDomain(rawRule) ?: rawRule.trim().lowercase()
            host == rule || host.endsWith(".$rule")
        }
    }

    fun evaluate(context: WebsiteContext): WebsiteDecision {
        val host = normalizeDomain(context.rawUrlOrDomain) ?: return WebsiteDecision.Allow

        if (context.adultBlockerEnabled && matchesDomain(host, AdultSiteList.bundledDomains)) {
            return WebsiteDecision.BlockAdultSite
        }

        if (matchesDomain(host, context.blockedDomains)) {
            return WebsiteDecision.BlockUserListedSite
        }

        if (context.browserStudyModeEnabled &&
            context.isFocusSessionActive &&
            context.allowedDomains.isNotEmpty() &&
            !matchesDomain(host, context.allowedDomains)
        ) {
            return WebsiteDecision.BlockStudyModeSite
        }

        return WebsiteDecision.Allow
    }

    /**
     * Reads only the supported browser's address bar node in memory, then discards it (Rule 11).
     */
    fun readAddressBarInMemory(packageName: String, root: AccessibilityNodeInfo?): String? {
        if (root == null) {
            return null
        }
        val viewId = Constants.BROWSER_ADDRESS_BAR_VIEW_IDS[packageName] ?: return null
        val nodes = root.findAccessibilityNodeInfosByViewId(viewId)
        return nodes.firstOrNull()?.text?.toString()?.trim()
    }
}
