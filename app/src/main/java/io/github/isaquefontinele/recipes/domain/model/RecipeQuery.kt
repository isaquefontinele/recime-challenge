package io.github.isaquefontinele.recipes.domain.model

data class RecipeQuery(
    val text: String = "",
    val dietaryAttributes: Set<DietaryAttribute> = emptySet(),
    val servings: IntRange? = null,
    val includedIngredients: Set<String> = emptySet(),
    val excludedIngredients: Set<String> = emptySet(),
    val instructionsText: String = "",
) {
    val activeFilterCount: Int
        get() = listOf(
            servings != null,
            instructionsText.isNotBlank(),
        ).count { it } + dietaryAttributes.size + includedIngredients.size + excludedIngredients.size

    val isEmpty: Boolean
        get() = text.isBlank() && activeFilterCount == 0

    fun withoutFilters(): RecipeQuery = RecipeQuery(text = text)

    fun toggling(attribute: DietaryAttribute): RecipeQuery = copy(
        dietaryAttributes = if (attribute in dietaryAttributes) {
            dietaryAttributes - attribute
        } else {
            dietaryAttributes + attribute
        },
    )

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
