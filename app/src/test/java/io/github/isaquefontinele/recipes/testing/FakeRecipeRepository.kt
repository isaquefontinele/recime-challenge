package io.github.isaquefontinele.recipes.testing

import io.github.isaquefontinele.recipes.domain.model.Recipe
import io.github.isaquefontinele.recipes.domain.model.RecipeError
import io.github.isaquefontinele.recipes.domain.model.RecipeQuery
import io.github.isaquefontinele.recipes.domain.repository.RecipeRepository
import io.github.isaquefontinele.recipes.domain.search.filterBy
import kotlinx.coroutines.delay

class FakeRecipeRepository(
    var recipes: List<Recipe> = emptyList(),
    var failure: RecipeError? = null,
    var latencyMillis: Long = 0,
) : RecipeRepository {

    val queries = mutableListOf<RecipeQuery>()

    override suspend fun searchRecipes(query: RecipeQuery): Result<List<Recipe>> {
        queries += query
        delay(latencyMillis)
        return failure?.let { Result.failure(it) } ?: Result.success(recipes.filterBy(query))
    }

    override suspend fun getRecipe(id: String): Result<Recipe> {
        failure?.let { return Result.failure(it) }
        return recipes.firstOrNull { it.id == id }
            ?.let { Result.success(it) }
            ?: Result.failure(RecipeError.NotFound(id))
    }
}
