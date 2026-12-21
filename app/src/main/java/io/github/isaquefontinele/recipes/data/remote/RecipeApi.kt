package io.github.isaquefontinele.recipes.data.remote

import io.github.isaquefontinele.recipes.data.remote.dto.RecipeDto
import io.github.isaquefontinele.recipes.data.remote.dto.RecipesResponseDto
import io.github.isaquefontinele.recipes.data.remote.dto.SearchRecipesRequest

interface RecipeApi {
    suspend fun searchRecipes(request: SearchRecipesRequest = SearchRecipesRequest()): RecipesResponseDto

    suspend fun getRecipe(id: String): RecipeDto
}

class RecipeNotFoundException(val id: String) : RuntimeException("Recipe $id not found")
