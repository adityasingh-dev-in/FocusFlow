/*
 * File: app/src/main/java/com/focusflow/local/ui/components/FocusCard.kt
 * Purpose: Reusable dark card container with the project border and corner radius.
 * Called by: FocusScreen, YouTubeScreen, LimitsScreen, and StatsScreen.
 * What can break it: Removing the border makes cards blend too closely into the dark background.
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.focusflow.local.ui.theme.FocusFlowColors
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
            containerColor = FocusFlowColors.CardSurface
        ),
        border = BorderStroke(
            width = FocusFlowDimensions.CardBorderWidth,
            color = FocusFlowColors.CardBorder
        )
    ) {
        Column(
            modifier = Modifier.padding(FocusFlowDimensions.CardPadding),
            content = content
        )
    }
}
