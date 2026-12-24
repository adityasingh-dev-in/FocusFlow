/*
 * File: app/src/main/java/com/focusflow/local/blocking/AdultSiteList.kt
 * Purpose: Bundled offline starter list of well-known adult domains for the Adult-site blocker toggle.
 * Called by: WebsiteBlocker when the user enables "Block adult sites".
 * What can break it: Domain matching uses exact host or subdomain match (example.com matches m.example.com).
 */
package com.focusflow.local.blocking

object AdultSiteList {
    // Kept as a small offline starter set; users can also add custom domains in Blocked Sites.
    val bundledDomains: Set<String> = setOf(
        "pornhub.com",
        "xvideos.com",
        "xnxx.com",
        "xhamster.com",
        "redtube.com",
        "youporn.com",
        "tube8.com",
        "spankbang.com",
        "chaturbate.com",
        "onlyfans.com",
        "stripchat.com",
        "bongacams.com",
        "camsoda.com",
        "brazzers.com",
        "hentaihaven.xxx"
    )
}
