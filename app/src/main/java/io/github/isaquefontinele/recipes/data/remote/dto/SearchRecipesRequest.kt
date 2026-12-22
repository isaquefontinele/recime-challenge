package io.github.isaquefontinele.recipes.data.remote.dto

data class SearchRecipesRequest(
    val query: String? = null,
    val dietaryAttributes: List<String> = emptyList(),
    val minServings: Int? = null,
    val maxServings: Int? = null,
    val includeIngredients: List<String> = emptyList(),
    val excludeIngredients: List<String> = emptyList(),
    val instructions: String? = null,
)
