package io.github.isaquefontinele.recipes.ui.recipedetail

import io.github.isaquefontinele.recipes.domain.model.Ingredient
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.floor

private val fractions = mapOf(0.25 to "¼", 0.5 to "½", 0.75 to "¾")

internal fun Ingredient.formattedAmount(locale: Locale = Locale.getDefault()): String? =
    quantity?.let { listOfNotNull(it.format(locale), unit).joinToString(" ") }

private fun Double.format(locale: Locale): String {
    val formatter = NumberFormat.getNumberInstance(locale).apply { maximumFractionDigits = 2 }
    val whole = floor(this)
    val fraction = fractions[this - whole] ?: return formatter.format(this)
    return if (whole == 0.0) fraction else formatter.format(whole) + fraction
}
