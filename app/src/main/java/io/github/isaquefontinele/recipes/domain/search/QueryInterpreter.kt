package io.github.isaquefontinele.recipes.domain.search

import io.github.isaquefontinele.recipes.domain.model.RecipeQuery

interface QueryInterpreter {
    suspend fun interpret(sentence: String): RecipeQuery
}
