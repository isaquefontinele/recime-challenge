package io.github.isaquefontinele.recipes.data.remote

import io.github.isaquefontinele.recipes.data.mapper.toDomain
import io.github.isaquefontinele.recipes.data.remote.dto.RecipesResponseDto
import io.github.isaquefontinele.recipes.data.remote.dto.SearchRecipesRequest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class RecipeSearchTest {

    private val response: RecipesResponseDto =
        json.decodeFromString(File("src/main/assets/recipes.json").readText())

    private fun search(request: SearchRecipesRequest) = response.search(request).recipes.map { it.id }

    @Test
    fun `bundled json parses into valid recipes`() {
        val recipes = response.recipes.map { it.toDomain() }
        assertEquals(20, recipes.size)
        assertEquals(recipes.size, recipes.map { it.id }.toSet().size)
        recipes.forEach {
            assertTrue(it.title.isNotBlank())
            assertTrue(it.servings > 0)
            assertTrue(it.ingredients.isNotEmpty())
            assertTrue(it.instructions.isNotEmpty())
        }
    }

    @Test
    fun `every photo in the json is bundled with the app`() {
        val photos = response.recipes.mapNotNull { it.imageUrl }
        assertEquals(18, photos.size)
        photos.forEach { url ->
            val path = url.removePrefix("file:///android_asset/")
            assertTrue(url, File("src/main/assets/$path").isFile)
        }
    }

    @Test
    fun `empty request returns every recipe`() {
        assertEquals(response.recipes.size, search(SearchRecipesRequest()).size)
    }

    @Test
    fun `vegetarian filter returns only vegetarian and vegan recipes`() {
        val ids = search(SearchRecipesRequest(dietaryAttributes = listOf("vegetarian")))
        assertEquals(14, ids.size)
        response.recipes.filter { it.id in ids }.forEach { assertTrue(it.toDomain().isVegetarian) }
    }

    @Test
    fun `vegan filter returns only vegan recipes`() {
        val ids = search(SearchRecipesRequest(dietaryAttributes = listOf("vegan")))
        assertEquals(6, ids.size)
        response.recipes.filter { it.id in ids }.forEach { assertTrue(it.toDomain().isVegan) }
    }

    @Test
    fun `gluten free and dairy free filters combine`() {
        assertEquals(9, search(SearchRecipesRequest(dietaryAttributes = listOf("gluten_free"))).size)
        assertEquals(11, search(SearchRecipesRequest(dietaryAttributes = listOf("dairy_free"))).size)

        val both = response.search(SearchRecipesRequest(dietaryAttributes = listOf("gluten_free", "dairy_free"))).recipes
        assertTrue(both.isNotEmpty())
        assertTrue(both.all { it.dietaryAttributes.containsAll(listOf("gluten_free", "dairy_free")) })
    }

    @Test
    fun `servings range is applied on both ends`() {
        val recipes = response.search(SearchRecipesRequest(minServings = 2, maxServings = 3)).recipes
        assertTrue(recipes.isNotEmpty())
        assertTrue(recipes.all { it.servings in 2..3 })
    }

    @Test
    fun `open ended servings range keeps larger recipes`() {
        assertEquals(listOf("r005", "r015"), search(SearchRecipesRequest(minServings = 6)))
    }

    @Test
    fun `include and exclude ingredients combine`() {
        val ids = search(
            SearchRecipesRequest(includeIngredients = listOf("garlic"), excludeIngredients = listOf("mushrooms")),
        )
        assertTrue(ids.isNotEmpty())
        assertTrue("r006" !in ids)
        assertTrue("r001" in ids)
    }

    @Test
    fun `instructions search finds recipes cooked in the oven`() {
        assertEquals(listOf("r001", "r003", "r005"), search(SearchRecipesRequest(instructions = "oven")))
    }

    private companion object {
        val json = Json { ignoreUnknownKeys = true }
    }
}
