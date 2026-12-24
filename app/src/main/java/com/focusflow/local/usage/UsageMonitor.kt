/*
 * File: app/src/main/java/com/focusflow/local/usage/UsageMonitor.kt
 * Purpose: Queries UsageStatsManager.queryEvents and returns today's usage per app.
 * Called by: LimitsViewModel (and blocking/stats modules in later phases).
 * What can break it: Returns empty map safely when Usage Access is not granted (Rule 9).
 * Uses queryEvents instead of INTERVAL_DAILY totals so counts stay close to Digital Wellbeing.
 */
package com.focusflow.local.usage

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.util.Log
import com.focusflow.local.core.Constants
import com.focusflow.local.core.PermissionChecker
import java.time.LocalDate
import java.time.ZoneId

class UsageMonitor(
    private val context: Context,
    private val permissionChecker: PermissionChecker
) {
    private val usageStatsManager =
        context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager

    fun queryTodayUsedMinutes(
        today: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Map<String, Int> {
        val msByPackage = queryTodayUsedMs(today, zoneId)
        return msByPackage.mapValues { (_, usedMs) ->
            (usedMs / Constants.MILLIS_PER_MINUTE).toInt()
        }
    }

    fun queryTodayUsedMs(
        today: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Map<String, Long> {
        if (!permissionChecker.hasUsageAccess()) {
            return emptyMap()
        }
        val manager = usageStatsManager ?: return emptyMap()
        val nowMs = System.currentTimeMillis()
        val startOfDayMs = today.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val queryStartMs = startOfDayMs - (Constants.USAGE_MIDNIGHT_LOOKBACK_HOURS * 60L * Constants.MILLIS_PER_MINUTE)

        val entries = mutableListOf<UsageEventEntry>()
        val event = UsageEvents.Event()

        return try {
            val usageEvents = manager.queryEvents(queryStartMs, nowMs) ?: return emptyMap()
            while (usageEvents.hasNextEvent()) {
                usageEvents.getNextEvent(event)
                val packageName = event.packageName ?: continue
                when (event.eventType) {
                    UsageEvents.Event.ACTIVITY_RESUMED -> {
                        entries.add(UsageEventEntry(packageName, event.timeStamp, isResumed = true))
                    }
                    UsageEvents.Event.ACTIVITY_PAUSED -> {
                        entries.add(UsageEventEntry(packageName, event.timeStamp, isResumed = false))
                    }
                }
            }
            UsageEventCalculator.calculateUsedMsByPackage(
                events = entries,
                startOfDayMs = startOfDayMs,
                nowMs = nowMs
            )
        } catch (exception: SecurityException) {
            Log.w(TAG, "Usage Access denied during queryEvents", exception)
            emptyMap()
        }
    }

    companion object {
        private const val TAG = "UsageMonitor"
    }
}
