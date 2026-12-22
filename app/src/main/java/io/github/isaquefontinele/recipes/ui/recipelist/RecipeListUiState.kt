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
    val showFavoritesOnly: Boolean = false,
) {
    val visibleRecipes: List<Recipe> =
        if (showFavoritesOnly) recipes.filter { it.id in favoriteIds } else recipes

    val isInitialLoading: Boolean
        get() = isLoading && visibleRecipes.isEmpty() && error == null

    val isRefreshing: Boolean
        get() = isLoading && visibleRecipes.isNotEmpty()

    val isEmpty: Boolean
        get() = !isLoading && error == null && visibleRecipes.isEmpty()

    val resultCount: Int?
        get() = visibleRecipes.size.takeUnless { isLoading || error != null }
}
