/*
 * File: app/src/main/java/com/focusflow/local/ui/limits/LimitsScreen.kt
 * Purpose: Draws the App Limits tab UI (Phase 1 placeholder layout).
 * Called by: MainActivity when the Limits tab is selected.
 * What can break it: Calling UsageStatsManager or permission checks directly here violates Rule 8.
 */
package com.focusflow.local.ui.limits

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.focusflow.local.R
import com.focusflow.local.ui.components.FocusCard
import com.focusflow.local.ui.theme.FocusFlowColors
import com.focusflow.local.ui.theme.FocusFlowDimensions

@Composable
fun LimitsScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(FocusFlowDimensions.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(FocusFlowDimensions.SectionSpacing)
    ) {
        Text(
            text = stringResource(R.string.limits_screen_title),
            style = MaterialTheme.typography.headlineMedium,
            color = FocusFlowColors.TextPrimary
        )

        FocusCard {
            Text(
                text = stringResource(R.string.limits_screen_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = FocusFlowColors.TextSecondary
            )
            Spacer(modifier = Modifier.height(FocusFlowDimensions.SectionSpacing))
            Text(
                text = stringResource(R.string.limits_safety_note),
                style = MaterialTheme.typography.labelMedium,
                color = FocusFlowColors.FocusGreen
            )
        }
    }
}
