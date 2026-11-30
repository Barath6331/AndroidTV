package com.reelora.tv.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.tv.material3.MaterialTheme as TvMaterialTheme
import androidx.tv.material3.darkColorScheme as tvDarkColorScheme

private val ReeloraMaterialColorScheme = darkColorScheme(
    primary = ReeloraColors.AccentViolet,
    onPrimary = ReeloraColors.TextPrimary,
    primaryContainer = ReeloraColors.SurfaceCardFocused,
    onPrimaryContainer = ReeloraColors.AccentVioletBright,
    secondary = ReeloraColors.AccentCyan,
    onSecondary = ReeloraColors.BackgroundDeep,
    secondaryContainer = ReeloraColors.AccentCyanSoft,
    onSecondaryContainer = ReeloraColors.AccentCyan,
    background = ReeloraColors.BackgroundDeep,
    onBackground = ReeloraColors.TextPrimary,
    surface = ReeloraColors.BackgroundElevated,
    onSurface = ReeloraColors.TextPrimary,
    surfaceVariant = ReeloraColors.SurfaceCard,
    onSurfaceVariant = ReeloraColors.TextSecondary,
    outline = ReeloraColors.BorderSubtle,
    error = ReeloraColors.ErrorRose,
    onError = ReeloraColors.TextPrimary
)

private val ReeloraTvColorScheme = tvDarkColorScheme(
    primary = ReeloraColors.AccentViolet,
    onPrimary = ReeloraColors.TextPrimary,
    primaryContainer = ReeloraColors.SurfaceCardFocused,
    onPrimaryContainer = ReeloraColors.AccentVioletBright,
    secondary = ReeloraColors.AccentCyan,
    onSecondary = ReeloraColors.BackgroundDeep,
    secondaryContainer = ReeloraColors.AccentCyanSoft,
    onSecondaryContainer = ReeloraColors.AccentCyan,
    background = ReeloraColors.BackgroundDeep,
    onBackground = ReeloraColors.TextPrimary,
    surface = ReeloraColors.BackgroundElevated,
    onSurface = ReeloraColors.TextPrimary,
    surfaceVariant = ReeloraColors.SurfaceCard,
    onSurfaceVariant = ReeloraColors.TextSecondary,
    border = ReeloraColors.BorderSubtle,
    error = ReeloraColors.ErrorRose,
    onError = ReeloraColors.TextPrimary
)

/**
 * Enforces REELORA's dark cinematic TV theme across both TV Material and Material3 trees.
 * Light theme is intentionally omitted per design specifications.
 */
@Composable
fun ReeloraTheme(
    content: @Composable () -> Unit
) {
    TvMaterialTheme(
        colorScheme = ReeloraTvColorScheme,
        typography = ReeloraTvTypography
    ) {
        MaterialTheme(
            colorScheme = ReeloraMaterialColorScheme,
            typography = ReeloraTypography,
            content = content
        )
    }
}
