package com.moneytracker.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val MoneyTrackerColorScheme = darkColorScheme(
    primary = PurplePrimary,
    onPrimary = Color.White,
    primaryContainer = PurpleContainer,
    onPrimaryContainer = PurpleOnContainer,
    secondary = PurpleSecondary,
    onSecondary = Color.White,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = SurfaceDark,
    onSurface = OnBackgroundDark,
    surfaceVariant = SurfaceElevatedDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    error = ExpenseRed,
    onError = Color.White,
)

@Composable
fun MoneyTrackerTheme(content: @Composable () -> Unit) {
    // Fixed dark + purple theme by design — no light-mode toggle.
    MaterialTheme(
        colorScheme = MoneyTrackerColorScheme,
        typography = AppTypography,
        content = content,
    )
}
