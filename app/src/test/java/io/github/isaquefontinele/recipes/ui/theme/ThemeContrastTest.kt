package io.github.isaquefontinele.recipes.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

/** WCAG AA: 4.5:1 for text. */
class ThemeContrastTest {

    @Test
    fun `text is readable in the light theme`() = assertReadable(LightColors)

    @Test
    fun `text is readable in the dark theme`() = assertReadable(DarkColors)

    private fun assertReadable(colors: ColorScheme) {
        val surfaces = with(colors) {
            mapOf(
                "surface" to surface,
                "surfaceContainerLow" to surfaceContainerLow,
                "surfaceContainer" to surfaceContainer,
                "surfaceContainerHigh" to surfaceContainerHigh,
            )
        }
        val texts = with(colors) {
            mapOf(
                "onSurface" to onSurface,
                "onSurfaceVariant" to onSurfaceVariant,
                "primary" to primary,
                "error" to error,
            )
        }
        for ((surfaceName, surface) in surfaces) {
            for ((textName, text) in texts) assertContrast("$textName on $surfaceName", text, surface)
        }
        assertContrast("onPrimary", colors.onPrimary, colors.primary)
        assertContrast("onPrimaryContainer", colors.onPrimaryContainer, colors.primaryContainer)
        assertContrast("onSecondaryContainer", colors.onSecondaryContainer, colors.secondaryContainer)
        assertContrast("onTertiaryContainer", colors.onTertiaryContainer, colors.tertiaryContainer)
    }

    private fun assertContrast(name: String, text: Color, background: Color) {
        val (darker, lighter) = listOf(text.luminance(), background.luminance()).sorted()
        val ratio = (lighter + 0.05f) / (darker + 0.05f)
        assertTrue("$name has a contrast of $ratio", ratio >= 4.5f)
    }
}
