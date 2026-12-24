package io.github.isaquefontinele.recipes.ui.recipelist

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.TopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.isaquefontinele.recipes.R
import io.github.isaquefontinele.recipes.domain.model.DietaryAttribute
import io.github.isaquefontinele.recipes.domain.model.RecipeError
import io.github.isaquefontinele.recipes.domain.model.RecipeQuery
import io.github.isaquefontinele.recipes.ui.components.MessageState
import io.github.isaquefontinele.recipes.ui.components.RecipeErrorState
import io.github.isaquefontinele.recipes.ui.components.aboveSharedPhoto
import io.github.isaquefontinele.recipes.ui.preview.previewRecipes
import io.github.isaquefontinele.recipes.ui.theme.RecipesTheme
import java.io.IOException
import kotlinx.coroutines.flow.drop

@Composable
fun RecipeListRoute(
    onRecipeClick: (String) -> Unit,
    viewModel: RecipeListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    RecipeListScreen(
        uiState = uiState,
        searchText = viewModel.searchText,
        onSearchTextChange = viewModel::onSearchTextChange,
        onFiltersChange = viewModel::onFiltersChange,
        onRetry = viewModel::onRetry,
        onSmartSearchOpen = viewModel::onSmartSearchOpen,
        onSmartSearchSubmit = viewModel::onSmartSearchSubmit,
        onSmartSearchDismiss = viewModel::onSmartSearchDismiss,
        onFavoriteToggle = viewModel::onFavoriteToggle,
        onShowFavoritesOnlyChange = viewModel::onShowFavoritesOnlyChange,
        onRecipeClick = onRecipeClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeListScreen(
    uiState: RecipeListUiState,
    searchText: String,
    onSearchTextChange: (String) -> Unit,
    onFiltersChange: (RecipeQuery) -> Unit,
    onRetry: () -> Unit,
    onSmartSearchOpen: () -> Unit,
    onSmartSearchSubmit: (String) -> Unit,
    onSmartSearchDismiss: () -> Unit,
    onFavoriteToggle: (String) -> Unit,
    onShowFavoritesOnlyChange: (Boolean) -> Unit,
    onRecipeClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val gridState = rememberLazyGridState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    ScrollToTopOnNewResults(uiState, gridState, scrollBehavior.state)
    var isFilterSheetOpen by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = uiState.showFavoritesOnly) { onShowFavoritesOnlyChange(false) }
    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            RecipeListTopBar(
                searchText = searchText,
                onSearchTextChange = onSearchTextChange,
                onSmartSearchClick = onSmartSearchOpen,
                query = uiState.query,
                onFiltersChange = onFiltersChange,
                onFiltersClick = { isFilterSheetOpen = true },
                showFavoritesOnly = uiState.showFavoritesOnly,
                onShowFavoritesOnlyChange = onShowFavoritesOnlyChange,
                shownCount = uiState.visibleRecipes.size,
                isRefreshing = uiState.isRefreshing,
                isContentUnderneath = gridState.canScrollBackward,
                scrollBehavior = scrollBehavior,
            )
        },
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        // Each side draws its own state, so the content that leaves doesn't change while it fades.
        AnimatedContent(
            targetState = uiState,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "recipeListContent",
            contentKey = { it.contentType },
        ) { state ->
            when (state.contentType) {
                ContentType.LOADING -> LoadingGrid(contentPadding = innerPadding)
                ContentType.ERROR -> state.error?.let { error ->
                    RecipeErrorState(
                        error = error,
                        title = stringResource(R.string.recipes_error_title),
                        onRetry = onRetry,
                        modifier = Modifier.padding(innerPadding),
                    )
                }
                ContentType.NO_FAVORITES -> FavoritesEmptyState(
                    hasFavorites = state.favoriteIds.isNotEmpty(),
                    onShowAll = { onShowFavoritesOnlyChange(false) },
                    modifier = Modifier.padding(innerPadding),
                )
                ContentType.EMPTY -> EmptyState(
                    query = state.query,
                    onResetFilters = { onFiltersChange(state.query.withoutFilters()) },
                    modifier = Modifier.padding(innerPadding),
                )
                ContentType.RECIPES -> RecipeGrid(contentPadding = innerPadding, state = gridState) {
                    items(items = state.visibleRecipes, key = { it.id }) { recipe ->
                        RecipeCard(
                            recipe = recipe,
                            isFavorite = recipe.id in state.favoriteIds,
                            onClick = { onRecipeClick(recipe.id) },
                            onFavoriteToggle = { onFavoriteToggle(recipe.id) },
                            modifier = Modifier.animateItem(),
                        )
                    }
                }
            }
        }
    }
    if (isFilterSheetOpen) {
        RecipeFilterSheet(
            query = uiState.query,
            resultCount = uiState.resultCount,
            onQueryChange = onFiltersChange,
            onDismiss = { isFilterSheetOpen = false },
        )
    }
    if (uiState.smartSearch != null) {
        SmartSearchDialog(
            uiState = uiState.smartSearch,
            initialText = searchText,
            onSubmit = onSmartSearchSubmit,
            onDismiss = onSmartSearchDismiss,
        )
    }
}

