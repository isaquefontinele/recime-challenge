package io.github.isaquefontinele.recipes.ui.recipelist

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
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
import io.github.isaquefontinele.recipes.ui.components.MessageState
import io.github.isaquefontinele.recipes.ui.preview.previewRecipes
import io.github.isaquefontinele.recipes.ui.theme.RecipesTheme
import java.io.IOException

@Composable
fun RecipeListRoute(viewModel: RecipeListViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    RecipeListScreen(uiState = uiState, onRetry = viewModel::onRetry)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeListScreen(
    uiState: RecipeListUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                    )
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        when {
            uiState.isInitialLoading -> LoadingGrid(contentPadding = innerPadding)
            uiState.error != null -> ErrorState(
                error = uiState.error,
                onRetry = onRetry,
                modifier = Modifier.padding(innerPadding),
            )
            uiState.isEmpty -> MessageState(
                icon = R.drawable.ic_restaurant,
                title = stringResource(R.string.recipes_empty_title),
                message = stringResource(R.string.recipes_empty_message),
                modifier = Modifier.padding(innerPadding),
            )
            else -> RecipeGrid(contentPadding = innerPadding) {
                items(items = uiState.recipes, key = { it.id }) { recipe ->
                    RecipeCard(recipe = recipe)
                }
            }
        }
    }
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
    userScrollEnabled: Boolean = true,
    content: LazyGridScope.() -> Unit,
) {
    val layoutDirection = LocalLayoutDirection.current
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 150.dp),
        modifier = modifier.fillMaxSize(),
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
    RecipesTheme {
        RecipeListScreen(
            uiState = RecipeListUiState(recipes = previewRecipes, isLoading = false),
            onRetry = {},
        )
    }
}

@Preview(name = "Loading")
@Composable
private fun RecipeListLoadingPreview() {
    RecipesTheme {
        RecipeListScreen(uiState = RecipeListUiState(), onRetry = {})
    }
}

@Preview(name = "Empty")
@Composable
private fun RecipeListEmptyPreview() {
    RecipesTheme {
        RecipeListScreen(uiState = RecipeListUiState(isLoading = false), onRetry = {})
    }
}

@Preview(name = "Error")
@Composable
private fun RecipeListErrorPreview() {
    RecipesTheme {
        RecipeListScreen(
            uiState = RecipeListUiState(
                isLoading = false,
                error = RecipeError.Unavailable(IOException()),
            ),
            onRetry = {},
        )
    }
}
