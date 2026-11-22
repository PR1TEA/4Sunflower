// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = SunflowerPrimaryLight,
    onPrimary = SunflowerOnPrimaryLight,
    primaryContainer = SunflowerPrimaryContainerLight,
    onPrimaryContainer = SunflowerOnPrimaryContainerLight,
    inversePrimary = SunflowerPrimaryDark,
    secondary = SunflowerSecondaryLight,
    onSecondary = SunflowerOnSecondaryLight,
    secondaryContainer = SunflowerSecondaryContainerLight,
    onSecondaryContainer = SunflowerOnSecondaryContainerLight,
    tertiary = SunflowerTertiaryLight,
    onTertiary = SunflowerOnTertiaryLight,
    tertiaryContainer = SunflowerTertiaryContainerLight,
    onTertiaryContainer = SunflowerOnTertiaryContainerLight,
    background = SunflowerBackgroundLight,
    onBackground = SunflowerOnBackgroundLight,
    surface = SunflowerSurfaceLight,
    onSurface = SunflowerOnSurfaceLight,
    surfaceVariant = SunflowerSurfaceVariantLight,
    onSurfaceVariant = SunflowerOnSurfaceVariantLight,
    surfaceTint = SunflowerPrimaryLight,
    inverseSurface = SunflowerInverseSurfaceLight,
    inverseOnSurface = SunflowerInverseOnSurfaceLight,
    outline = SunflowerOutlineLight,
    outlineVariant = SunflowerOutlineVariantLight,
    surfaceBright = SunflowerSurfaceBrightLight,
    surfaceDim = SunflowerSurfaceDimLight,
    surfaceContainerLowest = SunflowerSurfaceContainerLowestLight,
    surfaceContainerLow = SunflowerSurfaceContainerLowLight,
    surfaceContainer = SunflowerSurfaceContainerLight,
    surfaceContainerHigh = SunflowerSurfaceContainerHighLight,
    surfaceContainerHighest = SunflowerSurfaceContainerHighestLight,
)

private val DarkColorScheme = darkColorScheme(
    primary = SunflowerPrimaryDark,
    onPrimary = SunflowerOnPrimaryDark,
    primaryContainer = SunflowerPrimaryContainerDark,
    onPrimaryContainer = SunflowerOnPrimaryContainerDark,
    inversePrimary = SunflowerPrimaryLight,
    secondary = SunflowerSecondaryDark,
    onSecondary = SunflowerOnSecondaryDark,
    secondaryContainer = SunflowerSecondaryContainerDark,
    onSecondaryContainer = SunflowerOnSecondaryContainerDark,
    tertiary = SunflowerTertiaryDark,
    onTertiary = SunflowerOnTertiaryDark,
    tertiaryContainer = SunflowerTertiaryContainerDark,
    onTertiaryContainer = SunflowerOnTertiaryContainerDark,
    background = SunflowerBackgroundDark,
    onBackground = SunflowerOnBackgroundDark,
    surface = SunflowerSurfaceDark,
    onSurface = SunflowerOnSurfaceDark,
    surfaceVariant = SunflowerSurfaceVariantDark,
    onSurfaceVariant = SunflowerOnSurfaceVariantDark,
    surfaceTint = SunflowerPrimaryDark,
    inverseSurface = SunflowerInverseSurfaceDark,
    inverseOnSurface = SunflowerInverseOnSurfaceDark,
    outline = SunflowerOutlineDark,
    outlineVariant = SunflowerOutlineVariantDark,
    surfaceBright = SunflowerSurfaceBrightDark,
    surfaceDim = SunflowerSurfaceDimDark,
    surfaceContainerLowest = SunflowerSurfaceContainerLowestDark,
    surfaceContainerLow = SunflowerSurfaceContainerLowDark,
    surfaceContainer = SunflowerSurfaceContainerDark,
    surfaceContainerHigh = SunflowerSurfaceContainerHighDark,
    surfaceContainerHighest = SunflowerSurfaceContainerHighestDark,
)

/**
 * App 主題。
 *
 * 刻意不啟用 dynamic color：使用者指定的是這組柔和的太陽花色票，
 * 若跟隨桌布取色就失去意義了。
 */
@Composable
fun FourSunflowerTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val view = LocalView.current
    val activity = LocalContext.current.findActivity()
    if (!view.isInEditMode && activity != null) {
        SideEffect {
            // 系統列的圖示顏色必須跟著 App 主題走，
            // 否則「系統淺色 + App 深色」時狀態列圖示會看不見。
            WindowCompat.getInsetsController(activity.window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content,
    )
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
