package io.github.isaquefontinele.recipes.ui.recipelist

import io.github.isaquefontinele.recipes.domain.model.Recipe
import io.github.isaquefontinele.recipes.domain.model.RecipeError
import io.github.isaquefontinele.recipes.domain.model.RecipeQuery

data class RecipeListUiState(
    val query: RecipeQuery = RecipeQuery(),
    val recipes: List<Recipe> = emptyList(),
    val isLoading: Boolean = true,
    val error: RecipeError? = null,
    val smartSearch: SmartSearchUiState? = null,
    val favoriteIds: Set<String> = emptySet(),
) {
    val isInitialLoading: Boolean
        get() = isLoading && recipes.isEmpty() && error == null

    val isRefreshing: Boolean
        get() = isLoading && recipes.isNotEmpty()

    val isEmpty: Boolean
        get() = !isLoading && error == null && recipes.isEmpty()

    val resultCount: Int?
        get() = recipes.size.takeUnless { isLoading || error != null }
}
