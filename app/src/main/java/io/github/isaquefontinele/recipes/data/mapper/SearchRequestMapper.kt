package io.github.isaquefontinele.recipes.data.mapper

import io.github.isaquefontinele.recipes.data.remote.dto.SearchRecipesRequest
import io.github.isaquefontinele.recipes.domain.model.RecipeQuery

fun RecipeQuery.toRequest(): SearchRecipesRequest = SearchRecipesRequest(
    query = text.trim().ifEmpty { null },
    vegetarian = if (vegetarianOnly) true else null,
    vegan = if (veganOnly) true else null,
    minServings = servings?.first,
    maxServings = servings?.last,
    includeIngredients = includedIngredients.toList(),
    excludeIngredients = excludedIngredients.toList(),
    instructions = instructionsText.trim().ifEmpty { null },
)

fun SearchRecipesRequest.toQuery(): RecipeQuery = RecipeQuery(
    text = query.orEmpty(),
    vegetarianOnly = vegetarian == true,
    veganOnly = vegan == true,
    servings = if (minServings == null && maxServings == null) {
        null
    } else {
        (minServings ?: 1)..(maxServings ?: Int.MAX_VALUE)
    },
    includedIngredients = includeIngredients.toSet(),
    excludedIngredients = excludeIngredients.toSet(),
    instructionsText = instructions.orEmpty(),
)
