package io.github.isaquefontinele.recipes.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class IngredientDto(
    val name: String,
    val quantity: Double? = null,
    val unit: String? = null,
)
