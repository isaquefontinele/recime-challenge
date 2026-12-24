package io.github.isaquefontinele.recipes.data.repository

import io.github.isaquefontinele.recipes.data.mapper.toDomain
import io.github.isaquefontinele.recipes.data.mapper.toRequest
import io.github.isaquefontinele.recipes.data.remote.RecipeApi
import io.github.isaquefontinele.recipes.data.remote.RecipeNotFoundException
import io.github.isaquefontinele.recipes.domain.model.Recipe
import io.github.isaquefontinele.recipes.domain.model.RecipeError
import io.github.isaquefontinele.recipes.domain.model.RecipeQuery
import io.github.isaquefontinele.recipes.domain.repository.RecipeRepository
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import java.io.IOException
import javax.inject.Inject

class DefaultRecipeRepository @Inject constructor(
    private val api: RecipeApi,
) : RecipeRepository {

    /** The search returns complete recipes, so the details can open without another request. */
    @Volatile
    private var lastResults: List<Recipe> = emptyList()

    override suspend fun searchRecipes(query: RecipeQuery): Result<List<Recipe>> = request {
        api.searchRecipes(query.toRequest()).recipes.map { it.toDomain() }.also { lastResults = it }
    }

    override suspend fun getRecipe(id: String): Result<Recipe> = request {
        lastResults.find { it.id == id } ?: api.getRecipe(id).toDomain()
    }

    private suspend fun <T> request(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e.toRecipeError())
        }

    private fun Exception.toRecipeError(): RecipeError = when (this) {
        is RecipeError -> this
        is RecipeNotFoundException -> RecipeError.NotFound(id)
        is IOException -> RecipeError.Unavailable(this)
        is SerializationException -> RecipeError.InvalidData(this)
        else -> RecipeError.Unknown(this)
    }
}
