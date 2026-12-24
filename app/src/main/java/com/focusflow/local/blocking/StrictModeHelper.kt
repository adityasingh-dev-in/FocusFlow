/*
 * File: app/src/main/java/com/focusflow/local/blocking/StrictModeHelper.kt
 * Purpose: Resolves Settings and Package Installer packages dynamically and validates exit text.
 * Called by: FocusAccessibilityService, FocusViewModel, and unit tests.
 * What can break it: Hardcoding only Google's package names misses OEM installers; this resolves them via intents.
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

    fun isEmergencySentenceMatching(input: String): Boolean {
        return input.trim().equals(Constants.STRICT_EXIT_SENTENCE, ignoreCase = true)
    }

    /**
     * Resolves the device's Settings app and Package Installer dynamically so OEM skins
     * (Samsung, Xiaomi, OnePlus, etc.) are covered without hardcoding only Google packages.
     */
    fun resolveStrictBlockedSystemPackages(context: Context): Set<String> {
        val packageManager = context.packageManager
        val result = mutableSetOf<String>()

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
