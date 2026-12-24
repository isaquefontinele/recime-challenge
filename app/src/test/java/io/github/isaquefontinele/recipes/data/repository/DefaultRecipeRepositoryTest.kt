package io.github.isaquefontinele.recipes.data.repository

import io.github.isaquefontinele.recipes.data.remote.RecipeApi
import io.github.isaquefontinele.recipes.data.remote.RecipeNotFoundException
import io.github.isaquefontinele.recipes.data.remote.dto.IngredientDto
import io.github.isaquefontinele.recipes.data.remote.dto.RecipeDto
import io.github.isaquefontinele.recipes.data.remote.dto.RecipesResponseDto
import io.github.isaquefontinele.recipes.data.remote.dto.SearchRecipesRequest
import io.github.isaquefontinele.recipes.domain.model.DietaryAttribute
import io.github.isaquefontinele.recipes.domain.model.RecipeError
import io.github.isaquefontinele.recipes.domain.model.RecipeQuery
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class DefaultRecipeRepositoryTest {

    private class FakeRecipeApi(var failure: Exception? = null) : RecipeApi {
        var lastRequest: SearchRecipesRequest? = null
        val recipe = RecipeDto(
            id = "r1",
            title = " Soup ",
            servings = 2,
            dietaryAttributes = listOf("vegan", "keto"),
            ingredients = listOf(IngredientDto("carrot", 2.0), IngredientDto("pepper", 0.0), IngredientDto("salt")),
        )

        override suspend fun searchRecipes(request: SearchRecipesRequest): RecipesResponseDto {
            lastRequest = request
            failure?.let { throw it }
            return RecipesResponseDto(listOf(recipe))
        }

        override suspend fun getRecipe(id: String): RecipeDto {
            failure?.let { throw it }
            return if (id == recipe.id) recipe else throw RecipeNotFoundException(id)
        }
    }

    private val api = FakeRecipeApi()
    private val repository = DefaultRecipeRepository(api)

    @Test
    fun `search maps the query to a request and the response to domain models`() = runTest {
        val query = RecipeQuery(
            text = " soup ",
            dietaryAttributes = setOf(DietaryAttribute.VEGETARIAN, DietaryAttribute.GLUTEN_FREE),
            servings = 2..4,
        )
        val result = repository.searchRecipes(query)

        assertEquals(
            SearchRecipesRequest(
                query = "soup",
                dietaryAttributes = listOf("vegetarian", "gluten_free"),
                minServings = 2,
                maxServings = 4,
            ),
            api.lastRequest,
        )
        val recipe = result.getOrThrow().single()
        assertEquals("Soup", recipe.title)
        assertTrue(recipe.isVegetarian)
        assertEquals(1, recipe.dietaryAttributes.size)
    }

    @Test
    fun `ingredients without a valid quantity have none`() = runTest {
        val ingredients = repository.getRecipe("r1").getOrThrow().ingredients

        assertEquals(listOf(2.0, null, null), ingredients.map { it.quantity })
    }

    @Test
    fun `a recipe from the last search opens without another request`() = runTest {
        val found = repository.searchRecipes().getOrThrow().single()
        api.failure = IOException("offline")

        assertEquals(found, repository.getRecipe("r1").getOrThrow())
    }

    @Test
    fun `unknown recipe id becomes NotFound`() = runTest {
        val error = repository.getRecipe("missing").exceptionOrNull()
        assertTrue(error is RecipeError.NotFound)
    }

    @Test
    fun `io failure becomes Unavailable`() = runTest {
        api.failure = IOException("offline")
        assertTrue(repository.searchRecipes().exceptionOrNull() is RecipeError.Unavailable)
    }

    @Test
    fun `malformed payload becomes InvalidData`() = runTest {
        api.failure = SerializationException("bad json")
        assertTrue(repository.searchRecipes().exceptionOrNull() is RecipeError.InvalidData)
    }

    @Test
    fun `unexpected failure becomes Unknown`() = runTest {
        api.failure = IllegalStateException("boom")
        assertTrue(repository.getRecipe("r1").exceptionOrNull() is RecipeError.Unknown)
    }

    @Test(expected = CancellationException::class)
    fun `cancellation is rethrown instead of wrapped`() = runTest {
        api.failure = CancellationException("cancelled")
        repository.searchRecipes()
    }
}
