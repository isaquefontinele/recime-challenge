@file:OptIn(ExperimentalCoroutinesApi::class)

package io.github.isaquefontinele.recipes.ui.recipelist

import io.github.isaquefontinele.recipes.domain.model.DietaryAttribute
import io.github.isaquefontinele.recipes.domain.model.RecipeError
import io.github.isaquefontinele.recipes.domain.model.RecipeQuery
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

    @Test
    fun `starts loading and then shows every recipe`() = runTest {
        val viewModel = RecipeListViewModel(repository)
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
        val viewModel = RecipeListViewModel(repository)

        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isEmpty)
    }

    @Test
    fun `failure shows the error and retry recovers`() = runTest {
        repository.failure = RecipeError.Unavailable(IOException())
        val viewModel = RecipeListViewModel(repository)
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
        val viewModel = RecipeListViewModel(repository)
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
        val viewModel = RecipeListViewModel(repository)
        viewModel.onSearchTextChange("sushi")
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isEmpty)

        viewModel.onSearchTextChange("sou")

        assertFalse(viewModel.uiState.value.isEmpty)
        assertTrue(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `clearing the text restores every recipe without waiting`() = runTest {
        val viewModel = RecipeListViewModel(repository)
        viewModel.onSearchTextChange("soup")
        advanceUntilIdle()

        viewModel.onSearchTextChange("")
        runCurrent()

        assertEquals(listOf(soup, salad), viewModel.uiState.value.recipes)
    }

    @Test
    fun `surrounding spaces stay in the field but do not search again`() = runTest {
        val viewModel = RecipeListViewModel(repository)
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
        val viewModel = RecipeListViewModel(repository)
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
        val viewModel = RecipeListViewModel(repository)
        advanceUntilIdle()
        repository.queries.clear()

        viewModel.onSearchTextChange("soup")
        viewModel.onFiltersChange(viewModel.uiState.value.query.copy(servings = 1..2))
        runCurrent()

        assertEquals(listOf(RecipeQuery(text = "soup", servings = 1..2)), repository.queries)
    }

    @Test
    fun `result count is only known once the search finishes`() = runTest {
        val viewModel = RecipeListViewModel(repository)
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
        val viewModel = RecipeListViewModel(repository)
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
        val viewModel = RecipeListViewModel(repository)
        viewModel.onFiltersChange(RecipeQuery(dietaryAttributes = setOf(DietaryAttribute.VEGAN), instructionsText = "oven"))
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isEmpty)

        viewModel.onFiltersChange(viewModel.uiState.value.query.withoutFilters())
        runCurrent()

        assertEquals(listOf(soup, salad), viewModel.uiState.value.recipes)
    }
}
