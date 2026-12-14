package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val VidyaPulseLightColorScheme = lightColorScheme(
    primary = NavyDeep,
    onPrimary = CrispWhite,
    primaryContainer = SoftIndigoBg,
    onPrimaryContainer = NavyDeep,
    secondary = RoyalBlue,
    onSecondary = CrispWhite,
    secondaryContainer = SlateSurfaceVariant,
    onSecondaryContainer = NavyPrimary,
    tertiary = EmeraldSuccess,
    onTertiary = CrispWhite,
    tertiaryContainer = EmeraldSoft,
    onTertiaryContainer = EmeraldDark,
    error = LiveRed,
    onError = CrispWhite,
    errorContainer = LiveRedSoft,
    onErrorContainer = LiveRedDark,
    background = SlateSurface,
    onBackground = TextPrimaryDark,
    surface = CrispWhite,
    onSurface = TextPrimaryDark,
    surfaceVariant = SlateSurfaceVariant,
    onSurfaceVariant = TextSecondaryDark,
    outline = SlateBorder
)

private val VidyaPulseDarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = CrispWhite,
    primaryContainer = NavyElevated,
    onPrimaryContainer = CrispWhite,
    secondary = RoyalBlue,
    onSecondary = CrispWhite,
    tertiary = EmeraldSuccess,
    onTertiary = CrispWhite,
    error = LiveRed,
    onError = CrispWhite,
    background = NavyDeep,
    onBackground = CrispWhite,
    surface = NavyPrimary,
    onSurface = CrispWhite,
    surfaceVariant = NavyElevated,
    onSurfaceVariant = SlateBorder,
    outline = NavyElevated
)

val VidyaPulseShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun VidyaPulseTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) VidyaPulseDarkColorScheme else VidyaPulseLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = VidyaPulseShapes,
        content = content
    )
}
