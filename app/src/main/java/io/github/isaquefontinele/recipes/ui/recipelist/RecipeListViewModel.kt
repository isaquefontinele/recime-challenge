package io.github.isaquefontinele.recipes.ui.recipelist

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.isaquefontinele.recipes.domain.model.RecipeError
import io.github.isaquefontinele.recipes.domain.model.RecipeQuery
import io.github.isaquefontinele.recipes.domain.repository.FavoritesRepository
import io.github.isaquefontinele.recipes.domain.repository.RecipeRepository
import io.github.isaquefontinele.recipes.domain.search.QueryInterpreter
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecipeListViewModel @Inject constructor(
    private val repository: RecipeRepository,
    private val queryInterpreter: QueryInterpreter,
    private val favoritesRepository: FavoritesRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecipeListUiState())
    val uiState: StateFlow<RecipeListUiState> = _uiState.asStateFlow()

    // Compose state rather than part of uiState: a text field fed by a Flow can drop
    // characters or move the cursor, because the new value arrives a frame late.
    var searchText by mutableStateOf("")
        private set

    private var searchJob: Job? = null
    private var interpretJob: Job? = null

    init {
        search()
        viewModelScope.launch {
            favoritesRepository.favoriteIds.collect { ids -> _uiState.update { it.copy(favoriteIds = ids) } }
        }
    }

    fun onSearchTextChange(text: String) {
        searchText = text
        val trimmed = text.trim()
        if (trimmed == _uiState.value.query.text) return

        _uiState.update { it.copy(query = it.query.copy(text = trimmed)) }
        search(debounceMillis = if (trimmed.isEmpty()) 0 else SEARCH_DEBOUNCE_MILLIS)
    }

    fun onFiltersChange(query: RecipeQuery) {
        val previous = _uiState.value.query
        if (query == previous) return

        _uiState.update { it.copy(query = query) }
        val isTyping = query.instructionsText.isNotEmpty() &&
            query.instructionsText != previous.instructionsText
        search(debounceMillis = if (isTyping) SEARCH_DEBOUNCE_MILLIS else 0)
    }

    fun onRetry() = search()

    fun onFavoriteToggle(recipeId: String) {
        viewModelScope.launch { favoritesRepository.toggle(recipeId) }
    }

    fun onShowFavoritesOnlyChange(showFavoritesOnly: Boolean) {
        _uiState.update { it.copy(showFavoritesOnly = showFavoritesOnly) }
    }

    fun onSmartSearchOpen() {
        _uiState.update { it.copy(smartSearch = SmartSearchUiState()) }
    }

    fun onSmartSearchDismiss() {
        interpretJob?.cancel()
        _uiState.update { it.copy(smartSearch = null) }
    }

    fun onSmartSearchSubmit(sentence: String) {
        val trimmed = sentence.trim()
        if (trimmed.isEmpty()) return

        interpretJob?.cancel()
        _uiState.update { it.copy(smartSearch = SmartSearchUiState(isInterpreting = true)) }
        interpretJob = viewModelScope.launch {
            val query = queryInterpreter.interpret(trimmed)
            if (query.isEmpty) {
                _uiState.update { it.copy(smartSearch = SmartSearchUiState(notUnderstood = trimmed)) }
            } else {
                searchText = query.text
                _uiState.update { it.copy(query = query, smartSearch = null, showFavoritesOnly = false) }
                search()
            }
        }
    }

    private fun search(debounceMillis: Long = 0) {
        searchJob?.cancel()
        _uiState.update { it.copy(isLoading = true, error = null) }
        val query = _uiState.value.query
        searchJob = viewModelScope.launch {
            delay(debounceMillis)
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

    private companion object {
        const val SEARCH_DEBOUNCE_MILLIS = 300L
    }
}
