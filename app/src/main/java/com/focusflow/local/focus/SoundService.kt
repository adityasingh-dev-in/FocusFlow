/*
 * File: app/src/main/java/com/focusflow/local/focus/SoundService.kt
 * Purpose: Plays self-generated ambient focus audio (Rain, White Noise, Lo-Fi Pad) in a foreground service.
 * Called by: TimerManager and FocusViewModel.
 * What can break it: Always runs audio synthesis off the main thread and releases AudioTrack on stop (Rule 13).
 */
package com.focusflow.local.focus

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.focusflow.local.MainActivity
import com.focusflow.local.R
import com.focusflow.local.core.Constants
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

class SoundService : Service() {

    @Volatile
    private var isPlaying = false
    private var audioThread: Thread? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            Constants.ACTION_STOP_SOUND -> {
                stopPlayback()
                stopSelf()
                return START_NOT_STICKY
            }
            Constants.ACTION_START_SOUND -> {
                val soundType = intent.getStringExtra(Constants.EXTRA_SOUND_TYPE)
                    ?: Constants.SOUND_OFF
                if (soundType == Constants.SOUND_OFF) {
                    stopPlayback()
                    stopSelf()
                    return START_NOT_STICKY
                }
                startForegroundWithNotification(soundType)
                startPlayback(soundType)
                return START_STICKY
            }
            else -> return START_NOT_STICKY
        }
    }

    override fun onDestroy() {
        stopPlayback()
        super.onDestroy()
    }

    private fun startForegroundWithNotification(soundType: String) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        if (manager != null) {
            val channel = NotificationChannel(
                Constants.SOUND_CHANNEL_ID,
                getString(R.string.notif_channel_sound_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.notif_channel_sound_desc)
            }
            manager.createNotificationChannel(channel)
        }

        val labelRes = when (soundType) {
            Constants.SOUND_RAIN -> R.string.focus_sound_rain
            Constants.SOUND_WHITE_NOISE -> R.string.focus_sound_white_noise
            Constants.SOUND_LOFI -> R.string.focus_sound_lofi
            else -> R.string.focus_sound_off
        }
        val openIntent = PendingIntent.getActivity(
            this,
            OPEN_REQUEST_CODE,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, Constants.SOUND_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle(getString(R.string.notif_sound_playing_title))
            .setContentText(getString(R.string.notif_sound_playing_text, getString(labelRes)))
            .setOngoing(true)
            .setContentIntent(openIntent)
            .build()

        startForeground(Constants.SOUND_NOTIFICATION_ID, notification)
    }

    private fun startPlayback(soundType: String) {
        stopPlayback()
        isPlaying = true
        val thread = Thread {
            val sampleRate = Constants.SOUND_SAMPLE_RATE_HZ
            val minBuffer = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(2048)

            var track: AudioTrack? = null
            try {
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuffer)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                track.play()
                val buffer = ShortArray(minBuffer / 2)
                var phase = 0.0
                var brownLast = 0.0
                val random = Random(System.currentTimeMillis())

                while (isPlaying) {
                    for (i in buffer.indices) {
                        val sample = when (soundType) {
                            Constants.SOUND_WHITE_NOISE -> random.nextDouble(-0.22, 0.22)
                            Constants.SOUND_RAIN -> {
                                // Low-pass filtered noise approximates soft steady rainfall.
                                val white = random.nextDouble(-0.35, 0.35)
                                brownLast = (brownLast + (0.04 * white)) / 1.04
                                brownLast * 2.4
                            }
                            Constants.SOUND_LOFI -> {
                                // Warm gentle two-note harmonic pad.
                                phase += 1.0 / sampleRate
                                val toneA = sin(2.0 * PI * 196.0 * phase)
                                val toneB = sin(2.0 * PI * 293.66 * phase)
                                (toneA * 0.12 + toneB * 0.08)
                            }
                            else -> 0.0
                        }
                        buffer[i] = (sample * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                            .toShort()
                    }
                    track.write(buffer, 0, buffer.size)
                }
            } catch (exception: IllegalStateException) {
                Log.w(TAG, "AudioTrack stopped unexpectedly", exception)
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (exception: IllegalStateException) {
                    Log.w(TAG, "AudioTrack cleanup warning", exception)
                }
            }
        }
        audioThread = thread
        thread.start()
    }

    private fun stopPlayback() {
        isPlaying = false
        audioThread?.interrupt()
        audioThread = null
    }

    companion object {
        private const val TAG = "SoundService"
        private const val OPEN_REQUEST_CODE = 301

        fun start(context: Context, soundType: String) {
            if (soundType == Constants.SOUND_OFF) {
                stop(context)
                return
            }
            val intent = Intent(context, SoundService::class.java).apply {
                action = Constants.ACTION_START_SOUND
                putExtra(Constants.EXTRA_SOUND_TYPE, soundType)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, SoundService::class.java).apply {
                action = Constants.ACTION_STOP_SOUND
            }
            try {
                context.startService(intent)
            } catch (exception: IllegalStateException) {
                Log.w(TAG, "Could not send stop intent to SoundService", exception)
            }
        }
    }
}
