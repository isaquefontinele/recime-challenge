package io.github.isaquefontinele.recipes.data.mapper

import io.github.isaquefontinele.recipes.domain.model.DietaryAttribute

internal val DietaryAttribute.apiName: String
    get() = when (this) {
        DietaryAttribute.VEGETARIAN -> "vegetarian"
        DietaryAttribute.VEGAN -> "vegan"
        DietaryAttribute.GLUTEN_FREE -> "gluten_free"
        DietaryAttribute.DAIRY_FREE -> "dairy_free"
    }

internal fun String.toDietaryAttribute(): DietaryAttribute? {
    val name = trim().lowercase()
    return DietaryAttribute.entries.find { it.apiName == name }
}
