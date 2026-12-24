/*
 * File: app/src/main/java/com/focusflow/local/ui/theme/Theme.kt
 * Purpose: Defines FocusFlow's color palette, typography (including tabular timer numerals), and shapes.
 * Called by: MainActivity and all Compose UI screens.
 * What can break it: Hardcoding colors outside this file breaks consistency across future themes (Phase 8).
 */
package com.focusflow.local.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object FocusFlowColors {
    val Background = Color(0xFF0B0E14)
    val CardSurface = Color(0xFF151923)
    val CardBorder = Color(0xFF232938)
    val FocusGreen = Color(0xFF10B981)
    val TimerIndigo = Color(0xFF6366F1)
    val StrictRed = Color(0xFFEF4444)
    val TextPrimary = Color(0xFFF3F4F6)
    val TextSecondary = Color(0xFF9CA3AF)
    val OnAccent = Color(0xFFFFFFFF)
}

object FocusFlowDimensions {
    val CardCornerRadius = 16.dp
    val CardBorderWidth = 1.dp
    val ScreenPadding = 16.dp
    val CardPadding = 16.dp
    val SectionSpacing = 12.dp
}

private val FocusFlowDarkColorScheme = darkColorScheme(
    primary = FocusFlowColors.TimerIndigo,
    onPrimary = FocusFlowColors.OnAccent,
    secondary = FocusFlowColors.FocusGreen,
    onSecondary = FocusFlowColors.Background,
    error = FocusFlowColors.StrictRed,
    onError = FocusFlowColors.OnAccent,
    background = FocusFlowColors.Background,
    onBackground = FocusFlowColors.TextPrimary,
    surface = FocusFlowColors.CardSurface,
    onSurface = FocusFlowColors.TextPrimary,
    surfaceVariant = FocusFlowColors.CardSurface,
    onSurfaceVariant = FocusFlowColors.TextSecondary,
    outline = FocusFlowColors.CardBorder
)

val FocusFlowTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 56.sp,
        lineHeight = 64.sp,
        letterSpacing = (-1).sp,
        // Tabular numerals prevent digits from shifting horizontally as the countdown ticks.
        fontFeatureSettings = "tnum"
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 32.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

private val FocusFlowShapes = Shapes(
    medium = RoundedCornerShape(FocusFlowDimensions.CardCornerRadius),
    large = RoundedCornerShape(FocusFlowDimensions.CardCornerRadius)
)

@Composable
fun FocusFlowTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FocusFlowDarkColorScheme,
        typography = FocusFlowTypography,
        shapes = FocusFlowShapes,
        content = content
    )
}
