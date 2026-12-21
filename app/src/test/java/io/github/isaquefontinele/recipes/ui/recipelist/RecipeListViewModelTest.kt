@file:OptIn(ExperimentalCoroutinesApi::class)

package io.github.isaquefontinele.recipes.ui.recipelist

import io.github.isaquefontinele.recipes.domain.model.RecipeError
import io.github.isaquefontinele.recipes.testing.FakeRecipeRepository
import io.github.isaquefontinele.recipes.testing.MainDispatcherRule
import io.github.isaquefontinele.recipes.testing.recipe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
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
}
