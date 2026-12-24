/*
 * File: app/src/main/java/com/focusflow/local/usage/InstalledAppsLoader.kt
 * Purpose: Lists launchable apps via <queries> (no QUERY_ALL_PACKAGES) and flags protected apps.
 * Called by: LimitsViewModel.
 * What can break it: Missing <queries> in AndroidManifest.xml hides apps on Android 11+.
 */
package com.focusflow.local.usage

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.telecom.TelecomManager
import com.focusflow.local.core.Constants

data class InstalledAppInfo(
    val packageName: String,
    val appName: String,
    val isProtected: Boolean
)

class InstalledAppsLoader(private val context: Context) {

    fun loadLaunchableApps(): List<InstalledAppInfo> {
        val packageManager = context.packageManager
        val protectedPackages = resolveProtectedPackages(packageManager)
        val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolvedActivities = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(
                launcherIntent,
                PackageManager.ResolveInfoFlags.of(0L)
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(launcherIntent, 0)
        }

        return resolvedActivities
            .mapNotNull { resolveInfo ->
                val packageName = resolveInfo.activityInfo?.packageName ?: return@mapNotNull null
                if (packageName == context.packageName) {
                    return@mapNotNull null
                }
                val label = resolveInfo.loadLabel(packageManager).toString().ifBlank { packageName }
                InstalledAppInfo(
                    packageName = packageName,
                    appName = label,
                    isProtected = protectedPackages.contains(packageName)
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.appName.lowercase() }
    }

    /**
     * Resolves dialer, current home launcher, keyboard, System UI, and FocusFlow itself
     * so Rule 12 guarantees none of these can ever be marked for blocking.
     */
    private fun resolveProtectedPackages(packageManager: PackageManager): Set<String> {
        val protectedSet = mutableSetOf(
            context.packageName,
            Constants.SYSTEM_UI_PACKAGE_NAME
        )

        val telecomManager = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
        telecomManager?.defaultDialerPackage?.let { protectedSet.add(it) }

        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        }
        val homeResolve = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.resolveActivity(homeIntent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            packageManager.resolveActivity(homeIntent, 0)
        }
        homeResolve?.activityInfo?.packageName?.let { protectedSet.add(it) }

        val defaultIme = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.DEFAULT_INPUT_METHOD
        )
        defaultIme?.substringBefore('/')?.takeIf { it.isNotBlank() }?.let {
            protectedSet.add(it)
        }

        return protectedSet
    }
}
