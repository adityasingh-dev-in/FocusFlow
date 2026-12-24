/*
 * File: app/src/main/java/com/focusflow/local/ui/companion/CompanionBanner.kt
 * Purpose: Draws a minimal, flat, Regain-inspired companion nudge card with gentle animation.
 * Called by: FocusScreen.
 * What can break it: Keep colors flat and minimal (no heavy gradients) per user preference.
 */
package com.focusflow.local.ui.companion

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.focusflow.local.ui.components.FocusCard
import com.focusflow.local.ui.theme.FocusFlowColors

@Composable
fun CompanionBanner(
    isRunning: Boolean,
    streakDays: Int,
    recentCompletedCount: Int,
    modifier: Modifier = Modifier
) {
    val message = CompanionMessages.messageFor(
        isRunning = isRunning,
        streakDays = streakDays,
        recentCompletedCount = recentCompletedCount
    )
    FocusCard(modifier = modifier.animateContentSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(
                        if (isRunning) FocusFlowColors.TimerIndigo else FocusFlowColors.FocusGreen
                    )
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = FocusFlowColors.TextPrimary
            )
        }
    }
}
