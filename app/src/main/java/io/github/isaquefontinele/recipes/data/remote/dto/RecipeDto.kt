package io.github.isaquefontinele.recipes.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RecipeDto(
    val id: String,
    val title: String,
    val description: String = "",
    val servings: Int,
    val ingredients: List<IngredientDto> = emptyList(),
    val instructions: List<String> = emptyList(),
    @SerialName("dietary_attributes")
    val dietaryAttributes: List<String> = emptyList(),
    @SerialName("total_time_minutes")
    val totalTimeMinutes: Int? = null,
    @SerialName("image_url")
    val imageUrl: String? = null,
)
