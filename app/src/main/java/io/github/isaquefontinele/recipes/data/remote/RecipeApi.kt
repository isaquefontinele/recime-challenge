package io.github.isaquefontinele.recipes.data.remote

import io.github.isaquefontinele.recipes.data.remote.dto.RecipeDto
import io.github.isaquefontinele.recipes.data.remote.dto.RecipesResponseDto

interface RecipeApi {
    suspend fun getRecipes(): RecipesResponseDto

    suspend fun getRecipe(id: String): RecipeDto
}

class RecipeNotFoundException(val id: String) : RuntimeException("Recipe $id not found")
