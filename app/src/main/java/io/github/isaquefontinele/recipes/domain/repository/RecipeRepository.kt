package io.github.isaquefontinele.recipes.domain.repository

import io.github.isaquefontinele.recipes.domain.model.Recipe

interface RecipeRepository {
    suspend fun getRecipes(): Result<List<Recipe>>

    suspend fun getRecipe(id: String): Result<Recipe>
}
