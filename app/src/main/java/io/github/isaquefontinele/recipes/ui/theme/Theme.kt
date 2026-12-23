package io.github.isaquefontinele.recipes.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

internal val LightColors = lightColorScheme(
    primary = Blue40,
    onPrimary = Neutral98,
    primaryContainer = Blue90,
    onPrimaryContainer = Blue10,
    secondary = Honey40,
    onSecondary = Neutral98,
    secondaryContainer = Honey90,
    onSecondaryContainer = Honey10,
    tertiary = Herb40,
    onTertiary = Neutral98,
    tertiaryContainer = Herb90,
    onTertiaryContainer = Herb10,
    error = Red40,
    onError = Neutral98,
    errorContainer = Red90,
    onErrorContainer = Red10,
    background = Neutral98,
    onBackground = Neutral10,
    surface = Neutral98,
    onSurface = Neutral10,
    surfaceVariant = NeutralVariant90,
    onSurfaceVariant = NeutralVariant30,
    surfaceContainerLowest = Neutral98,
    surfaceContainerLow = Neutral96,
    surfaceContainer = Neutral94,
    surfaceContainerHigh = Neutral90,
    surfaceContainerHighest = NeutralVariant90,
    outline = NeutralVariant50,
    outlineVariant = NeutralVariant80,
)

internal val DarkColors = darkColorScheme(
    primary = Blue80,
    onPrimary = Blue20,
    primaryContainer = Blue30,
    onPrimaryContainer = Blue90,
    secondary = Honey80,
    onSecondary = Honey20,
    secondaryContainer = Honey30,
    onSecondaryContainer = Honey90,
    tertiary = Herb80,
    onTertiary = Herb20,
    tertiaryContainer = Herb30,
    onTertiaryContainer = Herb90,
    error = Red80,
    onError = Red20,
    errorContainer = Red30,
    onErrorContainer = Red90,
    background = Neutral6,
    onBackground = Neutral90,
    surface = Neutral6,
    onSurface = Neutral90,
    surfaceVariant = NeutralVariant30,
    onSurfaceVariant = NeutralVariant80,
    surfaceContainerLowest = Neutral6,
    surfaceContainerLow = Neutral10,
    surfaceContainer = Neutral12,
    surfaceContainerHigh = Neutral17,
    surfaceContainerHighest = Neutral22,
    outline = NeutralVariant50,
    outlineVariant = NeutralVariant30,
)

/**
 * App theme. Dynamic color is intentionally not used so the brand palette
 * stays consistent across devices.
 */
@Composable
fun RecipesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme: ColorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = RecipesTypography,
        shapes = RecipesShapes,
        content = content,
    )
}
