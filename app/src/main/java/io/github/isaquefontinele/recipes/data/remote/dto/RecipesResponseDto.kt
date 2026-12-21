package io.github.isaquefontinele.recipes.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class RecipesResponseDto(
    val recipes: List<RecipeDto>,
)
