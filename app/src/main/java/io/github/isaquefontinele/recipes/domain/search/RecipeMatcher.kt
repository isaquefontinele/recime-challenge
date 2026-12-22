package io.github.isaquefontinele.recipes.domain.search

import io.github.isaquefontinele.recipes.domain.model.Recipe
import io.github.isaquefontinele.recipes.domain.model.RecipeQuery
import java.text.Normalizer

fun List<Recipe>.filterBy(query: RecipeQuery): List<Recipe> =
    if (query.isEmpty) this else filter { it.matches(query) }

fun Recipe.matches(query: RecipeQuery): Boolean =
    matchesText(query.text) &&
        (!query.vegetarianOnly || isVegetarian) &&
        (!query.veganOnly || isVegan) &&
        (query.servings == null || servings in query.servings) &&
        query.includedIngredients.all { hasIngredient(it) } &&
        query.excludedIngredients.none { hasIngredient(it) } &&
        matchesInstructions(query.instructionsText)

private fun Recipe.matchesText(text: String): Boolean {
    val terms = text.searchTerms()
    if (terms.isEmpty()) return true
    val haystack = buildString {
        append(title.normalized()).append(' ')
        append(description.normalized()).append(' ')
        ingredients.joinTo(this, " ") { it.name.normalized() }
    }
    return terms.all { it in haystack }
}

private fun Recipe.hasIngredient(term: String): Boolean {
    val needle = term.normalized().singular()
    return needle.isNotEmpty() && ingredients.any { needle in it.name.normalized() }
}

private fun Recipe.matchesInstructions(text: String): Boolean {
    val terms = text.searchTerms()
    if (terms.isEmpty()) return true
    val steps = instructions.joinToString(" ") { it.normalized() }
    return terms.all { it in steps }
}

private fun String.searchTerms(): List<String> =
    normalized().split(' ').filter { it.isNotEmpty() }.map { it.singular() }

private val diacritics = Regex("\\p{Mn}+")
private val nonAlphanumeric = Regex("[^a-z0-9]+")

internal fun String.normalized(): String =
    Normalizer.normalize(lowercase(), Normalizer.Form.NFD)
        .replace(diacritics, "")
        .replace(nonAlphanumeric, " ")
        .trim()

internal fun String.singular(): String {
    val stem = when {
        endsWith("ies") -> dropLast(3)
        endsWith("es") -> dropLast(2)
        endsWith("s") && !endsWith("ss") -> dropLast(1)
        else -> this
    }
    return if (stem.length >= MIN_STEM_LENGTH) stem else this
}

private const val MIN_STEM_LENGTH = 3
