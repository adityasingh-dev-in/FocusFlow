/*
 * File: app/src/main/java/com/focusflow/local/youtube/PlayerScreen.kt
 * Purpose: Embedded YouTube IFrame study player with referrer base URL, progress saving, and end screen.
 * Called by: YouTubeScreen when the user taps a synced video.
 * What can break it: Must load with base URL https://com.focusflow.local to prevent Error 153.
 * Destroys the WebView on dispose to avoid memory leaks.
 */
package com.focusflow.local.youtube

import android.annotation.SuppressLint
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.focusflow.local.R
import com.focusflow.local.core.Constants
import com.focusflow.local.data.StudyVideo
import com.focusflow.local.ui.theme.FocusFlowColors
import com.focusflow.local.ui.theme.FocusFlowDimensions

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PlayerScreen(
    video: StudyVideo,
    onProgressUpdate: (positionSec: Int) -> Unit,
    onMarkWatched: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showEndedOverlay by remember { mutableStateOf(false) }
    var showEmbedError by remember { mutableStateOf(false) }
    var markedWatchedThisPlay by remember { mutableStateOf(video.isWatched) }

    val webView = remember(video.videoId) {
        WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    // Block navigation out of the study player to regular YouTube pages.
                    return true
                }
            }
            addJavascriptInterface(
                PlayerBridge(
                    onProgress = { currentSec, durationSec ->
                        onProgressUpdate(currentSec)
                        val reachedThreshold = durationSec > 0 &&
                            (currentSec.toDouble() / durationSec.toDouble()) >=
                            Constants.YOUTUBE_WATCHED_THRESHOLD_RATIO
                        if (reachedThreshold && !markedWatchedThisPlay) {
                            markedWatchedThisPlay = true
                            onMarkWatched()
                        }
                    },
                    onEnded = {
                        if (!markedWatchedThisPlay) {
                            markedWatchedThisPlay = true
                            onMarkWatched()
                        }
                        showEndedOverlay = true
                    },
                    onEmbedError = {
                        // Do not mark un-embeddable videos as watched.
                        showEmbedError = true
                    }
                ),
                "FocusFlowPlayer"
            )
            loadDataWithBaseURL(
                Constants.YOUTUBE_PLAYER_BASE_URL,
                buildPlayerHtml(video.videoId, video.lastPositionSec),
                "text/html",
                "UTF-8",
                null
            )
        }
    }

    DisposableEffect(webView) {
        onDispose {
            webView.stopLoading()
            webView.destroy()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(FocusFlowColors.Background)
            .padding(FocusFlowDimensions.ScreenPadding)
    ) {
        OutlinedButton(onClick = onClose) {
            Text(stringResource(R.string.youtube_player_back))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = video.title,
            style = MaterialTheme.typography.titleMedium,
            color = FocusFlowColors.TextPrimary
        )
        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            AndroidView(
                factory = { webView },
                modifier = Modifier.fillMaxSize()
            )

            // Our own end screen covers YouTube's related-video suggestions on completion.
            if (showEndedOverlay || showEmbedError) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(FocusFlowColors.Background)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(
                            if (showEmbedError) {
                                R.string.youtube_player_embed_error
                            } else {
                                R.string.youtube_player_ended_title
                            }
                        ),
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (showEmbedError) FocusFlowColors.StrictRed else FocusFlowColors.FocusGreen
                    )
                    if (!showEmbedError) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.youtube_player_ended_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = FocusFlowColors.TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onClose) {
                        Text(stringResource(R.string.youtube_player_back))
                    }
                }
            }
        }
    }
}

private class PlayerBridge(
    private val onProgress: (currentSec: Int, durationSec: Int) -> Unit,
    private val onEnded: () -> Unit,
    private val onEmbedError: () -> Unit
) {
    @JavascriptInterface
    fun onTimeUpdate(currentSec: Int, durationSec: Int) {
        onProgress(currentSec, durationSec)
    }

    @JavascriptInterface
    fun onEnded() {
        onEnded.invoke()
    }

    @JavascriptInterface
    fun onError(code: Int) {
        onEmbedError()
    }
}

private fun buildPlayerHtml(videoId: String, startSeconds: Int): String {
    val safeId = videoId.replace(Regex("[^A-Za-z0-9_-]"), "")
    val safeStart = startSeconds.coerceAtLeast(0)
    return """
        <!DOCTYPE html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1.0">
          <style>
            html, body, #player { margin: 0; padding: 0; width: 100%; height: 100%; background: #0B0E14; }
          </style>
        </head>
        <body>
          <div id="player"></div>
          <script src="https://www.youtube.com/iframe_api"></script>
          <script>
            var player;
            var timer;
            function onYouTubeIframeAPIReady() {
              player = new YT.Player('player', {
                videoId: '$safeId',
                playerVars: { 'rel': 0, 'modestbranding': 1, 'start': $safeStart },
                events: {
                  'onStateChange': function(e) {
                    if (e.data === YT.PlayerState.PLAYING) {
                      clearInterval(timer);
                      timer = setInterval(function() {
                        if (player && player.getCurrentTime && player.getDuration) {
                          FocusFlowPlayer.onTimeUpdate(Math.floor(player.getCurrentTime()), Math.floor(player.getDuration()));
                        }
                      }, 5000);
                    } else if (e.data === YT.PlayerState.ENDED) {
                      clearInterval(timer);
                      FocusFlowPlayer.onEnded();
                    } else {
                      clearInterval(timer);
                    }
                  },
                  'onError': function(e) {
                    clearInterval(timer);
                    FocusFlowPlayer.onError(e.data || 0);
                  }
                }
              });
            }
          </script>
        </body>
        </html>
    """.trimIndent()
}
