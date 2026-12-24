/*
 * File: app/src/main/java/com/focusflow/local/focus/ScheduleManager.kt
 * Purpose: Schedules one-time and daily focus reminders and posts schedule notifications.
 * Called by: TimerAlarmReceiver (on boot/alarm), FocusFlowApp, and StatsViewModel/Schedule UI.
 * What can break it: Exact alarm may be denied on Android 12+; always falls back to inexact alarm.
 */
package com.focusflow.local.focus

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.focusflow.local.MainActivity
import com.focusflow.local.R
import com.focusflow.local.core.Constants
import com.focusflow.local.data.AppDao
import com.focusflow.local.data.Schedule
import java.time.LocalDateTime
import java.time.ZoneId

class ScheduleManager(
    private val context: Context,
    private val dao: AppDao,
    private val notifications: TimerNotifications
) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager

    suspend fun rescheduleAllEnabled() {
        val enabled = dao.getEnabledSchedules()
        for (schedule in enabled) {
            scheduleReminder(schedule)
        }
    }

    fun scheduleReminder(schedule: Schedule) {
        val manager = alarmManager ?: return
        if (!schedule.isEnabled) {
            cancelReminder(schedule.id)
            return
        }

        val triggerAtMs = computeNextTriggerMs(schedule.hourOfDay, schedule.minuteOfHour)
        val pendingIntent = createPendingIntent(schedule)

        try {
            val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                manager.canScheduleExactAlarms()
            } else {
                true
            }
            if (canExact) {
                manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pendingIntent)
            } else {
                manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pendingIntent)
            }
        } catch (exception: SecurityException) {
            Log.w(TAG, "Exact alarm denied for schedule ${schedule.id}; using inexact", exception)
            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pendingIntent)
        }
    }

    fun cancelReminder(scheduleId: String) {
        val intent = Intent(context, TimerAlarmReceiver::class.java).apply {
            action = Constants.ACTION_SCHEDULE_REMINDER
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            scheduleId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager?.cancel(pendingIntent)
    }

    fun showReminderNotification(title: String, durationMinutes: Int) {
        if (!notifications.hasNotificationPermission()) {
            return
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        if (manager != null) {
            val channel = NotificationChannel(
                Constants.SCHEDULE_CHANNEL_ID,
                context.getString(R.string.notif_channel_schedule_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notif_channel_schedule_desc)
            }
            manager.createNotificationChannel(channel)
        }

        val openIntent = PendingIntent.getActivity(
            context,
            OPEN_APP_REQUEST_CODE,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, Constants.SCHEDULE_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(context.getString(R.string.notif_schedule_title, title))
            .setContentText(context.getString(R.string.notif_schedule_text, durationMinutes))
            .setAutoCancel(true)
            .setContentIntent(openIntent)
            .build()

        try {
            NotificationManagerCompat.from(context)
                .notify(Constants.SCHEDULE_NOTIFICATION_ID_BASE + title.hashCode(), notification)
        } catch (exception: SecurityException) {
            Log.w(TAG, "Notification permission missing for schedule reminder", exception)
        }
    }

    private fun computeNextTriggerMs(hourOfDay: Int, minuteOfHour: Int): Long {
        val now = LocalDateTime.now()
        var target = now.withHour(hourOfDay.coerceIn(0, 23))
            .withMinute(minuteOfHour.coerceIn(0, 59))
            .withSecond(0)
            .withNano(0)
        if (!target.isAfter(now)) {
            target = target.plusDays(1)
        }
        return target.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    private fun createPendingIntent(schedule: Schedule): PendingIntent {
        val intent = Intent(context, TimerAlarmReceiver::class.java).apply {
            action = Constants.ACTION_SCHEDULE_REMINDER
            putExtra(Constants.EXTRA_SCHEDULE_TITLE, schedule.title)
            putExtra(Constants.EXTRA_SCHEDULE_MINUTES, schedule.durationMinutes)
        }
        return PendingIntent.getBroadcast(
            context,
            schedule.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        private const val TAG = "ScheduleManager"
        private const val OPEN_APP_REQUEST_CODE = 401
    }
}
