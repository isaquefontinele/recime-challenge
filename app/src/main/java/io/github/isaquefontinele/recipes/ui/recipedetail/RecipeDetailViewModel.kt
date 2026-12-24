package io.github.isaquefontinele.recipes.ui.recipedetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.isaquefontinele.recipes.domain.model.RecipeError
import io.github.isaquefontinele.recipes.domain.repository.FavoritesRepository
import io.github.isaquefontinele.recipes.domain.repository.RecipeRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = RecipeDetailViewModel.Factory::class)
class RecipeDetailViewModel @AssistedInject constructor(
    @Assisted private val recipeId: String,
    private val repository: RecipeRepository,
    private val favoritesRepository: FavoritesRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<RecipeDetailUiState>(RecipeDetailUiState.Loading)
    val uiState: StateFlow<RecipeDetailUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        load()
    }

    fun onRetry() = load()

    fun onFavoriteToggle() {
        viewModelScope.launch { favoritesRepository.toggle(recipeId) }
    }

    private fun load() {
        loadJob?.cancel()
        _uiState.value = RecipeDetailUiState.Loading
        loadJob = viewModelScope.launch {
            repository.getRecipe(recipeId)
                .onSuccess { recipe ->
                    // Doesn't wait for the favourites: the photo must be there when the screen opens.
                    _uiState.value = RecipeDetailUiState.Success(recipe, isFavorite = false)
                    favoritesRepository.favoriteIds.collect { ids ->
                        _uiState.value = RecipeDetailUiState.Success(recipe, isFavorite = recipeId in ids)
                    }
                }
                .onFailure { throwable ->
                    val error = throwable as? RecipeError ?: RecipeError.Unknown(throwable)
                    _uiState.value = RecipeDetailUiState.Error(error)
                }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(recipeId: String): RecipeDetailViewModel
    }
}
