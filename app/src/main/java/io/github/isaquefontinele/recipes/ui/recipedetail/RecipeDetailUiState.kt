package io.github.isaquefontinele.recipes.ui.recipedetail

import io.github.isaquefontinele.recipes.domain.model.Recipe
import io.github.isaquefontinele.recipes.domain.model.RecipeError

sealed interface RecipeDetailUiState {
    data object Loading : RecipeDetailUiState
    data class Success(val recipe: Recipe, val isFavorite: Boolean) : RecipeDetailUiState
    data class Error(val error: RecipeError) : RecipeDetailUiState
}
