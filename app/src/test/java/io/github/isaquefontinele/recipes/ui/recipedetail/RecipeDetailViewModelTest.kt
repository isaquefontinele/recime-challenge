@file:OptIn(ExperimentalCoroutinesApi::class)

package io.github.isaquefontinele.recipes.ui.recipedetail

import io.github.isaquefontinele.recipes.domain.model.RecipeError
import io.github.isaquefontinele.recipes.testing.FakeRecipeRepository
import io.github.isaquefontinele.recipes.testing.MainDispatcherRule
import io.github.isaquefontinele.recipes.testing.recipe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class RecipeDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val soup = recipe(id = "soup", title = "Soup")
    private val repository = FakeRecipeRepository(recipes = listOf(soup))

    @Test
    fun `starts loading and then shows the recipe`() = runTest {
        val viewModel = RecipeDetailViewModel("soup", repository)
        assertEquals(RecipeDetailUiState.Loading, viewModel.uiState.value)

        advanceUntilIdle()

        assertEquals(RecipeDetailUiState.Success(soup), viewModel.uiState.value)
    }

    @Test
    fun `unknown id shows the not found error`() = runTest {
        val viewModel = RecipeDetailViewModel("missing", repository)
        advanceUntilIdle()

        val state = viewModel.uiState.value as RecipeDetailUiState.Error
        assertTrue(state.error is RecipeError.NotFound)
    }

    @Test
    fun `retry recovers from a failure`() = runTest {
        repository.failure = RecipeError.Unavailable(IOException())
        val viewModel = RecipeDetailViewModel("soup", repository)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is RecipeDetailUiState.Error)

        repository.failure = null
        viewModel.onRetry()
        assertEquals(RecipeDetailUiState.Loading, viewModel.uiState.value)
        advanceUntilIdle()

        assertEquals(RecipeDetailUiState.Success(soup), viewModel.uiState.value)
    }
}
