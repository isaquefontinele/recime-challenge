package io.github.isaquefontinele.recipes.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

/**
 * Serif headlines give recipe titles a cookbook feel, while body text stays
 * in the default sans-serif for legibility. The system serif is used to avoid
 * shipping font files.
 */
private val Display = FontFamily.Serif

private val Base = Typography()

private fun TextStyle.serif(weight: FontWeight = FontWeight.Medium) =
    copy(fontFamily = Display, fontWeight = weight)

internal val RecipesTypography = Typography(
    displayLarge = Base.displayLarge.serif(),
    displayMedium = Base.displayMedium.serif(),
    displaySmall = Base.displaySmall.serif(),
    headlineLarge = Base.headlineLarge.serif(),
    headlineMedium = Base.headlineMedium.serif(),
    headlineSmall = Base.headlineSmall.serif(),
    titleLarge = Base.titleLarge.serif(),
)
