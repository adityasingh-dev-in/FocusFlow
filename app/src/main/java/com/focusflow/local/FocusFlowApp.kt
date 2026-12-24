/*
 * File: app/src/main/java/com/focusflow/local/FocusFlowApp.kt
 * Purpose: Application entry point for manual dependency creation (database, preferences, repositories).
 * Called by: Android OS before MainActivity or any receiver/service starts.
 * What can break it: Performing slow disk or network work synchronously here slows down app launch.
 */
package com.focusflow.local

import android.app.Application

class FocusFlowApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Database, preferences, and repositories will be initialized here starting in Phase 2.
    }
}
