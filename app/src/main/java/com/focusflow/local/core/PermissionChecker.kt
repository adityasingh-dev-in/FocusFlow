/*
 * File: app/src/main/java/com/focusflow/local/core/PermissionChecker.kt
 * Purpose: Checks required system permissions and opens their Settings pages safely.
 * Called by: LimitsViewModel and MainActivity (on resume).
 * What can break it: Some OEM phones customize or omit settings screens; ActivityNotFoundException
 * is caught and reported as false so the app never crashes (Rule 9).
 */
package com.focusflow.local.core

import android.Manifest
import android.app.AppOpsManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.Settings
import android.util.Log
import androidx.core.content.ContextCompat

data class PermissionStatus(
    val usageAccessGranted: Boolean = false,
    val accessibilityEnabled: Boolean = false,
    val notificationsGranted: Boolean = false
)

class PermissionChecker(private val context: Context) {

    fun checkAll(): PermissionStatus {
        return PermissionStatus(
            usageAccessGranted = hasUsageAccess(),
            accessibilityEnabled = isAccessibilityServiceEnabled(),
            notificationsGranted = hasNotificationPermission()
        )
    }

    fun hasUsageAccess(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager
            ?: return false
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun isAccessibilityServiceEnabled(): Boolean {
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        val fullName = "${context.packageName}/${Constants.ACCESSIBILITY_SERVICE_CLASS}"
        return enabledServices
            .split(':')
            .any { entry -> entry.equals(fullName, ignoreCase = true) }
    }

    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun openUsageAccessSettings(): Boolean {
        return launchSettings(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
    }

    fun openAccessibilitySettings(): Boolean {
        return launchSettings(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
    }

    fun openNotificationSettings(): Boolean {
        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        }
        return launchSettings(intent)
    }

    fun openAppInfoSettings(): Boolean {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
        }
        return launchSettings(intent)
    }

    private fun launchSettings(intent: Intent): Boolean {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(intent)
            true
        } catch (exception: ActivityNotFoundException) {
            Log.w(TAG, "Settings activity not found for action=${intent.action}", exception)
            false
        }
    }

    companion object {
        private const val TAG = "PermissionChecker"
    }
}
