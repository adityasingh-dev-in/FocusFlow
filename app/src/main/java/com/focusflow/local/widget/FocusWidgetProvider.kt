/*
 * File: app/src/main/java/com/focusflow/local/widget/FocusWidgetProvider.kt
 * Purpose: Updates the home-screen widget with today's study minutes and a quick Start Focus button.
 * Called by: Android AppWidgetManager on placement and periodic updates.
 * What can break it: Uses goAsync() and Dispatchers.IO so Room queries never block the main thread.
 */
package com.focusflow.local.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.RemoteViews
import com.focusflow.local.FocusFlowApp
import com.focusflow.local.MainActivity
import com.focusflow.local.R
import com.focusflow.local.focus.StreakCalculator
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class FocusWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val app = context.applicationContext as? FocusFlowApp ?: return
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val completed = app.database.appDao().observeCompletedSessions().first()
                val zone = ZoneId.systemDefault()
                val today = LocalDate.now(zone)
                val todayMinutes = completed
                    .filter { Instant.ofEpochMilli(it.endedAtMs).atZone(zone).toLocalDate() == today }
                    .sumOf { it.actualMinutes }
                val streakDays = StreakCalculator.calculateStreakDays(
                    completed.map { it.endedAtMs },
                    today = today,
                    zoneId = zone
                )
                val summary = context.getString(R.string.widget_summary_format, todayMinutes, streakDays)
                val openIntent = PendingIntent.getActivity(
                    context,
                    OPEN_WIDGET_REQUEST_CODE,
                    Intent(context, MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                for (widgetId in appWidgetIds) {
                    val views = RemoteViews(context.packageName, R.layout.widget_focus).apply {
                        setTextViewText(R.id.widget_summary, summary)
                        setOnClickPendingIntent(R.id.widget_start_button, openIntent)
                        setOnClickPendingIntent(R.id.widget_root, openIntent)
                    }
                    appWidgetManager.updateAppWidget(widgetId, views)
                }
            } catch (exception: IllegalStateException) {
                Log.w(TAG, "Widget update skipped due to state error", exception)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private const val TAG = "FocusWidgetProvider"
        private const val OPEN_WIDGET_REQUEST_CODE = 501
    }
}
