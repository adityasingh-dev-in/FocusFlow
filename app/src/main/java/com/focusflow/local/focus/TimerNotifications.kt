/*
 * File: app/src/main/java/com/focusflow/local/focus/TimerNotifications.kt
 * Purpose: Creates the notification channel and shows/cancels ongoing and completion timer alerts.
 * Called by: TimerManager.
 * What can break it: Missing POST_NOTIFICATIONS on Android 13+ is checked safely without crashing (Rule 9).
 */
package com.focusflow.local.focus

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.focusflow.local.MainActivity
import com.focusflow.local.R
import com.focusflow.local.core.Constants

class TimerNotifications(private val context: Context) {

    fun ensureChannel() {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        val channel = NotificationChannel(
            Constants.TIMER_CHANNEL_ID,
            context.getString(R.string.notif_channel_timer_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = context.getString(R.string.notif_channel_timer_desc)
        }
        manager.createNotificationChannel(channel)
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

    fun showRunning(tag: String, plannedMinutes: Int, isPaused: Boolean) {
        if (!hasNotificationPermission()) {
            return
        }
        ensureChannel()
        val titleRes = if (isPaused) {
            R.string.notif_timer_paused_title
        } else {
            R.string.notif_timer_running_title
        }
        val notification = NotificationCompat.Builder(context, Constants.TIMER_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(context.getString(titleRes))
            .setContentText(context.getString(R.string.notif_timer_running_text, tag, plannedMinutes))
            .setOngoing(!isPaused)
            .setOnlyAlertOnce(true)
            .setContentIntent(createOpenAppIntent())
            .build()

        postSafely(Constants.TIMER_ONGOING_NOTIFICATION_ID, notification)
    }

    fun showCompleted(tag: String, actualMinutes: Int) {
        cancelRunning()
        if (!hasNotificationPermission()) {
            return
        }
        ensureChannel()
        val notification = NotificationCompat.Builder(context, Constants.TIMER_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(context.getString(R.string.notif_timer_done_title))
            .setContentText(context.getString(R.string.notif_timer_done_text, tag, actualMinutes))
            .setAutoCancel(true)
            .setContentIntent(createOpenAppIntent())
            .build()

        postSafely(Constants.TIMER_DONE_NOTIFICATION_ID, notification)
    }

    fun cancelRunning() {
        NotificationManagerCompat.from(context).cancel(Constants.TIMER_ONGOING_NOTIFICATION_ID)
    }

    private fun postSafely(notificationId: Int, notification: android.app.Notification) {
        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (exception: SecurityException) {
            Log.w(TAG, "Notification permission missing when posting id=$notificationId", exception)
        }
    }

    private fun createOpenAppIntent(): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            OPEN_APP_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        private const val TAG = "TimerNotifications"
        private const val OPEN_APP_REQUEST_CODE = 101
    }
}
