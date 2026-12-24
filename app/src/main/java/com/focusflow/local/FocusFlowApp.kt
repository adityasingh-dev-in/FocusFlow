/*
 * File: app/src/main/java/com/focusflow/local/FocusFlowApp.kt
 * Purpose: Application entry point for manual dependency creation (local DB, Prefs, timer, usage).
 * Called by: Android OS before MainActivity or any receiver/service starts.
 * What can break it: All dependencies are purely local; zero network clients or login state exist here.
 */
package com.focusflow.local

import android.app.Application
import com.focusflow.local.core.PermissionChecker
import com.focusflow.local.data.AppDatabase
import com.focusflow.local.data.Prefs
import com.focusflow.local.focus.ScheduleManager
import com.focusflow.local.focus.TimerManager
import com.focusflow.local.focus.TimerNotifications
import com.focusflow.local.usage.InstalledAppsLoader
import com.focusflow.local.usage.UsageMonitor
import com.focusflow.local.youtube.YouTubeRepository

class FocusFlowApp : Application() {

    lateinit var database: AppDatabase
        private set

    lateinit var prefs: Prefs
        private set

    lateinit var timerNotifications: TimerNotifications
        private set

    lateinit var timerManager: TimerManager
        private set

    lateinit var scheduleManager: ScheduleManager
        private set

    lateinit var permissionChecker: PermissionChecker
        private set

    lateinit var usageMonitor: UsageMonitor
        private set

    lateinit var installedAppsLoader: InstalledAppsLoader
        private set

    lateinit var youTubeRepository: YouTubeRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getInstance(this)
        prefs = Prefs(this)
        timerNotifications = TimerNotifications(this)
        timerNotifications.ensureChannel()
        timerManager = TimerManager(
            context = this,
            prefs = prefs,
            dao = database.appDao(),
            notifications = timerNotifications
        )
        scheduleManager = ScheduleManager(
            context = this,
            dao = database.appDao(),
            notifications = timerNotifications
        )
        permissionChecker = PermissionChecker(this)
        usageMonitor = UsageMonitor(this, permissionChecker)
        installedAppsLoader = InstalledAppsLoader(this)
        youTubeRepository = YouTubeRepository(database.appDao())
    }
}
