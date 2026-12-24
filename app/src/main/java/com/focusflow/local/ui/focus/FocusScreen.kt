/*
 * File: app/src/main/java/com/focusflow/local/ui/focus/FocusScreen.kt
 * Purpose: Draws the Focus tab UI (Phase 1 placeholder layout for timer and streak).
 * Called by: MainActivity when the Focus tab is selected.
 * What can break it: Placing database or timer logic inside this composable violates Rule 8.
 */
package com.focusflow.local.ui.focus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.focusflow.local.R
import com.focusflow.local.ui.components.FocusCard
import com.focusflow.local.ui.theme.FocusFlowColors
import com.focusflow.local.ui.theme.FocusFlowDimensions

@Composable
fun FocusScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(FocusFlowDimensions.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(FocusFlowDimensions.SectionSpacing)
    ) {
        Text(
            text = stringResource(R.string.focus_screen_title),
            style = MaterialTheme.typography.headlineMedium,
            color = FocusFlowColors.TextPrimary
        )

        FocusCard {
            Column(
                modifier = Modifier.padding(vertical = FocusFlowDimensions.CardPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.focus_timer_placeholder),
                    style = MaterialTheme.typography.displayLarge,
                    color = FocusFlowColors.TimerIndigo
                )
                Spacer(modifier = Modifier.height(FocusFlowDimensions.SectionSpacing))
                Text(
                    text = stringResource(R.string.focus_streak_label),
                    style = MaterialTheme.typography.titleMedium,
                    color = FocusFlowColors.FocusGreen
                )
            }
        }

        FocusCard {
            Text(
                text = stringResource(R.string.focus_screen_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = FocusFlowColors.TextSecondary
            )
            Spacer(modifier = Modifier.height(FocusFlowDimensions.SectionSpacing))
            Text(
                text = stringResource(R.string.focus_strict_note),
                style = MaterialTheme.typography.labelMedium,
                color = FocusFlowColors.StrictRed
            )
        }
    }
}
