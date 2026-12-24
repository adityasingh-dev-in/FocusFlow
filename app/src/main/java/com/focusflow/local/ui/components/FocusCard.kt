/*
 * File: app/src/main/java/com/focusflow/local/ui/components/FocusCard.kt
 * Purpose: Reusable dark card container reading colors from the active MaterialTheme.
 * Called by: FocusScreen, YouTubeScreen, LimitsScreen, StatsScreen, and CompanionBanner.
 * What can break it: Using hardcoded colors here stops Forest/Ocean/Ember themes from applying.
 */
package com.focusflow.local.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.focusflow.local.ui.theme.FocusFlowDimensions

@Composable
fun FocusCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(FocusFlowDimensions.CardCornerRadius),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = FocusFlowDimensions.CardBorderWidth,
            color = MaterialTheme.colorScheme.outline
        )
    ) {
        Column(
            modifier = Modifier.padding(FocusFlowDimensions.CardPadding),
            content = content
        )
    }
}
