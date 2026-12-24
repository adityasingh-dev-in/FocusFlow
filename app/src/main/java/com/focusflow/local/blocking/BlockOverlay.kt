/*
 * File: app/src/main/java/com/focusflow/local/blocking/BlockOverlay.kt
 * Purpose: Shows and dismisses the blocked / "Pause & Breathe" overlay via TYPE_ACCESSIBILITY_OVERLAY.
 * Called by: FocusAccessibilityService.
 * What can break it: Calling addView without a valid AccessibilityService context throws BadTokenException;
 * caught and logged safely so the service never crashes (Rule 9, Rule 10).
 */
package com.focusflow.local.blocking

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.focusflow.local.R

class BlockOverlay(private val serviceContext: Context) {

    private val windowManager =
        serviceContext.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
    private val mainHandler = Handler(Looper.getMainLooper())

    private var overlayView: View? = null
    private var currentPackageName: String? = null
    private var countdownRunnable: Runnable? = null

    fun isShowingFor(packageName: String): Boolean {
        return overlayView != null && currentPackageName == packageName
    }

    fun showBlocked(
        packageName: String,
        message: String,
        onCloseApp: () -> Unit
    ) {
        if (isShowingFor(packageName)) {
            return
        }
        dismiss()
        val manager = windowManager ?: return

        val container = createBaseContainer()
        val titleView = createTitleText(serviceContext.getString(R.string.overlay_blocked_title))
        val bodyView = createBodyText(message)
        val closeButton = Button(serviceContext).apply {
            text = serviceContext.getString(R.string.overlay_btn_close_app)
            setBackgroundColor(Color.parseColor("#EF4444"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                dismiss()
                onCloseApp()
            }
        }

        container.addView(titleView)
        container.addView(bodyView)
        container.addView(closeButton)
        attachView(manager, container, packageName)
    }

    fun showPauseAndBreathe(
        packageName: String,
        delaySeconds: Int,
        onContinue: () -> Unit,
        onCloseApp: () -> Unit
    ) {
        if (isShowingFor(packageName)) {
            return
        }
        dismiss()
        val manager = windowManager ?: return

        val container = createBaseContainer()
        val titleView = createTitleText(serviceContext.getString(R.string.overlay_breathe_title))
        val safeSeconds = delaySeconds.coerceAtLeast(1)
        val countdownView = createBodyText(
            serviceContext.getString(R.string.overlay_breathe_countdown, safeSeconds)
        )

        val continueButton = Button(serviceContext).apply {
            text = serviceContext.getString(R.string.overlay_btn_continue)
            isEnabled = false
            setBackgroundColor(Color.parseColor("#10B981"))
            setTextColor(Color.parseColor("#0B0E14"))
            setOnClickListener {
                dismiss()
                onContinue()
            }
        }

        val closeButton = Button(serviceContext).apply {
            text = serviceContext.getString(R.string.overlay_btn_close_app)
            setBackgroundColor(Color.parseColor("#6366F1"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                dismiss()
                onCloseApp()
            }
        }

        container.addView(titleView)
        container.addView(countdownView)
        container.addView(continueButton)
        container.addView(closeButton)

        if (!attachView(manager, container, packageName)) {
            return
        }

        var remainingSeconds = safeSeconds
        val runnable = object : Runnable {
            override fun run() {
                if (overlayView == null) {
                    return
                }
                remainingSeconds -= 1
                if (remainingSeconds <= 0) {
                    countdownView.text = serviceContext.getString(R.string.overlay_breathe_ready)
                    continueButton.isEnabled = true
                } else {
                    countdownView.text = serviceContext.getString(
                        R.string.overlay_breathe_countdown,
                        remainingSeconds
                    )
                    mainHandler.postDelayed(this, 1_000L)
                }
            }
        }
        countdownRunnable = runnable
        mainHandler.postDelayed(runnable, 1_000L)
    }

    fun dismiss() {
        countdownRunnable?.let { mainHandler.removeCallbacks(it) }
        countdownRunnable = null
        val view = overlayView ?: return
        val manager = windowManager
        overlayView = null
        currentPackageName = null
        if (manager != null) {
            try {
                manager.removeView(view)
            } catch (exception: IllegalArgumentException) {
                Log.w(TAG, "Overlay view was already detached", exception)
            }
        }
    }

    private fun attachView(
        manager: WindowManager,
        view: View,
        packageName: String
    ): Boolean {
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )
        return try {
            manager.addView(view, params)
            overlayView = view
            currentPackageName = packageName
            true
        } catch (exception: WindowManager.BadTokenException) {
            Log.e(TAG, "Could not attach accessibility overlay", exception)
            false
        } catch (exception: SecurityException) {
            Log.e(TAG, "Permission error attaching accessibility overlay", exception)
            false
        }
    }

    private fun createBaseContainer(): LinearLayout {
        return LinearLayout(serviceContext).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#F20B0E14"))
            setPadding(64, 64, 64, 64)
        }
    }

    private fun createTitleText(title: String): TextView {
        return TextView(serviceContext).apply {
            text = title
            textSize = 24f
            setTextColor(Color.parseColor("#F3F4F6"))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 24)
        }
    }

    private fun createBodyText(body: String): TextView {
        return TextView(serviceContext).apply {
            text = body
            textSize = 16f
            setTextColor(Color.parseColor("#9CA3AF"))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 48)
        }
    }

    companion object {
        private const val TAG = "BlockOverlay"
    }
}
