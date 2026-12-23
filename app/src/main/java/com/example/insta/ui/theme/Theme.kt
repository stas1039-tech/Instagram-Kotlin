package com.example.insta.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = TricolorBlue,
    onPrimary = Color.White,
    primaryContainer = TricolorBlue.copy(alpha = 0.12f),
    onPrimaryContainer = BrandDeepBlue,
    secondary = TricolorRed,
    onSecondary = Color.White,
    secondaryContainer = TricolorRed.copy(alpha = 0.12f),
    onSecondaryContainer = BrandDeepRed,
    tertiary = BrandLightBlue,
    background = InstaBackground,
    onBackground = InstaOnBackground,
    surface = InstaSurface,
    onSurface = InstaOnSurface,
    surfaceVariant = InstaSurfaceVariant,
    onSurfaceVariant = InstaGray,
    outline = InstaOutline,
    outlineVariant = InstaOutline,
    error = TricolorRed,
)

private val DarkColors = darkColorScheme(
    primary = BrandLightBlue,
    onPrimary = Color.White,
    primaryContainer = TricolorBlue.copy(alpha = 0.30f),
    onPrimaryContainer = Color(0xFFD6E4FF),
    secondary = TricolorRed,
    onSecondary = Color.White,
    secondaryContainer = TricolorRed.copy(alpha = 0.30f),
    onSecondaryContainer = Color(0xFFFFDAD6),
    tertiary = BrandLightBlue,
    background = InstaDarkBackground,
    onBackground = InstaDarkOnSurface,
    surface = InstaDarkSurface,
    onSurface = InstaDarkOnSurface,
    surfaceVariant = InstaDarkSurfaceVariant,
    onSurfaceVariant = InstaGray,
    outline = InstaDarkOutline,
    outlineVariant = InstaDarkOutline,
    error = Color(0xFFFFB4AB),
)

@Composable
fun InstaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = InstaTypography,
        content = content,
    )
}
