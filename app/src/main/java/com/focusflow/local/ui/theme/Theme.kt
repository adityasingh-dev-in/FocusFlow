/*
 * File: app/src/main/java/com/focusflow/local/ui/theme/Theme.kt
 * Purpose: Defines FocusFlow's color themes (all free), typography (tabular timer numerals), and shapes.
 * Called by: MainActivity and all Compose UI screens.
 * What can break it: Hardcoding colors outside this file breaks dynamic theme switching.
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
import com.focusflow.local.core.Constants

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

private val MidnightColorScheme = darkColorScheme(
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

private val ForestColorScheme = MidnightColorScheme.copy(
    primary = Color(0xFF10B981),
    secondary = Color(0xFF34D399),
    background = Color(0xFF091310),
    surface = Color(0xFF11201B),
    surfaceVariant = Color(0xFF11201B),
    outline = Color(0xFF1E362E)
)

private val OceanColorScheme = MidnightColorScheme.copy(
    primary = Color(0xFF38BDF8),
    secondary = Color(0xFF2DD4BF),
    background = Color(0xFF08121A),
    surface = Color(0xFF10202C),
    surfaceVariant = Color(0xFF10202C),
    outline = Color(0xFF1D3547)
)

private val EmberColorScheme = MidnightColorScheme.copy(
    primary = Color(0xFFF59E0B),
    secondary = Color(0xFF10B981),
    background = Color(0xFF140E0B),
    surface = Color(0xFF211813),
    surfaceVariant = Color(0xFF211813),
    outline = Color(0xFF382920)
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
fun FocusFlowTheme(
    themeId: String = Constants.THEME_MIDNIGHT,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeId) {
        Constants.THEME_FOREST -> ForestColorScheme
        Constants.THEME_OCEAN -> OceanColorScheme
        Constants.THEME_EMBER -> EmberColorScheme
        else -> MidnightColorScheme
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = FocusFlowTypography,
        shapes = FocusFlowShapes,
        content = content
    )
}
