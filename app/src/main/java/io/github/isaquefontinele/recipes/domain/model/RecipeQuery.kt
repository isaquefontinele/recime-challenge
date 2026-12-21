package io.github.isaquefontinele.recipes.domain.model

data class RecipeQuery(
    val text: String = "",
    val vegetarianOnly: Boolean = false,
    val servings: IntRange? = null,
    val includedIngredients: Set<String> = emptySet(),
    val excludedIngredients: Set<String> = emptySet(),
    val instructionsText: String = "",
) {
    val activeFilterCount: Int
        get() = listOf(
            vegetarianOnly,
            servings != null,
            includedIngredients.isNotEmpty(),
            excludedIngredients.isNotEmpty(),
            instructionsText.isNotBlank(),
        ).count { it }

    val isEmpty: Boolean
        get() = text.isBlank() && activeFilterCount == 0
}
