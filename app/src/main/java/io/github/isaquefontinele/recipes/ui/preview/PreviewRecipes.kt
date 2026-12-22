package io.github.isaquefontinele.recipes.ui.preview

import io.github.isaquefontinele.recipes.domain.model.DietaryAttribute
import io.github.isaquefontinele.recipes.domain.model.Ingredient
import io.github.isaquefontinele.recipes.domain.model.Recipe

internal val previewRecipes = listOf(
    previewRecipe("r001", "Creamy Pumpkin Risotto", 4, 40, DietaryAttribute.VEGETARIAN),
    previewRecipe("r004", "Red Lentil Soup", 4, 35, DietaryAttribute.VEGAN),
    previewRecipe("r005", "Lemon Herb Roast Chicken", 6, 95),
    previewRecipe("r016", "Caprese Toast", 1, 10, DietaryAttribute.VEGETARIAN),
)

private fun previewRecipe(
    id: String,
    title: String,
    servings: Int,
    totalTimeMinutes: Int,
    vararg dietaryAttributes: DietaryAttribute,
) = Recipe(
    id = id,
    title = title,
    description = "A simple recipe for any night of the week.",
    servings = servings,
    ingredients = listOf(
        Ingredient(name = "olive oil", quantity = 2.0, unit = "tbsp"),
        Ingredient(name = "salt and black pepper", quantity = null, unit = null),
    ),
    instructions = listOf("Prepare the ingredients.", "Cook and serve."),
    dietaryAttributes = dietaryAttributes.toSet(),
    totalTimeMinutes = totalTimeMinutes,
    imageUrl = null,
)