private enum class ContentType { LOADING, ERROR, NO_FAVORITES, EMPTY, RECIPES }

private val RecipeListUiState.contentType: ContentType
    get() = when {
        isInitialLoading -> ContentType.LOADING
        error != null -> ContentType.ERROR
        isEmpty && showFavoritesOnly -> ContentType.NO_FAVORITES
        isEmpty -> ContentType.EMPTY
        else -> ContentType.RECIPES
    }

/** A new search starts at the top. A rotation, or removing a favourite, keeps the position. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScrollToTopOnNewResults(
    uiState: RecipeListUiState,
    gridState: LazyGridState,
    topBarState: TopAppBarState,
) {
    val currentState by rememberUpdatedState(uiState)
    LaunchedEffect(gridState) {
        snapshotFlow { currentState.recipes to currentState.showFavoritesOnly }
            .drop(1)
            .collect { gridState.requestScrollToItem(0) }
    }
    LaunchedEffect(topBarState) {
        snapshotFlow { currentState.visibleRecipes }
            .drop(1)
            .collect { topBarState.heightOffset = 0f }
    }
}

/** The title makes room for the recipes when scrolling down. The search always stays. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecipeListTopBar(
    searchText: String,
    onSearchTextChange: (String) -> Unit,
    onSmartSearchClick: () -> Unit,
    query: RecipeQuery,
    onFiltersChange: (RecipeQuery) -> Unit,
    onFiltersClick: () -> Unit,
    showFavoritesOnly: Boolean,
    onShowFavoritesOnlyChange: (Boolean) -> Unit,
    shownCount: Int,
    isRefreshing: Boolean,
    isContentUnderneath: Boolean,
    scrollBehavior: TopAppBarScrollBehavior,
) {
    val containerColor by animateColorAsState(
        targetValue = if (isContentUnderneath) {
            MaterialTheme.colorScheme.surfaceContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        label = "topBarContainerColor",
    )
    Box(
        modifier = Modifier
            .aboveSharedPhoto()
            .background(containerColor)
            // The list runs behind the bar, so screen readers would otherwise read it before the search.
            .semantics {
                isTraversalGroup = true
                traversalIndex = -1f
            },
    ) {
        Column(
            modifier = Modifier.windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal),
            ),
        ) {
            TopAppBar(
                title = {
                    ScreenTitle(
                        text = stringResource(if (showFavoritesOnly) R.string.favorites_title else R.string.app_name),
                        shownCount = shownCount,
                    )
                },
                actions = {
                    FavoritesOnlyButton(
                        checked = showFavoritesOnly,
                        onCheckedChange = onShowFavoritesOnlyChange,
                        modifier = Modifier.padding(end = 4.dp),
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent,
                ),
                scrollBehavior = scrollBehavior,
            )
            Row(
                modifier = Modifier.padding(start = 16.dp, end = 8.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RecipeSearchField(
                    text = searchText,
                    onTextChange = onSearchTextChange,
                    onSmartSearchClick = onSmartSearchClick,
                    modifier = Modifier.weight(1f),
                )
                FilterButton(activeFilterCount = query.activeFilterCount, onClick = onFiltersClick)
            }
            if (query.activeFilterCount > 0) {
                ActiveFilterChips(
                    query = query,
                    onQueryChange = onFiltersChange,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
            }
        }
        if (isRefreshing) {
            val loadingDescription = stringResource(R.string.recipes_loading)
            LinearProgressIndicator(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .semantics { contentDescription = loadingDescription },
                trackColor = Color.Transparent,
            )
        }
    }
}

/** Sighted users see the list change; screen readers hear how many recipes are left. */
@Composable
private fun ScreenTitle(text: String, shownCount: Int) {
    val description = if (shownCount > 0) {
        stringResource(R.string.recipes_title_with_count, text, shownCount)
    } else {
        text
    }
    Text(
        text = text,
        modifier = Modifier.semantics {
            heading()
            contentDescription = description
            if (shownCount > 0) liveRegion = LiveRegionMode.Polite
        },
        style = MaterialTheme.typography.headlineMedium,
    )
}

