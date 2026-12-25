/*
 * File: app/src/main/java/com/focusflow/local/blocking/StrictModeHelper.kt
 * Purpose: Resolves Settings and Package Installer packages dynamically (with safe fallbacks) and validates exit text.
 * Called by: FocusAccessibilityService, FocusViewModel, and unit tests.
 * What can break it: Package visibility on Android 11+ can hide intent targets; fallback names cover AOSP/OEM builds.
 */
package com.focusflow.local.blocking

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.focusflow.local.core.Constants

object StrictModeHelper {

    private val knownStrictFallbackPackages = setOf(
        "com.android.settings",
        "com.google.android.packageinstaller",
        "com.android.packageinstaller",
        "com.samsung.android.packageinstaller",
        "com.miui.packageinstaller",
        "com.coloros.packageinstaller"
    )

    fun isEmergencySentenceMatching(input: String): Boolean {
        return input.trim().equals(Constants.STRICT_EXIT_SENTENCE, ignoreCase = true)
    }

    /**
     * Resolves the device's Settings app and Package Installer dynamically so OEM skins
     * (Samsung, Xiaomi, OnePlus, etc.) are covered, with standard fallbacks when Android 11+
     * package visibility returns null.
     */
    fun resolveStrictBlockedSystemPackages(context: Context): Set<String> {
        val packageManager = context.packageManager
        val result = knownStrictFallbackPackages.toMutableSet()

        resolvePackage(packageManager, Intent(Settings.ACTION_SETTINGS))?.let { result.add(it) }
        resolvePackage(
            packageManager,
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        )?.let { result.add(it) }
        resolvePackage(
            packageManager,
            Intent(Intent.ACTION_DELETE).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        )?.let { result.add(it) }

        return result
    }

    private fun resolvePackage(packageManager: PackageManager, intent: Intent): String? {
        val resolveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.resolveActivity(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            packageManager.resolveActivity(intent, 0)
        }
        return resolveInfo?.activityInfo?.packageName?.takeIf { it.isNotBlank() }
    }
}
