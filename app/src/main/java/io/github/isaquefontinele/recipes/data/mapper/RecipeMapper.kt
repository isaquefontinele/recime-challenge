package io.github.isaquefontinele.recipes.data.mapper

import io.github.isaquefontinele.recipes.data.remote.dto.IngredientDto
import io.github.isaquefontinele.recipes.data.remote.dto.RecipeDto
import io.github.isaquefontinele.recipes.domain.model.Ingredient
import io.github.isaquefontinele.recipes.domain.model.Recipe

fun RecipeDto.toDomain(): Recipe = Recipe(
    id = id,
    title = title.trim(),
    description = description.trim(),
    servings = servings,
    ingredients = ingredients.map { it.toDomain() },
    instructions = instructions.map { it.trim() }.filter { it.isNotEmpty() },
    dietaryAttributes = dietaryAttributes.mapNotNullTo(mutableSetOf()) { it.toDietaryAttribute() },
    totalTimeMinutes = totalTimeMinutes,
    imageUrl = imageUrl?.takeIf { it.isNotBlank() },
)

fun IngredientDto.toDomain(): Ingredient = Ingredient(
    name = name.trim(),
    quantity = quantity?.takeIf { it > 0 },
    unit = unit?.trim()?.takeIf { it.isNotEmpty() },
)
