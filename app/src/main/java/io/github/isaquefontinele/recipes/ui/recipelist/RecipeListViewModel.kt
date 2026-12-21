package io.github.isaquefontinele.recipes.ui.recipelist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.isaquefontinele.recipes.domain.model.RecipeError
import io.github.isaquefontinele.recipes.domain.repository.RecipeRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecipeListViewModel @Inject constructor(
    private val repository: RecipeRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecipeListUiState())
    val uiState: StateFlow<RecipeListUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        search()
    }

    fun onRetry() = search()

    private fun search() {
        searchJob?.cancel()
        val query = _uiState.value.query
        searchJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.searchRecipes(query)
                .onSuccess { recipes ->
                    _uiState.update { it.copy(recipes = recipes, isLoading = false) }
                }
                .onFailure { throwable ->
                    val error = throwable as? RecipeError ?: RecipeError.Unknown(throwable)
                    _uiState.update { it.copy(recipes = emptyList(), isLoading = false, error = error) }
                }
        }
    }
}
