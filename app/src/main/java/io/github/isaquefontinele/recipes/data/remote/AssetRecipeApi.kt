package io.github.isaquefontinele.recipes.data.remote

import android.content.res.AssetManager
import io.github.isaquefontinele.recipes.data.remote.dto.RecipeDto
import io.github.isaquefontinele.recipes.data.remote.dto.RecipesResponseDto
import io.github.isaquefontinele.recipes.data.remote.dto.SearchRecipesRequest
import io.github.isaquefontinele.recipes.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import javax.inject.Inject
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

class AssetRecipeApi(
    private val assets: AssetManager,
    private val json: Json,
    private val ioDispatcher: CoroutineDispatcher,
    private val latency: Duration = DEFAULT_LATENCY,
) : RecipeApi {

    @Inject
    constructor(
        assets: AssetManager,
        json: Json,
        @IoDispatcher ioDispatcher: CoroutineDispatcher,
    ) : this(assets, json, ioDispatcher, DEFAULT_LATENCY)

    override suspend fun searchRecipes(request: SearchRecipesRequest): RecipesResponseDto =
        loadRecipes().search(request)

    override suspend fun getRecipe(id: String): RecipeDto =
        loadRecipes().recipes.firstOrNull { it.id == id } ?: throw RecipeNotFoundException(id)

    private suspend fun loadRecipes(): RecipesResponseDto = withContext(ioDispatcher) {
        delay(latency)
        val body = assets.open(RECIPES_FILE).bufferedReader().use { it.readText() }
        json.decodeFromString<RecipesResponseDto>(body)
    }

    private companion object {
        const val RECIPES_FILE = "recipes.json"
        val DEFAULT_LATENCY = 600.milliseconds
    }
}
