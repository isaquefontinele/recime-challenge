package io.github.isaquefontinele.recipes.domain.repository

import io.github.isaquefontinele.recipes.domain.model.Recipe
import io.github.isaquefontinele.recipes.domain.model.RecipeQuery

interface RecipeRepository {
    suspend fun searchRecipes(query: RecipeQuery = RecipeQuery()): Result<List<Recipe>>

    suspend fun getRecipe(id: String): Result<Recipe>
}
