/*
 * File: app/src/main/java/com/focusflow/local/ui/stats/StatsScreen.kt
 * Purpose: Draws the Stats tab UI (Phase 1 placeholder layout).
 * Called by: MainActivity when the Stats tab is selected.
 * What can break it: Querying Room directly inside this composable violates Rule 8.
 */
package com.focusflow.local.ui.stats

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
fun StatsScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(FocusFlowDimensions.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(FocusFlowDimensions.SectionSpacing)
    ) {
        Text(
            text = stringResource(R.string.stats_screen_title),
            style = MaterialTheme.typography.headlineMedium,
            color = FocusFlowColors.TextPrimary
        )

        FocusCard {
            Text(
                text = stringResource(R.string.stats_screen_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = FocusFlowColors.TextSecondary
            )
            Spacer(modifier = Modifier.height(FocusFlowDimensions.SectionSpacing))
            Text(
                text = stringResource(R.string.stats_privacy_note),
                style = MaterialTheme.typography.labelMedium,
                color = FocusFlowColors.FocusGreen
            )
        }
    }
}
