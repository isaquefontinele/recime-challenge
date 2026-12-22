@file:OptIn(ExperimentalCoroutinesApi::class)

package io.github.isaquefontinele.recipes.ui.recipelist

import io.github.isaquefontinele.recipes.domain.model.DietaryAttribute
import io.github.isaquefontinele.recipes.domain.model.RecipeError
import io.github.isaquefontinele.recipes.domain.model.RecipeQuery
import io.github.isaquefontinele.recipes.testing.FakeFavoritesRepository
import io.github.isaquefontinele.recipes.testing.FakeQueryInterpreter
import io.github.isaquefontinele.recipes.testing.FakeRecipeRepository
import io.github.isaquefontinele.recipes.testing.MainDispatcherRule
import io.github.isaquefontinele.recipes.testing.recipe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class RecipeListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val soup = recipe(id = "soup", title = "Soup")
    private val salad = recipe(id = "salad", title = "Salad")
    private val repository = FakeRecipeRepository(recipes = listOf(soup, salad))
    private val interpreter = FakeQueryInterpreter()
    private val favorites = FakeFavoritesRepository()

    private fun createViewModel() = RecipeListViewModel(repository, interpreter, favorites)

    @Test
    fun `starts loading and then shows every recipe`() = runTest {
        val viewModel = createViewModel()
        assertTrue(viewModel.uiState.value.isInitialLoading)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(listOf(soup, salad), state.recipes)
        assertNull(state.error)
    }

    @Test
    fun `no recipes results in the empty state`() = runTest {
        repository.recipes = emptyList()
        val viewModel = createViewModel()

        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isEmpty)
    }

    @Test
    fun `failure shows the error and retry recovers`() = runTest {
        repository.failure = RecipeError.Unavailable(IOException())
        val viewModel = createViewModel()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.error is RecipeError.Unavailable)
        assertFalse(viewModel.uiState.value.isEmpty)

        repository.failure = null
        viewModel.onRetry()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNull(state.error)
        assertEquals(listOf(soup, salad), state.recipes)
    }

    @Test
    fun `typing quickly searches once with the final text`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()
        repository.queries.clear()

        listOf("s", "so", "sou", "soup").forEach { text ->
            viewModel.onSearchTextChange(text)
            advanceTimeBy(100)
        }
        assertEquals("soup", viewModel.searchText)
        assertTrue(repository.queries.isEmpty())

        advanceUntilIdle()

        assertEquals(listOf(RecipeQuery(text = "soup")), repository.queries)
        assertEquals(listOf(soup), viewModel.uiState.value.recipes)
    }

    @Test
    fun `changing a search without matches leaves the empty state at once`() = runTest {
        val viewModel = createViewModel()
        viewModel.onSearchTextChange("sushi")
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isEmpty)

        viewModel.onSearchTextChange("sou")

        assertFalse(viewModel.uiState.value.isEmpty)
        assertTrue(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `clearing the text restores every recipe without waiting`() = runTest {
        val viewModel = createViewModel()
        viewModel.onSearchTextChange("soup")
        advanceUntilIdle()

        viewModel.onSearchTextChange("")
        runCurrent()

        assertEquals(listOf(soup, salad), viewModel.uiState.value.recipes)
    }

    @Test
    fun `surrounding spaces stay in the field but do not search again`() = runTest {
        val viewModel = createViewModel()
        viewModel.onSearchTextChange("soup")
        advanceUntilIdle()
        repository.queries.clear()

        viewModel.onSearchTextChange("soup ")
        advanceUntilIdle()

        assertEquals("soup ", viewModel.searchText)
        assertTrue(repository.queries.isEmpty())
    }

    @Test
    fun `a new search replaces the one still in flight`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()
        repository.latencyMillis = 1_000

        viewModel.onSearchTextChange("soup")
        advanceTimeBy(500)
        assertTrue(viewModel.uiState.value.isRefreshing)

        viewModel.onSearchTextChange("salad")
        advanceTimeBy(900)
        assertEquals(listOf(soup, salad), viewModel.uiState.value.recipes)

        advanceUntilIdle()
        assertEquals(listOf(salad), viewModel.uiState.value.recipes)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `filters apply without waiting and keep the search text`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()
        repository.queries.clear()

        viewModel.onSearchTextChange("soup")
        viewModel.onFiltersChange(viewModel.uiState.value.query.copy(servings = 1..2))
        runCurrent()

        assertEquals(listOf(RecipeQuery(text = "soup", servings = 1..2)), repository.queries)
    }

    @Test
    fun `result count is only known once the search finishes`() = runTest {
        val viewModel = createViewModel()
        assertNull(viewModel.uiState.value.resultCount)

        advanceUntilIdle()
        assertEquals(2, viewModel.uiState.value.resultCount)

        repository.failure = RecipeError.Unavailable(IOException())
        viewModel.onRetry()
        advanceUntilIdle()
        assertNull(viewModel.uiState.value.resultCount)
    }

    @Test
    fun `typing in the instructions filter waits before searching`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()
        repository.queries.clear()

        listOf("o", "ov", "oven").forEach { text ->
            viewModel.onFiltersChange(viewModel.uiState.value.query.copy(instructionsText = text))
            runCurrent()
        }
        assertTrue(repository.queries.isEmpty())

        advanceUntilIdle()
        assertEquals(listOf(RecipeQuery(instructionsText = "oven")), repository.queries)
    }

    @Test
    fun `resetting the filters restores the results without waiting`() = runTest {
        val viewModel = createViewModel()
        viewModel.onFiltersChange(RecipeQuery(dietaryAttributes = setOf(DietaryAttribute.VEGAN), instructionsText = "oven"))
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isEmpty)

        viewModel.onFiltersChange(viewModel.uiState.value.query.withoutFilters())
        runCurrent()

        assertEquals(listOf(soup, salad), viewModel.uiState.value.recipes)
    }

    @Test
    fun `smart search replaces the text and the filters`() = runTest {
        val viewModel = createViewModel()
        viewModel.onSearchTextChange("salad")
        advanceUntilIdle()
        interpreter.answer = RecipeQuery(text = "soup", excludedIngredients = setOf("mushroom"))
        interpreter.latencyMillis = 1_000

        viewModel.onSmartSearchOpen()
        viewModel.onSmartSearchSubmit(" a soup without mushrooms ")
        assertEquals(SmartSearchUiState(isInterpreting = true), viewModel.uiState.value.smartSearch)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(listOf("a soup without mushrooms"), interpreter.sentences)
        assertNull(state.smartSearch)
        assertEquals("soup", viewModel.searchText)
        assertEquals(interpreter.answer, state.query)
        assertEquals(listOf(soup), state.recipes)
    }

    @Test
    fun `a sentence without filters keeps the dialog open and the search as it was`() = runTest {
        val viewModel = createViewModel()
        viewModel.onSearchTextChange("soup")
        advanceUntilIdle()

        viewModel.onSmartSearchOpen()
        viewModel.onSmartSearchSubmit("something nice")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(SmartSearchUiState(notUnderstood = "something nice"), state.smartSearch)
        assertEquals(RecipeQuery(text = "soup"), state.query)
    }

    @Test
    fun `closing the smart search discards the answer`() = runTest {
        val viewModel = createViewModel()
        advanceUntilIdle()
        interpreter.answer = RecipeQuery(text = "soup")
        interpreter.latencyMillis = 1_000

        viewModel.onSmartSearchOpen()
        viewModel.onSmartSearchSubmit("soup")
        advanceTimeBy(500)
        viewModel.onSmartSearchDismiss()
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.smartSearch)
        assertEquals(RecipeQuery(), viewModel.uiState.value.query)
    }

    @Test
    fun `favourites can be toggled and do not search again`() = runTest {
        favorites.toggle("salad")
        val viewModel = createViewModel()
        advanceUntilIdle()
        assertEquals(setOf("salad"), viewModel.uiState.value.favoriteIds)
        repository.queries.clear()

        viewModel.onFavoriteToggle("soup")
        viewModel.onFavoriteToggle("salad")
        advanceUntilIdle()

        assertEquals(setOf("soup"), viewModel.uiState.value.favoriteIds)
        assertTrue(repository.queries.isEmpty())
    }

    @Test
    fun `showing favourites only works together with the search`() = runTest {
        favorites.toggle("salad")
        val viewModel = createViewModel()
        viewModel.onShowFavoritesOnlyChange(true)
        advanceUntilIdle()
        assertEquals(listOf(salad), viewModel.uiState.value.visibleRecipes)
        assertEquals(1, viewModel.uiState.value.resultCount)

        viewModel.onSearchTextChange("soup")
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isEmpty)

        viewModel.onShowFavoritesOnlyChange(false)
        assertEquals(listOf(soup), viewModel.uiState.value.visibleRecipes)
    }

    @Test
    fun `removing the last favourite leaves the favourites empty`() = runTest {
        favorites.toggle("salad")
        val viewModel = createViewModel()
        viewModel.onShowFavoritesOnlyChange(true)
        advanceUntilIdle()

        viewModel.onFavoriteToggle("salad")
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isEmpty)
    }

    @Test
    fun `smart search looks at every recipe again`() = runTest {
        interpreter.answer = RecipeQuery(text = "soup")
        val viewModel = createViewModel()
        viewModel.onShowFavoritesOnlyChange(true)

        viewModel.onSmartSearchSubmit("a warm soup")
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.showFavoritesOnly)
        assertEquals(listOf(soup), viewModel.uiState.value.visibleRecipes)
    }
}
