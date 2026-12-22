package io.github.isaquefontinele.recipes.data.ai

import io.github.isaquefontinele.recipes.data.mapper.toDietaryAttribute
import io.github.isaquefontinele.recipes.domain.model.RecipeQuery
import io.github.isaquefontinele.recipes.domain.model.ServingsRange
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class InterpretedQueryDto(
    @SerialName("search_text") val searchText: String? = null,
    @SerialName("dietary_attributes") val dietaryAttributes: List<String> = emptyList(),
    @SerialName("min_servings") val minServings: Int? = null,
    @SerialName("max_servings") val maxServings: Int? = null,
    @SerialName("include_ingredients") val includeIngredients: List<String> = emptyList(),
    @SerialName("exclude_ingredients") val excludeIngredients: List<String> = emptyList(),
    @SerialName("instructions_text") val instructionsText: String? = null,
)

fun InterpretedQueryDto.toQuery(): RecipeQuery = RecipeQuery(
    text = searchText.orEmpty().trim(),
    dietaryAttributes = dietaryAttributes.mapNotNullTo(mutableSetOf()) { it.toDietaryAttribute() },
    servings = servingsRange(),
    instructionsText = instructionsText.orEmpty().trim(),
).including(includeIngredients).excluding(excludeIngredients)

private fun InterpretedQueryDto.servingsRange(): IntRange? {
    val min = minServings?.takeIf { it > 0 }
    val max = maxServings?.takeIf { it > 0 }
    return when {
        min == null && max == null -> null
        min == max -> ServingsRange.containing(checkNotNull(min))
        else -> ((min ?: 1)..(max ?: Int.MAX_VALUE)).takeUnless { it.isEmpty() }
    }
}
