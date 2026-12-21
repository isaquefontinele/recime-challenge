package io.github.isaquefontinele.recipes.testing

import io.github.isaquefontinele.recipes.domain.model.DietaryAttribute
import io.github.isaquefontinele.recipes.domain.model.Ingredient
import io.github.isaquefontinele.recipes.domain.model.Recipe

fun recipe(
    id: String = "id",
    title: String = "Recipe",
    description: String = "",
    servings: Int = 2,
    ingredients: List<String> = emptyList(),
    instructions: List<String> = emptyList(),
    dietaryAttributes: Set<DietaryAttribute> = emptySet(),
) = Recipe(
    id = id,
    title = title,
    description = description,
    servings = servings,
    ingredients = ingredients.map { Ingredient(name = it, quantity = null, unit = null) },
    instructions = instructions,
    dietaryAttributes = dietaryAttributes,
    totalTimeMinutes = null,
    imageUrl = null,
)
