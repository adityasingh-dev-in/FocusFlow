/*
 * File: app/src/test/java/com/focusflow/local/blocking/WebsiteBlockerTest.kt
 * Purpose: Unit tests WebsiteBlocker URL normalization, adult blocking, user blocklists, and Study Mode.
 * Called by: ./gradlew testDebugUnitTest.
 * What can break it: Subdomain matching changes could miss m.example.com or falsely block similar names.
 */
package com.focusflow.local.blocking

import org.junit.Assert.assertEquals
import org.junit.Test

class WebsiteBlockerTest {

    @Test
    fun normalizesFullUrlsAndSubdomains() {
        assertEquals("example.com", WebsiteBlocker.normalizeDomain("https://www.example.com/learn?v=1"))
        assertEquals("docs.kotlinlang.org", WebsiteBlocker.normalizeDomain("http://docs.kotlinlang.org/docs"))
        assertEquals(null, WebsiteBlocker.normalizeDomain("not a domain"))
    }

    @Test
    fun blocksAdultDomainWhenToggleOn() {
        val decision = WebsiteBlocker.evaluate(
            WebsiteContext(
                rawUrlOrDomain = "https://www.pornhub.com/video",
                adultBlockerEnabled = true,
                blockedDomains = emptySet(),
                allowedDomains = emptySet(),
                browserStudyModeEnabled = false,
                isFocusSessionActive = false
            )
        )
        assertEquals(WebsiteDecision.BlockAdultSite, decision)
    }

    @Test
    fun allowsAdultDomainCheckWhenToggleOff() {
        val decision = WebsiteBlocker.evaluate(
            WebsiteContext(
                rawUrlOrDomain = "https://www.pornhub.com",
                adultBlockerEnabled = false,
                blockedDomains = emptySet(),
                allowedDomains = emptySet(),
                browserStudyModeEnabled = false,
                isFocusSessionActive = false
            )
        )
        assertEquals(WebsiteDecision.Allow, decision)
    }

    @Test
    fun blocksUserListedSubdomain() {
        val decision = WebsiteBlocker.evaluate(
            WebsiteContext(
                rawUrlOrDomain = "https://m.reddit.com/r/all",
                adultBlockerEnabled = false,
                blockedDomains = setOf("reddit.com"),
                allowedDomains = emptySet(),
                browserStudyModeEnabled = false,
                isFocusSessionActive = false
            )
        )
        assertEquals(WebsiteDecision.BlockUserListedSite, decision)
    }

    @Test
    fun studyModeAllowsOnlyListedSitesDuringFocus() {
        val blocked = WebsiteBlocker.evaluate(
            WebsiteContext(
                rawUrlOrDomain = "https://news.ycombinator.com",
                adultBlockerEnabled = false,
                blockedDomains = emptySet(),
                allowedDomains = setOf("wikipedia.org"),
                browserStudyModeEnabled = true,
                isFocusSessionActive = true
            )
        )
        val allowed = WebsiteBlocker.evaluate(
            WebsiteContext(
                rawUrlOrDomain = "https://en.wikipedia.org/wiki/Linear_algebra",
                adultBlockerEnabled = false,
                blockedDomains = emptySet(),
                allowedDomains = setOf("wikipedia.org"),
                browserStudyModeEnabled = true,
                isFocusSessionActive = true
            )
        )
        assertEquals(WebsiteDecision.BlockStudyModeSite, blocked)
        assertEquals(WebsiteDecision.Allow, allowed)
    }
}