@Composable
private fun FavoritesOnlyButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    IconToggleButton(checked = checked, onCheckedChange = onCheckedChange, modifier = modifier) {
        Icon(
            painter = painterResource(if (checked) R.drawable.ic_bookmark else R.drawable.ic_bookmark_border),
            contentDescription = stringResource(R.string.favorites_show_only),
        )
    }
}

@Composable
private fun FilterButton(activeFilterCount: Int, onClick: () -> Unit) {
    val focusManager = LocalFocusManager.current
    val description = if (activeFilterCount == 0) {
        stringResource(R.string.filters_title)
    } else {
        stringResource(R.string.filters_active, activeFilterCount)
    }
    IconButton(
        onClick = {
            focusManager.clearFocus()
            onClick()
        },
    ) {
        BadgedBox(
            badge = {
                if (activeFilterCount > 0) {
                    Badge(containerColor = MaterialTheme.colorScheme.primary) {
                        Text(
                            text = activeFilterCount.toString(),
                            modifier = Modifier.clearAndSetSemantics {},
                        )
                    }
                }
            },
        ) {
            Icon(painter = painterResource(R.drawable.ic_tune), contentDescription = description)
        }
    }
}

@Composable
private fun EmptyState(
    query: RecipeQuery,
    onResetFilters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasFilters = query.activeFilterCount > 0
    MessageState(
        icon = R.drawable.ic_restaurant,
        title = stringResource(R.string.recipes_empty_title),
        message = when {
            hasFilters -> stringResource(R.string.recipes_empty_filters_message)
            query.text.isNotEmpty() -> stringResource(R.string.recipes_empty_search_message, query.text)
            else -> stringResource(R.string.recipes_empty_message)
        },
        modifier = modifier,
        actionLabel = if (hasFilters) stringResource(R.string.filters_reset) else null,
        onAction = onResetFilters,
    )
}

@Composable
private fun FavoritesEmptyState(
    hasFavorites: Boolean,
    onShowAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MessageState(
        icon = R.drawable.ic_bookmark_border,
        title = stringResource(if (hasFavorites) R.string.recipes_empty_title else R.string.favorites_empty_title),
        message = stringResource(
            if (hasFavorites) R.string.favorites_no_match_message else R.string.favorites_empty_message,
        ),
        modifier = modifier,
        actionLabel = stringResource(R.string.favorites_show_all),
        onAction = onShowAll,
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
private fun RecipeGrid(
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    state: LazyGridState = rememberLazyGridState(),
    userScrollEnabled: Boolean = true,
    content: LazyGridScope.() -> Unit,
) {
    val layoutDirection = LocalLayoutDirection.current
    val hasLargeText = LocalDensity.current.fontScale >= LARGE_FONT_SCALE
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = if (hasLargeText) 240.dp else 150.dp),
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
private const val LARGE_FONT_SCALE = 1.5f

@Preview(name = "Phone")
@Preview(name = "Phone, dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Tablet", widthDp = 840, heightDp = 600)
@Preview(name = "Large text", fontScale = 2f)
@Composable
private fun RecipeListScreenPreview() {
    RecipeListPreview(
        RecipeListUiState(
            recipes = previewRecipes,
            isLoading = false,
            favoriteIds = setOf(previewRecipes.first().id),
        ),
    )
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

@Preview(name = "Active filters")
@Composable
private fun RecipeListActiveFiltersPreview() {
    RecipeListPreview(
        RecipeListUiState(
            query = RecipeQuery(
                dietaryAttributes = setOf(DietaryAttribute.VEGETARIAN),
                excludedIngredients = setOf("mushrooms"),
            ),
            recipes = previewRecipes.filter { it.isVegetarian },
            isLoading = false,
        ),
    )
}

@Preview(name = "No matches")
@Composable
private fun RecipeListEmptyPreview() {
    RecipeListPreview(RecipeListUiState(query = RecipeQuery(text = "sushi"), isLoading = false))
}

@Preview(name = "No favourites")
@Composable
private fun RecipeListNoFavoritesPreview() {
    RecipeListPreview(
        RecipeListUiState(recipes = previewRecipes, isLoading = false, showFavoritesOnly = true),
    )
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
            onFiltersChange = {},
            onRetry = {},
            onSmartSearchOpen = {},
            onSmartSearchSubmit = {},
            onSmartSearchDismiss = {},
            onFavoriteToggle = {},
            onShowFavoritesOnlyChange = {},
            onRecipeClick = {},
        )
    }
}
