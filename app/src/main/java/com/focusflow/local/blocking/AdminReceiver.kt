/*
 * File: app/src/main/java/com/focusflow/local/blocking/AdminReceiver.kt
 * Purpose: Optional Device Admin receiver providing best-effort uninstall prevention during Strict Mode.
 * Called by: Android DevicePolicyManager via AndroidManifest.xml.
 * What can break it: Users must turn off Device Admin in Settings before uninstalling the app.
 */
package com.focusflow.local.blocking

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import com.focusflow.local.R

class AdminReceiver : DeviceAdminReceiver() {
    override fun onDisableRequested(context: Context, intent: Intent): CharSequence {
        return context.getString(R.string.device_admin_disable_warning)
    }
}
