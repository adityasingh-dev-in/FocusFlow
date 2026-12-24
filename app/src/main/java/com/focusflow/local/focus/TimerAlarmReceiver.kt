/*
 * File: app/src/main/java/com/focusflow/local/focus/TimerAlarmReceiver.kt
 * Purpose: Receives timer completion alarms and BOOT_COMPLETED broadcasts to recover running sessions.
 * Called by: Android AlarmManager and system boot broadcast defined in AndroidManifest.xml.
 * What can break it: Long work without goAsync() can be killed before Room finishes writing.
 */
package com.focusflow.local.focus

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.focusflow.local.FocusFlowApp
import com.focusflow.local.core.Constants
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TimerAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val app = context.applicationContext as? FocusFlowApp ?: return
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                when (action) {
                    Constants.ACTION_TIMER_FINISHED -> app.timerManager.completeIfExpired()
                    Intent.ACTION_BOOT_COMPLETED -> app.timerManager.recoverAfterReboot()
                }
            } catch (exception: IllegalStateException) {
                Log.e(TAG, "Failed handling broadcast action=$action", exception)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private const val TAG = "TimerAlarmReceiver"
    }
}
