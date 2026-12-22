package io.github.isaquefontinele.recipes.ui.recipelist

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.isaquefontinele.recipes.R
import io.github.isaquefontinele.recipes.domain.model.RecipeError
import io.github.isaquefontinele.recipes.domain.model.RecipeQuery
import io.github.isaquefontinele.recipes.ui.components.MessageState
import io.github.isaquefontinele.recipes.ui.preview.previewRecipes
import io.github.isaquefontinele.recipes.ui.theme.RecipesTheme
import java.io.IOException

@Composable
fun RecipeListRoute(viewModel: RecipeListViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    RecipeListScreen(
        uiState = uiState,
        searchText = viewModel.searchText,
        onSearchTextChange = viewModel::onSearchTextChange,
        onRetry = viewModel::onRetry,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeListScreen(
    uiState: RecipeListUiState,
    searchText: String,
    onSearchTextChange: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Keyed by the results: a new search starts at the top, a rotation keeps the position.
    val gridState = rememberSaveable(uiState.recipes, saver = LazyGridState.Saver) { LazyGridState() }
    Scaffold(
        modifier = modifier,
        topBar = {
            RecipeListTopBar(
                searchText = searchText,
                onSearchTextChange = onSearchTextChange,
                isRefreshing = uiState.isRefreshing,
                isContentUnderneath = gridState.canScrollBackward,
            )
        },
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        when {
            uiState.isInitialLoading -> LoadingGrid(contentPadding = innerPadding)
            uiState.error != null -> ErrorState(
                error = uiState.error,
                onRetry = onRetry,
                modifier = Modifier.padding(innerPadding),
            )
            uiState.isEmpty -> EmptyState(
                searchText = uiState.query.text,
                modifier = Modifier.padding(innerPadding),
            )
            else -> RecipeGrid(contentPadding = innerPadding, state = gridState) {
                items(items = uiState.recipes, key = { it.id }) { recipe ->
                    RecipeCard(recipe = recipe)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecipeListTopBar(
    searchText: String,
    onSearchTextChange: (String) -> Unit,
    isRefreshing: Boolean,
    isContentUnderneath: Boolean,
) {
    val containerColor by animateColorAsState(
        targetValue = if (isContentUnderneath) {
            MaterialTheme.colorScheme.surfaceContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        label = "topBarContainerColor",
    )
    Box(modifier = Modifier.background(containerColor)) {
        Column(
            modifier = Modifier.windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal),
            ),
        ) {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
            )
            RecipeSearchField(
                text = searchText,
                onTextChange = onSearchTextChange,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
            )
        }
        if (isRefreshing) {
            LinearProgressIndicator(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
                trackColor = Color.Transparent,
            )
        }
    }
}

@Composable
private fun EmptyState(searchText: String, modifier: Modifier = Modifier) {
    MessageState(
        icon = R.drawable.ic_restaurant,
        title = stringResource(R.string.recipes_empty_title),
        message = if (searchText.isEmpty()) {
            stringResource(R.string.recipes_empty_message)
        } else {
            stringResource(R.string.recipes_empty_search_message, searchText)
        },
        modifier = modifier,
    )
}

@Composable
private fun LoadingGrid(contentPadding: PaddingValues) {
    val loadingDescription = stringResource(R.string.recipes_loading)
    val alpha by rememberSkeletonAlpha()
    RecipeGrid(
        contentPadding = contentPadding,
        modifier = Modifier.clearAndSetSemantics { contentDescription = loadingDescription },
        userScrollEnabled = false,
    ) {
        items(count = SKELETON_COUNT) {
            RecipeCardSkeleton(alpha = { alpha })
        }
    }
}

@Composable
private fun ErrorState(
    error: RecipeError,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val message = when (error) {
        is RecipeError.Unavailable -> R.string.error_unavailable
        is RecipeError.InvalidData -> R.string.error_invalid_data
        is RecipeError.NotFound, is RecipeError.Unknown -> R.string.error_unknown
    }
    MessageState(
        icon = R.drawable.ic_cloud_off,
        title = stringResource(R.string.recipes_error_title),
        message = stringResource(message),
        modifier = modifier,
        actionLabel = stringResource(R.string.action_retry),
        onAction = onRetry,
    )
}

@Composable
private fun RecipeGrid(
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    state: LazyGridState = rememberLazyGridState(),
    userScrollEnabled: Boolean = true,
    content: LazyGridScope.() -> Unit,
) {
    val layoutDirection = LocalLayoutDirection.current
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 150.dp),
        modifier = modifier.fillMaxSize(),
        state = state,
        userScrollEnabled = userScrollEnabled,
        contentPadding = PaddingValues(
            start = contentPadding.calculateStartPadding(layoutDirection) + 16.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            end = contentPadding.calculateEndPadding(layoutDirection) + 16.dp,
            bottom = contentPadding.calculateBottomPadding() + 16.dp,
        ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

private const val SKELETON_COUNT = 12

@Preview(name = "Phone")
@Preview(name = "Phone, dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Tablet", widthDp = 840, heightDp = 600)
@Composable
private fun RecipeListScreenPreview() {
    RecipeListPreview(RecipeListUiState(recipes = previewRecipes, isLoading = false))
}

@Preview(name = "Loading")
@Composable
private fun RecipeListLoadingPreview() {
    RecipeListPreview(RecipeListUiState())
}

@Preview(name = "Refreshing")
@Composable
private fun RecipeListRefreshingPreview() {
    RecipeListPreview(
        RecipeListUiState(query = RecipeQuery(text = "soup"), recipes = previewRecipes, isLoading = true),
    )
}

@Preview(name = "No matches")
@Composable
private fun RecipeListEmptyPreview() {
    RecipeListPreview(RecipeListUiState(query = RecipeQuery(text = "sushi"), isLoading = false))
}

@Preview(name = "Error")
@Composable
private fun RecipeListErrorPreview() {
    RecipeListPreview(
        RecipeListUiState(isLoading = false, error = RecipeError.Unavailable(IOException())),
    )
}

@Composable
private fun RecipeListPreview(uiState: RecipeListUiState) {
    RecipesTheme {
        RecipeListScreen(
            uiState = uiState,
            searchText = uiState.query.text,
            onSearchTextChange = {},
            onRetry = {},
        )
    }
}
