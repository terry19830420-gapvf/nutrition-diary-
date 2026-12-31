package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = SagePrimary,
    onPrimary = OnSagePrimary,
    primaryContainer = SagePrimaryContainer,
    onPrimaryContainer = OnSagePrimaryContainer,
    secondary = TerracottaSecondary,
    onSecondary = OnTerracottaSecondary,
    secondaryContainer = TerracottaSecondaryContainer,
    onSecondaryContainer = OnTerracottaSecondaryContainer,
    tertiary = YuzuTertiary,
    onTertiary = OnYuzuTertiary,
    tertiaryContainer = YuzuTertiaryContainer,
    onTertiaryContainer = OnYuzuTertiaryContainer,
    background = IvoryBackground,
    onBackground = OnIvory,
    surface = CreamSurface,
    onSurface = OnIvory,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = OnWarmSurfaceVariant,
    outline = LinenOutline,
    outlineVariant = LinenOutlineVariant,
    error = CrimsonError,
    onError = OnCrimsonError,
    errorContainer = RoseErrorContainer,
    onErrorContainer = OnRoseErrorContainer,
    surfaceContainerLowest = CreamSurface,
    surfaceContainerLow = IvoryBackground,
    surfaceContainer = WarmSurfaceVariant,
    surfaceContainerHigh = ColorMix.surfaceHighLight,
    surfaceContainerHighest = ColorMix.surfaceHighestLight
)

private val DarkColors = darkColorScheme(
    primary = DarkSagePrimary,
    onPrimary = DarkOnSagePrimary,
    primaryContainer = DarkSagePrimaryContainer,
    onPrimaryContainer = DarkOnSagePrimaryContainer,
    secondary = DarkTerracottaSecondary,
    onSecondary = DarkOnTerracottaSecondary,
    secondaryContainer = DarkTerracottaSecondaryContainer,
    onSecondaryContainer = DarkOnTerracottaSecondaryContainer,
    tertiary = DarkYuzuTertiary,
    onTertiary = DarkOnYuzuTertiary,
    tertiaryContainer = DarkYuzuTertiaryContainer,
    onTertiaryContainer = DarkOnYuzuTertiaryContainer,
    background = DarkMossBackground,
    onBackground = DarkOnMoss,
    surface = DarkMossSurface,
    onSurface = DarkOnMoss,
    surfaceVariant = DarkMossSurfaceVariant,
    onSurfaceVariant = DarkOnMossSurfaceVariant,
    outline = DarkMossOutline,
    outlineVariant = DarkMossOutlineVariant,
    error = DarkCrimsonError,
    onError = DarkOnCrimsonError,
    errorContainer = DarkRoseErrorContainer,
    onErrorContainer = DarkOnRoseErrorContainer,
    surfaceContainerLowest = DarkMossBackground,
    surfaceContainerLow = DarkMossSurface,
    surfaceContainer = DarkMossSurfaceVariant,
    surfaceContainerHigh = ColorMix.surfaceHighDark,
    surfaceContainerHighest = ColorMix.surfaceHighestDark
)

private object ColorMix {
    val surfaceHighLight = androidx.compose.ui.graphics.Color(0xFFE5DFD3)
    val surfaceHighestLight = androidx.compose.ui.graphics.Color(0xFFDCD5C7)
    val surfaceHighDark = androidx.compose.ui.graphics.Color(0xFF303A34)
    val surfaceHighestDark = androidx.compose.ui.graphics.Color(0xFF39453E)
}

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NutriTrackTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
