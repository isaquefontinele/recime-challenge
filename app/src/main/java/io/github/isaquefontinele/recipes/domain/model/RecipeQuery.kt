package io.github.isaquefontinele.recipes.domain.model

data class RecipeQuery(
    val text: String = "",
    val vegetarianOnly: Boolean = false,
    val veganOnly: Boolean = false,
    val servings: IntRange? = null,
    val includedIngredients: Set<String> = emptySet(),
    val excludedIngredients: Set<String> = emptySet(),
    val instructionsText: String = "",
) {
    val activeFilterCount: Int
        get() = listOf(
            vegetarianOnly,
            veganOnly,
            servings != null,
            includedIngredients.isNotEmpty(),
            excludedIngredients.isNotEmpty(),
            instructionsText.isNotBlank(),
        ).count { it }

    val isEmpty: Boolean
        get() = text.isBlank() && activeFilterCount == 0

    fun withoutFilters(): RecipeQuery = RecipeQuery(text = text)

    fun including(ingredients: List<String>): RecipeQuery {
        val names = ingredients.toIngredientNames()
        return copy(
            includedIngredients = includedIngredients + names,
            excludedIngredients = excludedIngredients - names,
        )
    }

    fun excluding(ingredients: List<String>): RecipeQuery {
        val names = ingredients.toIngredientNames()
        return copy(
            includedIngredients = includedIngredients - names,
            excludedIngredients = excludedIngredients + names,
        )
    }

    private fun List<String>.toIngredientNames(): Set<String> =
        map { it.trim().lowercase() }.filter { it.isNotEmpty() }.toSet()
}
